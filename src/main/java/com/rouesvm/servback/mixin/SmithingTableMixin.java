package com.rouesvm.servback.mixin;

import com.rouesvm.servback.ServerBackpacks;
import com.rouesvm.servback.technical.ui.FakeSmithingTableGui;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingTableBlock.class)
public class SmithingTableMixin {
    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    public void canInsert(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (!level.isClientSide()) {
            if (ServerBackpacks.isBedrock(player.getUUID())) {
                FakeSmithingTableGui.open((ServerPlayer) player);
            } else {
                player.openMenu(state.getMenuProvider(level, pos));
            }
            player.awardStat(Stats.INTERACT_WITH_SMITHING_TABLE);
        }

        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
