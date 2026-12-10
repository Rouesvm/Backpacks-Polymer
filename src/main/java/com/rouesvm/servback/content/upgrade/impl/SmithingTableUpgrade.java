package com.rouesvm.servback.content.upgrade.impl;

import com.rouesvm.servback.ServerBackpacks;
import com.rouesvm.servback.content.upgrade.ClickableUpgrade;
import com.rouesvm.servback.content.upgrade.Upgrade;
import com.rouesvm.servback.registry.BackpackUpgradeRegistry;
import com.rouesvm.servback.technical.ui.FakeSmithingTableGui;
import com.rouesvm.servback.technical.ui.VirtualSmithingTableScreenHandler;
import com.rouesvm.servback.technical.ui.VirtualStonecutterScreenHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SmithingTableUpgrade extends Upgrade implements ClickableUpgrade {
    public SmithingTableUpgrade() {
        super(BackpackUpgradeRegistry.SMITHING_TABLE);
    }

    @Override
    public boolean onClicked(ServerPlayer serverPlayer, ItemStack stack, ItemStack otherStack, Slot slot, ClickAction clickType, boolean inContainer) {
        return openGui(serverPlayer, clickType == ClickAction.SECONDARY, inContainer);
    }

    public boolean openGui(ServerPlayer serverPlayer, boolean isRight, boolean inContainer) {
        if (isRight != inContainer) {
            if (ServerBackpacks.isBedrock(serverPlayer))
                FakeSmithingTableGui.open(serverPlayer);
            else serverPlayer.openMenu(new SimpleMenuProvider((syncId, inventory, player) ->
                        new VirtualSmithingTableScreenHandler(syncId, inventory),
                        Component.translatable("container.upgrade")
                ));
            return true;
        }

        return false;
    }
}
