+++
title = "AbstractWidgetMenuMixin: close a disposed ContextMenuButton's menu (crash in MenuPanel.closeAllMenus)"
keys = [ "abstractmenubutton", "addunformedwarning", "auto-build", "modularui bug", "not in a valid state", "structure error list" ]
updated = "2026-10-19 20:12:37"
checked = "2026-11-07"

[[links]]
path = "src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix/AbstractWidgetMenuMixin.java"
snippet = "public class AbstractWidgetMenuMixin {"
+++
Both branches (identical code; 1.21.1 has it too). GTCEu side: GTMultiblockTextUtil.addUnformedWarning (DynamicWidget with one hover-opened button per missing part ability). Listed under "mixins" (common), not "client", in gtmqol.mixins.json.

Second guard, src/main/java/com/yiran/minecraft/gtmqol/core/mixins/gtceufix/AbstractMenuButtonMixin.java (2026-12-21): the multiblock preview (GTCEu MultiblockPreviewWidget.createSelectedBlockMenu, has an upstream TODO about it) crashed even with the first one: clicking the selected block again rebuilds its button under the same name (the block position), the old menu stays, and closing it made the removed button look for its parent menu. checkClose now does nothing on a removed button; Menu.checkClose has closed the menu already.