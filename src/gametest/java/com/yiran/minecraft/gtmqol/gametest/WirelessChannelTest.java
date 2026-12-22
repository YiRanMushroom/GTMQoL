package com.yiran.minecraft.gtmqol.gametest;

import com.yiran.minecraft.gtmqol.GTMQoL;
import com.yiran.minecraft.gtmqol.common.wireless.channel.Channel;
import com.yiran.minecraft.gtmqol.common.wireless.channel.ChannelAccess;
import com.yiran.minecraft.gtmqol.common.wireless.channel.ChannelKind;
import com.yiran.minecraft.gtmqol.common.wireless.channel.ChannelRole;
import com.yiran.minecraft.gtmqol.common.wireless.channel.ChannelSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTMQoL.MOD_ID)
public class WirelessChannelTest {

    private static final ChannelKind COMPUTATION = ChannelKind.COMPUTATION;

    private static Player player(GameTestHelper helper) {
        return helper.makeMockPlayer(GameType.SURVIVAL);
    }

    private static Channel create(GameTestHelper helper, Player owner, ChannelAccess access) {
        var channels = ChannelSavedData.get();
        helper.assertTrue(channels.create(owner, COMPUTATION, "test", 0, access) == null, "not created");
        var own = channels.visible(owner, COMPUTATION).stream().filter(c -> c.owner.equals(owner.getUUID())).toList();
        return own.get(own.size() - 1);
    }

    /** Endpoints in chunks that aren't loaded, which count as there. */
    private static GlobalPos far(GameTestHelper helper, int x) {
        return GlobalPos.of(helper.getLevel().dimension(), new BlockPos(20_000_000 + x, 0, 0));
    }

    @GameTest(template = "empty_5x5")
    public static void strangersSeeOnlyPublicChannels(GameTestHelper helper) {
        var channels = ChannelSavedData.get();
        Player owner = player(helper);
        Player stranger = player(helper);
        Channel shared = create(helper, owner, ChannelAccess.PUBLIC);
        Channel team = create(helper, owner, ChannelAccess.TEAM);
        Channel hidden = create(helper, owner, ChannelAccess.PRIVATE);
        var seen = channels.visible(stranger, COMPUTATION);
        helper.assertTrue(seen.contains(shared) && !seen.contains(team) && !seen.contains(hidden), "seen: " + seen);
        helper.assertTrue(ChannelSavedData.NO_ACCESS_KEY.equals(
                channels.bind(stranger, hidden.id, COMPUTATION, far(helper, 0), ChannelRole.RECEIVER)),
                "a stranger bound to a private channel");
        helper.assertTrue(ChannelSavedData.NOT_ALLOWED_KEY.equals(channels.delete(stranger, shared.id)),
                "a stranger deleted a public channel");
        helper.assertTrue(ChannelSavedData.BAD_NAME_KEY.equals(
                channels.edit(owner, shared.id, " ", 0, ChannelAccess.PUBLIC)), "a blank name was taken");
        for (Channel channel : new Channel[] { shared, team, hidden }) {
            helper.assertTrue(channels.delete(owner, channel.id) == null, "the owner can't delete");
        }
        helper.succeed();
    }

    @GameTest(template = "empty_5x5")
    public static void secondTransmitterNeedsRouter(GameTestHelper helper) {
        var channels = ChannelSavedData.get();
        Player owner = player(helper);
        Channel channel = create(helper, owner, ChannelAccess.PRIVATE);
        helper.assertTrue(channels.bind(owner, channel.id, COMPUTATION, far(helper, 100), ChannelRole.TRANSMITTER) == null,
                "the first transmitter was refused");
        helper.assertTrue(ChannelSavedData.ROUTER_NEEDED_KEY.equals(
                channels.bind(owner, channel.id, COMPUTATION, far(helper, 200), ChannelRole.TRANSMITTER)),
                "a second transmitter without a router");
        channels.bind(owner, channel.id, COMPUTATION, far(helper, 300), ChannelRole.ROUTER);
        helper.assertTrue(channels.bind(owner, channel.id, COMPUTATION, far(helper, 200), ChannelRole.TRANSMITTER) == null,
                "a second transmitter was refused with a router");
        helper.assertTrue(channel.isActive(), "inactive with a router");
        channels.unbind(far(helper, 300));
        helper.assertTrue(!channel.isActive(), "still active without the router");
        channels.delete(owner, channel.id);
        helper.succeed();
    }

    /** The old transmitter's position is loaded and empty, as after its region was deleted. */
    @GameTest(template = "empty_5x5")
    public static void lostTransmitterCanBeReplaced(GameTestHelper helper) {
        var channels = ChannelSavedData.get();
        Player owner = player(helper);
        Channel channel = create(helper, owner, ChannelAccess.PRIVATE);
        var lost = GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(new BlockPos(2, 2, 2)));
        channels.bind(owner, channel.id, COMPUTATION, lost, ChannelRole.TRANSMITTER);
        helper.assertTrue(channels.bind(owner, channel.id, COMPUTATION, far(helper, 400), ChannelRole.TRANSMITTER) == null,
                "the lost transmitter still counts");
        helper.assertTrue(channel.count(ChannelRole.TRANSMITTER) == 1, "transmitters: " +
                channel.count(ChannelRole.TRANSMITTER));
        channels.delete(owner, channel.id);
        helper.succeed();
    }
}
