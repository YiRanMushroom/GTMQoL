package com.yiran.minecraft.gtmqol.integration.ae2.matrix;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;

import appeng.api.crafting.IPatternDetails;
import appeng.api.inventories.InternalInventory;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import appeng.util.inv.CombinedInternalInventory;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.DrawableStack;
import brachy.modularui.drawable.DynamicDrawable;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.MouseData;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.GenericListSyncHandler;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import com.yiran.minecraft.gtmqol.GTMQoLAddon;
import com.yiran.minecraft.gtmqol.common.crafter.ICrafterPattern;
import com.yiran.minecraft.gtmqol.common.crafter.PatternCrafter;
import com.yiran.minecraft.gtmqol.common.crafter.PatternWear;
import com.yiran.minecraft.gtmqol.common.ui.ItemGridEntry;
import com.yiran.minecraft.gtmqol.common.ui.ItemGridWindow;
import com.yiran.minecraft.gtmqol.common.ui.NumberText;
import com.yiran.minecraft.gtmqol.common.wireless.energy.WirelessFEHatchPartMachine;
import com.yiran.minecraft.gtmqol.config.GTMQoLConfig;
import com.yiran.minecraft.gtmqol.integration.ae2.CasingFrameBoxMachine;
import it.unimi.dsi.fastutil.ints.IntList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static com.yiran.minecraft.gtmqol.common.ui.PopupWidgets.openButton;

/**
 * Controller of the {@link AssemblingMatrix}. The frame's tier and the processing cores give its capacity; the work itself
 * is in {@link AssemblingMatrixWork}.
 */
public class AssemblingMatrixMachine extends CasingFrameBoxMachine implements ItemGridWindow.Source {

    public static final String KEY = "gtmqol.assembling_matrix.";

    private static final int CRAFTS_PER_CORE = 4;
    private static final String PATTERNS_PANEL = "assembling_matrix_patterns";

    @SaveField
    private final AssemblingMatrixWork work = new AssemblingMatrixWork();
    @SaveField
    @SyncToClient
    private boolean autoUpload = true;

    /** Kept when the structure breaks: what the work holds goes back through it if the controller is broken next. */
    private @Nullable AssemblingMatrixInterfaceMachine meInterface;
    private final List<AssemblingMatrixPatternCoreMachine> patternCores = new ArrayList<>();
    private final List<WirelessFEHatchPartMachine> feHatches = new ArrayList<>();
    private final List<NotifiableItemStackHandler> catalysts = new ArrayList<>();
    private InternalInventory terminalInventory = InternalInventory.empty();
    private int processingCores;
    private long capacity;
    private boolean patternsChanged;
    private @Nullable List<ItemGridEntry> entries;
    private List<ItemGridEntry> lastEntries = List.of();
    /** Patterns the catalysts refused, with why and when: named in the window until AE2 stops asking for them. */
    private final Map<IPatternDetails, Problem> problems = new LinkedHashMap<>();
    private @Nullable List<ItemGridEntry> problemEntries;

    /** {@link #problems}: a catalyst that is kept is not there. */
    private static final int NO_CATALYST = 1;
    /** {@link #problems}: a catalyst that wears is not there, or too worn. */
    private static final int WORN = 2;
    /** A waiting CPU asks again every tick: a problem not heard of for this long is over. */
    private static final int PROBLEM_TICKS = 100;
    private static final int PROBLEM_LINES = 12;

    private record Problem(int reason, long time) {}

    public AssemblingMatrixMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!isRemote()) subscribeServerTick(this::tick);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        setInterface(null);
    }

    // ---------- structure ----------

    @Override
    protected String langKey() {
        return KEY;
    }

    @Override
    protected void onBoxFormed(PatternState state, IntList bounds, int tier) {
        int processing = 0;
        Block processingCore = AssemblingMatrix.PROCESSING_CORE.get();
        for (var info : state.getCache().values()) {
            if (info.getBlockState().getBlock() == processingCore) processing++;
        }
        processingCores = processing;
        capacity = (long) processing * CRAFTS_PER_CORE << 2 * tier;
        collectParts();
    }

    private void collectParts() {
        patternCores.clear();
        feHatches.clear();
        catalysts.clear();
        for (MultiblockPartMachine part : getParts()) {
            if (part instanceof AssemblingMatrixPatternCoreMachine core) {
                patternCores.add(core);
            } else if (part instanceof AssemblingMatrixInterfaceMachine machine) {
                setInterface(machine);
            } else if (part instanceof WirelessFEHatchPartMachine hatch) {
                feHatches.add(hatch);
            } else {
                for (var handlerList : part.getRecipeHandlers()) {
                    if (handlerList.getHandlerIO() != IO.IN) continue;
                    for (var handler : handlerList.getCapability(ItemRecipeCapability.CAP)) {
                        if (handler instanceof NotifiableItemStackHandler bus) catalysts.add(bus);
                    }
                }
            }
        }
        terminalInventory = new CombinedInternalInventory(patternCores.stream()
                .map(AssemblingMatrixPatternCoreMachine::terminalInventory)
                .toArray(InternalInventory[]::new));
        onPatternsChanged();
    }

    private void setInterface(@Nullable AssemblingMatrixInterfaceMachine machine) {
        if (machine == meInterface) return;
        if (meInterface != null) meInterface.setGivesBackFor(null);
        meInterface = machine;
        if (machine != null) machine.setGivesBackFor(this);
    }

    void interfaceGone() {
        meInterface = null;
    }

    @Override
    public void invalidateStructure(String name) {
        super.invalidateStructure(name);
        patternCores.clear();
        feHatches.clear();
        catalysts.clear();
        terminalInventory = InternalInventory.empty();
        processingCores = 0;
        capacity = 0;
        entries = null;
        lastEntries = List.of();
        problems.clear();
        problemEntries = null;
    }

    InternalInventory terminalInventory() {
        return terminalInventory;
    }

    // ---------- crafting (server) ----------

    /** The recipe manager the patterns were last decoded with. */
    private @Nullable RecipeManager decodedWith;

    void onPatternsChanged() {
        patternsChanged = true;
        entries = null;
    }

    private void tick() {
        if (!isFormed() || meInterface == null) return;
        // a data reload makes a new recipe manager: Crafting Patterns are decoded against it again
        // Untested: after /reload with a changed recipe, an Assembling Matrix offers and crafts the new result
        RecipeManager recipes = getLevel().getRecipeManager();
        if (recipes != decodedWith) {
            decodedWith = recipes;
            patternsChanged = true;
        }
        if (patternsChanged) {
            patternsChanged = false;
            meInterface.updatePatterns(decodePatterns());
        }
        if (!problems.isEmpty() && getLevel().getGameTime() % 20 == 0) {
            long now = getLevel().getGameTime();
            if (problems.values().removeIf(problem -> now - problem.time() > PROBLEM_TICKS)) problemEntries = null;
        }
        work.tick(this);
        RecipeLogic.Status status = !work.isWorking() ? RecipeLogic.Status.IDLE :
                work.isWaitingForFE() ? RecipeLogic.Status.WAITING : RecipeLogic.Status.WORKING;
        // no markAsChanged(): the work isn't synced to clients, and GTCEu marks the chunk for saving every tick anyway
        setStatus(status);
    }

    private List<IPatternDetails> decodePatterns() {
        Set<IPatternDetails> patterns = new LinkedHashSet<>();
        for (AssemblingMatrixPatternCoreMachine core : patternCores) {
            for (int slot = 0; slot < AssemblingMatrixPatternCoreMachine.SLOTS; slot++) {
                IPatternDetails details = core.decoded(slot, getLevel());
                if (details instanceof IMolecularAssemblerSupportedPattern ||
                        details instanceof CraftingPatternDetails) {
                    patterns.add(details);
                }
            }
        }
        return List.copyOf(patterns);
    }

    /**
     * Takes over {@code crafts} crafts; our patterns need their catalysts first.
     *
     * @return false, having changed nothing, when a catalyst is missing or can't do that many
     */
    boolean push(IPatternDetails pattern, KeyCounter[] inputs, long crafts) {
        if (pattern instanceof CraftingPatternDetails details) {
            int problem = useCatalysts(details.plan(), crafts);
            if (problem != 0) {
                // Untested: a pattern whose catalyst is missing or worn out shows under Patterns with problems in the
                // controller, and leaves it a few seconds after the catalyst is back or the job is cancelled
                Problem old = problems.put(pattern, new Problem(problem, getLevel().getGameTime()));
                if (old == null || old.reason() != problem) problemEntries = null;
                return false;
            }
            if (!problems.isEmpty() && problems.remove(pattern) != null) problemEntries = null;
        }
        work.add(pattern, inputs, crafts);
        return true;
    }

    /** @return 0 having used them, else {@link #NO_CATALYST} or {@link #WORN} */
    private int useCatalysts(ICrafterPattern pattern, long crafts) {
        boolean wears = false;
        for (var input : pattern.itemInputs()) {
            if (input.consumed()) continue;
            if (input.changes()) wears = true;
            else if (!hasCatalyst(input)) return NO_CATALYST;
        }
        // nothing wears: such patterns come in batches of any size, past an int too
        if (!wears) return 0;
        return crafts <= Integer.MAX_VALUE && PatternWear.wear(catalysts, pattern, (int) crafts) ? 0 : WORN;
    }

    /** {@link #problems} for the window: the reason as the entry's inventory, what the pattern makes as its item. */
    private List<ItemGridEntry> problemEntries() {
        if (problemEntries == null) {
            List<ItemGridEntry> list = new ArrayList<>(problems.size());
            for (var problem : problems.entrySet()) {
                GenericStack output = problem.getKey().getPrimaryOutput();
                ItemStack made = output != null && output.what() instanceof AEItemKey item ? item.toStack() :
                        problem.getKey().getDefinition().toStack();
                list.add(new ItemGridEntry(problem.getValue().reason(), 0, made, made));
            }
            problemEntries = list;
        }
        return problemEntries;
    }

    private boolean hasCatalyst(ICrafterPattern.ItemInput input) {
        for (NotifiableItemStackHandler bus : catalysts) {
            for (int slot = 0; slot < bus.storage.getSlots(); slot++) {
                if (input.ingredient().test(bus.storage.getStackInSlot(slot))) return true;
            }
        }
        return false;
    }

    long capacity() {
        return capacity;
    }

    boolean isAutoUpload() {
        return autoUpload;
    }

    void setAutoUpload(boolean autoUpload) {
        this.autoUpload = autoUpload;
        getSyncDataHolder().markClientSyncFieldDirty("autoUpload");
        markAsChanged();
    }

    // Untested: breaking a casing first and the controller after it still sends the queued inputs and finished products
    // to the ME network
    @Override
    public void onMachineDestroyed() {
        if (!isRemote()) work.giveBackAll(this);
        super.onMachineDestroyed();
    }

    private void cancelWork() {
        work.cancel();
        markAsChanged();
    }

    /** Pays for up to {@code crafts} crafts from the FE hatches; how many it could. */
    long pay(long crafts) {
        double perCraft = GTMQoLConfig.get().ae2.assemblingMatrixFEPerCraft;
        if (perCraft <= 0) return crafts;
        double wanted = perCraft * crafts;
        double available = 0;
        // hatches bound to one wireless network each see all of its FE: count it once
        Set<Object> networks = new HashSet<>();
        for (WirelessFEHatchPartMachine hatch : feHatches) {
            Object network = hatch.binding.getNetworkId();
            if (!networks.add(network == null ? hatch : network)) continue;
            available += hatch.extractFE(wanted - available, true);
            if (available >= wanted) break;
        }
        long paid = Math.min(crafts, (long) (available / perCraft));
        double left = paid * perCraft;
        for (WirelessFEHatchPartMachine hatch : feHatches) {
            if (left <= 0) break;
            left -= hatch.extractFE(left, false);
        }
        return paid;
    }

    /** What the ME network took. */
    long insert(AEKey what, long amount) {
        return meInterface == null ? 0 : meInterface.insert(what, amount);
    }

    // ---------- UI ----------

    /** Rebuilt after a change, keeping the entries of slots that still hold the same pattern. */
    @Override
    public List<ItemGridEntry> gridEntries() {
        if (entries == null) {
            Map<Integer, ItemGridEntry> before = new HashMap<>();
            for (ItemGridEntry entry : lastEntries) {
                before.put(entry.inventory() * AssemblingMatrixPatternCoreMachine.SLOTS + entry.slot(), entry);
            }
            List<ItemGridEntry> list = new ArrayList<>();
            for (int core = 0; core < patternCores.size(); core++) {
                var patterns = patternCores.get(core).patterns();
                for (int slot = 0; slot < AssemblingMatrixPatternCoreMachine.SLOTS; slot++) {
                    ItemStack stack = patterns.getStackInSlot(slot);
                    if (stack.isEmpty()) continue;
                    ItemGridEntry old = before.get(core * AssemblingMatrixPatternCoreMachine.SLOTS + slot);
                    list.add(old != null && ItemStack.matches(old.stack(), stack) ? old :
                            new ItemGridEntry(core, slot, stack.copy(), icon(patternCores.get(core), slot, stack)));
                }
            }
            entries = list;
            lastEntries = list;
        }
        return entries;
    }

    /** What the pattern makes, as the window shows it: decoded here, so the client never decodes thousands. */
    private ItemStack icon(AssemblingMatrixPatternCoreMachine core, int slot, ItemStack stack) {
        IPatternDetails details = core.decoded(slot, getLevel());
        GenericStack output = details == null ? null : details.getPrimaryOutput();
        if (output != null && output.what() instanceof AEItemKey item) {
            return item.toStack((int) Math.min(output.amount(), Integer.MAX_VALUE));
        }
        return stack.copy();
    }

    @Override
    public ItemStack extract(int core, int slot) {
        if (core < 0 || core >= patternCores.size()) return ItemStack.EMPTY;
        return patternCores.get(core).patterns().extractItem(slot, 1, false);
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return PatternCrafter.isPattern(stack);
    }

    /** Puts it in the first free places of the pattern cores. */
    @Override
    public ItemStack insert(ItemStack stack) {
        for (AssemblingMatrixPatternCoreMachine core : patternCores) {
            for (int slot = 0; slot < AssemblingMatrixPatternCoreMachine.SLOTS && !stack.isEmpty(); slot++) {
                stack = core.patterns().insertItem(slot, stack, false);
            }
        }
        return stack;
    }

    @Override
    public boolean hasRoom() {
        for (AssemblingMatrixPatternCoreMachine core : patternCores) {
            for (int slot = 0; slot < AssemblingMatrixPatternCoreMachine.SLOTS; slot++) {
                if (core.patterns().getStackInSlot(slot).isEmpty()) return true;
            }
        }
        return false;
    }

    @Override
    public void buildMainUI(ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
                            UISettings settings) {
        var formed = new BooleanSyncValue(this::isFormed);
        var processing = new IntSyncValue(() -> processingCores);
        var cores = new IntSyncValue(patternCores::size);
        var capacityValue = new LongSyncValue(() -> capacity);
        var patternCount = new IntSyncValue(() -> isRemote() ? 0 : gridEntries().size());
        var crafts = new LongSyncValue(work::crafts);
        var stored = new LongSyncValue(work::stored);
        var waitingForFE = new BooleanSyncValue(work::isWaitingForFE);
        var canCancel = new BooleanSyncValue(work::canCancel);
        syncManager.syncValue("formed", formed);
        var frame = frameText(syncManager);
        syncManager.syncValue("processing", processing);
        syncManager.syncValue("cores", cores);
        syncManager.syncValue("capacity", capacityValue);
        syncManager.syncValue("patternCount", patternCount);
        syncManager.syncValue("crafts", crafts);
        syncManager.syncValue("stored", stored);
        syncManager.syncValue("waitingForFE", waitingForFE);
        syncManager.syncValue("canCancel", canCancel);
        var problemList = new GenericListSyncHandler.Builder<ItemGridEntry>()
                .getter(() -> isRemote() ? List.of() : problemEntries())
                .serializer(ItemGridEntry::write)
                .deserializer(ItemGridEntry::read)
                .immutableCopy()
                .build();
        syncManager.syncValue("problems", problemList);
        Supplier<List<ItemGridEntry>> problemsShown = () -> {
            List<ItemGridEntry> list = problemList.getValue();
            return list == null ? List.of() : list;
        };
        syncManager.registerSyncedAction("cancel", false, true, buf -> cancelWork());
        var patterns = ItemGridWindow.create(syncManager, guiData.getPlayer(), this, PATTERNS_PANEL, KEY + "patterns",
                () -> Component.translatable(KEY + "patterns.title",
                        FormattingUtil.formatNumbers(patternCount.getIntValue())),
                GTGuiTextures.PATTERN_OVERLAY);

        mainWidget.child(Flow.col()
                .coverChildren()
                .collapseDisabledChildren()
                .childPadding(2)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .center()
                .child(line(() -> !formed.getBoolValue() ?
                        Component.translatable(KEY + "not_formed").withStyle(ChatFormatting.RED) :
                        frame.get()))
                .child(NumberText.line(format -> Component.translatable(KEY + "capacity",
                        format.apply(capacityValue.getLongValue()))))
                .child(line(() -> Component.translatable(KEY + "cores", processing.getIntValue(),
                        cores.getIntValue())))
                .child(line(() -> Component.translatable(KEY + "pattern_count",
                        FormattingUtil.formatNumbers(patternCount.getIntValue()),
                        FormattingUtil.formatNumbers((long) cores.getIntValue() * AssemblingMatrixPatternCoreMachine.SLOTS))))
                .child(NumberText.line(format -> waitingForFE.getBoolValue() ?
                        Component.translatable(KEY + "no_fe").withStyle(ChatFormatting.RED) :
                        Component.translatable(KEY + "crafting", format.apply(crafts.getLongValue()))))
                .child(NumberText.line(format -> Component.translatable(KEY + "stored",
                        format.apply(stored.getLongValue()))))
                .child(line(() -> Component.translatable(KEY + "problems", problemsShown.get().size())
                        .withStyle(ChatFormatting.RED))
                        .setEnabledIf(widget -> !problemsShown.get().isEmpty())
                        .tooltipAutoUpdate(true)
                        .tooltipDynamic(tooltip -> {
                            List<ItemGridEntry> list = problemsShown.get();
                            for (int i = 0; i < Math.min(list.size(), PROBLEM_LINES); i++) {
                                tooltip.addLine(Component.translatable(
                                        KEY + (list.get(i).inventory() == WORN ? "problems.worn" :
                                                "problems.no_catalyst"),
                                        list.get(i).stack().getHoverName()));
                            }
                            if (list.size() > PROBLEM_LINES) {
                                tooltip.addLine(Component.translatable(KEY + "problems.more",
                                        list.size() - PROBLEM_LINES));
                            }
                        }))
                .child(Flow.row()
                        .coverChildren()
                        .childPadding(2)
                        .child(openButton(patterns, new ItemDrawable(PatternCrafter.PATTERN.get()), KEY + "patterns"))
                        .child(GTMuiWidgets.createToggleButton(this::isAutoUpload, this::setAutoUpload,
                                IO.OUT.uiTexture, KEY + "auto_upload"))
                        .child(new ButtonWidget<>()
                                .size(18)
                                .overlay(new DynamicDrawable(() -> canCancel.getBoolValue() ?
                                        GTGuiTextures.REFUND_OVERLAY.asIcon().size(16) :
                                        new DrawableStack(GTGuiTextures.REFUND_OVERLAY, new ItemDrawable(Items.BARRIER))
                                                .asIcon().size(16)))
                                .tooltipBuilder(tooltip -> tooltip.addLine(Text.lang(KEY + "cancel.0"))
                                        .addLine(Text.lang(KEY + "cancel.1")))
                                // Shift, so it isn't pressed by mistake: it drops all the matrix's work
                                .onMousePressed((context, button) -> {
                                    if (!canCancel.getBoolValue() || !MouseData.create(button).shift()) return false;
                                    syncManager.callSyncedAction("cancel", buf -> {});
                                    return true;
                                }))));
    }

    static void addLang() {
        var lang = GTMQoLAddon.registrate();
        lang.addRawLang(KEY + "tooltip.0", "Crafts in bulk for an ME network: AE2 Crafting, Stonecutting and Smithing " +
                "Patterns, and the Pattern Crafter's Crafting Patterns.");
        lang.addRawLang(KEY + "tooltip.1", "3 to 15 blocks each way. Inside: Assembling Matrix Processing Cores, " +
                "Pattern Cores or air.");
        lang.addRawLang(KEY + "tooltip.2", "Machine Casings of any one tier.");
        lang.addRawLang(KEY + "tooltip.3", "Each Processing Core does 4 crafts per tick, ×4 per casing tier above " +
                "ULV.");
        lang.addRawLang(KEY + "tooltip.4", "Needs one Assembling Matrix ME Interface and a Wireless FE Input Hatch. " +
                "Input Buses hold catalysts.");
        lang.addRawLang(KEY + "tooltip.5", "Catalysts: tools and other items a recipe keeps. Tools wear down.");
        lang.addRawLang(KEY + "tooltip.6", "%s FE per craft.");
        lang.addRawLang(KEY + "processing_core.tooltip", "4 crafts per tick, ×4 per casing tier above ULV");
        lang.addRawLang(KEY + "pattern_core.tooltip", "Holds 72 patterns");
        lang.addRawLang(KEY + "interface.tooltip", "Connects an Assembling Matrix to an ME network");
        lang.addRawLang(KEY + "interface.rename", "Name in Pattern Access Terminals");
        lang.addRawLang(KEY + "interface.no_matrix", "Not part of a formed Assembling Matrix");
        lang.addRawLang(KEY + "error.mixed_casings", "All Machine Casings must be of one tier");
        lang.addRawLang(KEY + "not_formed", "Structure not formed");
        lang.addRawLang(KEY + "frame", "Casing tier: %s, size: %s");
        lang.addRawLang(KEY + "problems", "Patterns with problems: %s");
        lang.addRawLang(KEY + "problems.no_catalyst", "%s: catalyst missing");
        lang.addRawLang(KEY + "problems.worn", "%s: tool missing or worn out");
        lang.addRawLang(KEY + "problems.more", "and %s more");
        lang.addRawLang(KEY + "capacity", "Speed: %s crafts per tick");
        lang.addRawLang(KEY + "cores", "Cores: %s processing, %s pattern");
        lang.addRawLang(KEY + "pattern_count", "Patterns: %s / %s");
        lang.addRawLang(KEY + "crafting", "Crafts queued: %s");
        lang.addRawLang(KEY + "no_fe", "Not enough FE, crafting paused");
        lang.addRawLang(KEY + "stored", "Products to send: %s");
        lang.addRawLang(KEY + "patterns", "Patterns: view, search, put in and take out");
        lang.addRawLang(KEY + "patterns.title", "Patterns: %s");
        lang.addRawLang(KEY + "patterns.search", "Search");
        lang.addRawLang(KEY + "patterns.empty", "No patterns");
        lang.addRawLang(KEY + "patterns.take", "Click: take out. Shift-click: move to your inventory");
        lang.addRawLang(KEY + "patterns.put", "Put patterns here, or Shift-click them in your inventory");
        lang.addRawLang(KEY + "auto_upload.enabled", "Auto upload: on. Shift-click Encode in a Pattern Encoding " +
                "Terminal on this ME network to upload the pattern here");
        lang.addRawLang(KEY + "auto_upload.disabled", "Auto upload: off");
        lang.addRawLang(KEY + "cancel.0", "Shift-click: cancel unfinished crafts and return their ingredients to the " +
                "ME network");
        lang.addRawLang(KEY + "cancel.1", "Cancel the job in the Crafting Status first, or it waits forever");
        lang.addRawLang(KEY + "uploaded", "Pattern uploaded");
        lang.addRawLang(KEY + "already_there", "Already in an Assembling Matrix");
        lang.addRawLang(KEY + "no_room", "No room in an Assembling Matrix with auto upload");
        lang.addRawLang(KEY + "cannot_upload", "Cannot upload");
    }
}
