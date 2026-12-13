package com.rouesvm.servback.technical.ui;

import com.rouesvm.servback.ServerBackpacks;
import eu.pb4.sgui.api.ClickType;
import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;

import java.util.List;

public class FakeSmithingTableGui extends SimpleGui {
    private static final String BEDROCK_SMITHING_MARKER = "chest.smith";

    private final SimpleContainer inputs = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            updateResult();
        }
    };
    private final ResultContainer result = new ResultContainer();

    public static void open(ServerPlayer player) {
        new FakeSmithingTableGui(player);
    }

    private FakeSmithingTableGui(ServerPlayer player) {
        super(getType(player), player, false);

        Component title = Component.translatable("container.upgrade");
        if (ServerBackpacks.isBedrock(player.getUUID())) {
            title = title.copy().append(BEDROCK_SMITHING_MARKER);
        }
        this.setTitle(title);

        this.setSlot(0, new Slot(inputs, 0, 0, 0, Slot.Section.INPUT));
        this.setSlot(1, new Slot(inputs, 1, 0, 0, Slot.Section.INPUT));
        this.setSlot(2, new Slot(inputs, 2, 0, 0, Slot.Section.INPUT));
        this.setSlot(3, new ResultSlot());

        this.open();
    }

    @Override
    public boolean insertItem(ItemStack stack, List<Slot> slots, boolean fromLast) {
        return super.insertItem(stack, slots, fromLast);
    }

    private static MenuType<?> getType(ServerPlayer player) {
        return ServerBackpacks.isBedrock(player.getUUID())
                ? MenuType.GENERIC_9x1
                : MenuType.SMITHING;
    }

    private void updateResult() {
        ServerLevel level = player.level();
        SmithingRecipeInput input = new SmithingRecipeInput(
                inputs.getItem(0), inputs.getItem(1), inputs.getItem(2));

        ItemStack output = level.recipeAccess()
                .getRecipeFor(RecipeType.SMITHING, input, level)
                .map(holder -> holder.value().assemble(input))
                .filter(stack -> stack.isItemEnabled(level.enabledFeatures()))
                .orElse(ItemStack.EMPTY);

        result.setItem(0, output);
    }

    private class Listener implements ContainerListener {
        @Override
        public void slotChanged(AbstractContainerMenu container, int slotIndex, ItemStack itemStack) {
            updateResult();
        }

        @Override
        public void dataChanged(AbstractContainerMenu container, int id, int value) {

        }
    }

    private class ResultSlot extends Slot {
        ResultSlot() {
            super(result, 0, 0, 0, Section.RESULT);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack carried) {
            carried.onCraftedBy(player, carried.getCount());
            inputs.removeItem(0, 1);
            inputs.removeItem(1, 1);
            inputs.removeItem(2, 1);
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);

            super.onTake(player, carried);
        }
    }

    @Override
    public void onManualClose() {
        for (int i = 0; i < inputs.getContainerSize(); i++) {
            ItemStack left = inputs.removeItemNoUpdate(i);
            if (!left.isEmpty()) player.getInventory().placeItemBackInInventory(left, Prediction.PREDICTED);
        }
        super.onManualClose();
    }

    @Override
    public void onPlayerClose(boolean success) {
        onManualClose();
        super.onPlayerClose(success);
    }
}
