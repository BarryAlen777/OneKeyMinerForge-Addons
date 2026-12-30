package cn.blockforge.generated.modad7bbe58.server;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;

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
            if (drop.hasTag()) return null;
            ItemStack matching = null;
            for (ItemStack stack : required) {
                if (ItemStack.isSameItemSameTags(stack, drop)) {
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
        return plan(player) != null;
    }

    boolean consume(ServerPlayer player) {
        Plan plan = plan(player);
        if (plan == null) return false;
        Inventory inventory = player.getInventory();
        List<Refund> refunds = new ArrayList<>();
        boolean committed = false;
        try {
            // Use the planned vanilla amounts, but wait until backpack extraction succeeds to remove them.
            for (BackpackDebit debit : plan.backpacks) {
                if (!debit.extract(refunds)) return false;
            }
            for (InventoryDebit debit : plan.inventory) {
                ItemStack available = inventory.getItem(debit.slot);
                if (available.getCount() < debit.count || !matches(available, debit.item)) return false;
            }
            for (InventoryDebit debit : plan.inventory) inventory.removeItem(debit.slot, debit.count);
            inventory.setChanged();
            committed = true;
            return true;
        } finally {
            if (!committed) {
                for (int i = refunds.size() - 1; i >= 0; i--) refunds.get(i).restore(inventory);
            }
        }
    }

    private Plan plan(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        List<InventoryDebit> inventoryDebits = new ArrayList<>();
        List<BackpackDebit> backpackDebits = new ArrayList<>();
        List<SophisticatedBackpacksBridge.BackpackInventory> backpacks = null;
        // fromDrops merges matching items, so no two distinct costs can claim the same slot.
        for (ItemStack cost : required) {
            int remaining = cost.getCount();
            for (int i = 0; i <= Inventory.INVENTORY_SIZE && remaining > 0; i++) {
                int slot = i == Inventory.INVENTORY_SIZE ? Inventory.SLOT_OFFHAND : i;
                ItemStack available = inventory.getItem(slot);
                if (matches(available, cost)) {
                    int taken = Math.min(remaining, available.getCount());
                    inventoryDebits.add(new InventoryDebit(slot, cost, taken));
                    remaining -= taken;
                }
            }
            if (remaining == 0) continue;
            if (backpacks == null) backpacks = SophisticatedBackpacksBridge.carriedBy(player);
            try {
                if (!planBackpackDebits(backpacks, cost, remaining, backpackDebits)) return null;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                SophisticatedBackpacksBridge.disable(e);
                return null;
            }
        }
        return new Plan(inventoryDebits, backpackDebits);
    }

    private static boolean planBackpackDebits(List<SophisticatedBackpacksBridge.BackpackInventory> backpacks,
                                              ItemStack cost, int remaining, List<BackpackDebit> debits)
            throws ReflectiveOperationException {
        for (var backpack : backpacks) {
            IItemHandlerModifiable handler = backpack.handler();
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack available = handler.getStackInSlot(slot);
                if (!matches(available, cost) || backpack.isInfinite(slot)) continue;
                int limit = Math.min(remaining, available.getCount());
                ItemStack simulated = handler.extractItem(slot, limit, true);
                if (!matches(simulated, cost) || simulated.getCount() > limit) continue;
                debits.add(new BackpackDebit(handler, slot, available.copy(), simulated.getCount()));
                remaining -= simulated.getCount();
                if (remaining == 0) return true;
            }
        }
        return false;
    }

    private static boolean matches(ItemStack stack, ItemStack expected) {
        return !stack.isEmpty() && ItemStack.isSameItemSameTags(stack, expected);
    }

    private record Plan(List<InventoryDebit> inventory, List<BackpackDebit> backpacks) { }
    private record InventoryDebit(int slot, ItemStack item, int count) { }

    private static ItemStack copyWithCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    private record BackpackDebit(IItemHandlerModifiable handler, int slot, ItemStack before, int count) {
        boolean extract(List<Refund> refunds) {
            if (!ItemStack.matches(handler.getStackInSlot(slot), before)) return false;
            ItemStack extracted;
            try {
                extracted = handler.extractItem(slot, count, false);
            } catch (RuntimeException | LinkageError e) {
                // The handler can write the slot before notifying listeners. Recover that debit too.
                ItemStack after = handler.getStackInSlot(slot);
                if (after.isEmpty() || matches(after, before)) {
                    int removed = before.getCount() - after.getCount();
                    if (removed > 0) refunds.add(new Refund(this, copyWithCount(before, removed)));
                }
                GeneratedMod.LOGGER.warn("从精妙背包扣除撤回材料时发生错误。", e);
                return false;
            }
            if (!extracted.isEmpty()) refunds.add(new Refund(this, extracted.copy()));
            return extracted.getCount() == count && matches(extracted, before);
        }
    }

    private record Refund(BackpackDebit debit, ItemStack extracted) {
        void restore(Inventory inventory) {
            ItemStack before = debit.before;
            if (matches(extracted, before) && extracted.getCount() <= before.getCount()) {
                int expectedCount = before.getCount() - extracted.getCount();
                ItemStack expected = expectedCount == 0 ? ItemStack.EMPTY : copyWithCount(before, expectedCount);
                try {
                    if (ItemStack.matches(debit.handler.getStackInSlot(debit.slot), expected)) {
                        debit.handler.setStackInSlot(debit.slot, before.copy());
                        if (ItemStack.matches(debit.handler.getStackInSlot(debit.slot), before)) return;
                    }
                } catch (RuntimeException | LinkageError e) {
                    GeneratedMod.LOGGER.warn("无法将撤回材料放回精妙背包的原槽位。", e);
                    // Check whether the update succeeded before an inventory listener threw.
                    if (ItemStack.matches(debit.handler.getStackInSlot(debit.slot), before)) return;
                }
            }
            inventory.placeItemBackInInventory(extracted);
        }
    }
}
