package cn.blockforge.generated.modad7bbe58.mixin;

import cn.blockforge.generated.modad7bbe58.server.ChainUndo;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.function.Consumer;

@Mixin(Block.class)
abstract class BlockDropsMixin {
    // The boolean overload is added by Forge, so its name and List.forEach need no remapping.
    @Redirect(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;Z)V",
            at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"),
            remap = false, require = 1)
    private static void okma$rememberPlayerDrops(List<ItemStack> drops, Consumer<ItemStack> spawn,
                                               BlockState state, Level level, BlockPos pos, BlockEntity blockEntity,
                                               Entity breaker, ItemStack tool, boolean dropExperience) {
        // Use the already rolled and Forge-modified loot. Do not change the list or the normal spawning path.
        if (!dropExperience && blockEntity == null && level instanceof ServerLevel serverLevel
                && breaker instanceof ServerPlayer player && !level.restoringBlockSnapshots
                && serverLevel.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            ChainUndo.observeDrops(player, serverLevel, pos, state, drops);
        }
        drops.forEach(spawn);
    }
}
