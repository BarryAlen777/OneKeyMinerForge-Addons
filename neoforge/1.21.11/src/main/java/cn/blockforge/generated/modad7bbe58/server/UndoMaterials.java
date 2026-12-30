package cn.blockforge.generated.modad7bbe58.server;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.ArrayList;
import java.util.List;

/** Material cost for one block, copied before the normal drop and pickup flow can mutate it. */
final class UndoMaterials {
    private static final int MAX_DROP_TYPES = 16;
    private final List<ItemStack> required;

    private UndoMaterials(List<ItemStack> required) {
        this.required = List.copyOf(required);
    }

    static UndoMaterials fromDrops(List<ItemStack> drops) {
        List<ItemStack> required = new ArrayList<>();
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) continue;
            if (!drop.getComponentsPatch().isEmpty()) return null;
            ItemStack matching = null;
            for (ItemStack stack : required) {
                if (ItemStack.isSameItemSameComponents(stack, drop)) {
                    matching = stack;
                    break;
                }
            }
            if (matching == null) {
                if (required.size() >= MAX_DROP_TYPES) return null;
                required.add(drop.copy());
            } else {
                if (drop.getCount() > Integer.MAX_VALUE - matching.getCount()) return null;
                matching.grow(drop.getCount());
            }
        }
        return required.isEmpty() ? null : new UndoMaterials(required);
    }

    boolean hasMaterials(ServerPlayer player) {
        // Counting is read-only: even simulated extraction could trigger backpack upgrades.
        return collect(player, null);
    }

    boolean consume(ServerPlayer player) {
        // One transaction covers both vanilla slots and backpacks. Closing before commit
        // restores every debit if a slot rejects extraction or there aren't enough items.
        try (Transaction transaction = Transaction.openRoot()) {
            if (!collect(player, transaction)) return false;
            try {
                transaction.commit();
            } catch (RuntimeException e) {
                if (Transaction.getLifecycle() == Transaction.Lifecycle.OPEN) throw e;
                // Root-commit callbacks run after the debits are final. Do not undo the
                // placed block (and lose the already paid items) if an observer throws.
                GeneratedMod.LOGGER.warn("撤回材料已扣除，但库存更新通知发生错误。", e);
            }
            return true;
        }
    }

    private boolean collect(ServerPlayer player, Transaction transaction) {
        PlayerInventoryWrapper inventory = PlayerInventoryWrapper.of(player);
        List<SophisticatedBackpacksBridge.BackpackInventory> backpacks = null;
        for (ItemStack cost : required) {
            ItemResource item = ItemResource.of(cost);
            int remaining = cost.getCount();
            // Check the main inventory and offhand first, not the equipped armor slots.
            for (int i = 0; i <= Inventory.INVENTORY_SIZE && remaining > 0; i++) {
                int slot = i == Inventory.INVENTORY_SIZE ? Inventory.SLOT_OFFHAND : i;
                remaining -= take(inventory, slot, item, remaining, transaction);
            }
            if (remaining == 0) continue;
            if (backpacks == null) backpacks = SophisticatedBackpacksBridge.carriedBy(player);
            try {
                remaining = collectFromBackpacks(backpacks, item, remaining, transaction);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                SophisticatedBackpacksBridge.disable(e);
                return false;
            }
            if (remaining != 0) return false;
        }
        return true;
    }

    private static int collectFromBackpacks(List<SophisticatedBackpacksBridge.BackpackInventory> backpacks,
                                            ItemResource item, int remaining, Transaction transaction)
            throws ReflectiveOperationException {
        for (var backpack : backpacks) {
            ResourceHandler<ItemResource> handler = backpack.handler();
            for (int slot = 0; slot < handler.size(); slot++) {
                if (backpack.isInfinite(slot)) continue;
                remaining -= take(handler, slot, item, remaining, transaction);
                if (remaining == 0) return 0;
            }
        }
        return remaining;
    }

    private static int take(ResourceHandler<ItemResource> handler, int slot, ItemResource item,
                            int remaining, Transaction transaction) {
        if (!item.equals(handler.getResource(slot))) return 0;
        int available = (int) Math.max(0L, Math.min(remaining, handler.getAmountAsLong(slot)));
        if (available == 0 || transaction == null) return available;
        int taken = handler.extract(slot, item, available, transaction);
        if (taken < 0 || taken > available) throw new IllegalStateException("Invalid extraction count: " + taken);
        return taken;
    }
}
