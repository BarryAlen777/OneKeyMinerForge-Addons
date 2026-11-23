package cn.blockforge.generated.modad7bbe58.server;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Resolves the optional API by name so ordinary undo works without the backpack mod. */
final class SophisticatedBackpacksBridge {
    private static final String MOD_ID = "sophisticatedbackpacks";
    private static final String PACKAGE = "net.p3pp3rf1y.sophisticatedbackpacks.";
    private static Access access;
    private static boolean lookedUp;

    private SophisticatedBackpacksBridge() { }

    static List<BackpackInventory> carriedBy(ServerPlayer player) {
        if (!lookedUp) {
            lookedUp = true;
            if (ModList.get().isLoaded(MOD_ID)) {
                try {
                    access = Access.load();
                } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                    disable(e);
                }
            }
        }
        if (access == null) return List.of();
        try {
            List<ItemStack> backpacks = new ArrayList<>();
            Object visitor = Proxy.newProxyInstance(access.visitor.getClassLoader(), new Class<?>[]{access.visitor},
                    (proxy, method, args) -> {
                        if (method.getName().equals("accept")) {
                            backpacks.add((ItemStack) args[0]);
                            return false;
                        }
                        return switch (method.getName()) {
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            case "toString" -> "Undo backpack visitor";
                            default -> throw new UnsupportedOperationException(method.getName());
                        };
                    });
            access.visit.invoke(access.provider.invoke(null), player, visitor);

            Set<Object> seenContents = new HashSet<>();
            List<BackpackInventory> inventories = new ArrayList<>();
            for (ItemStack backpack : backpacks) {
                Object wrapper = backpack.getCapability(access.capability).resolve().orElse(null);
                if (wrapper == null || !access.wrapperType.isInstance(wrapper)) continue;
                // Empty backpacks have no contents ID. Copies that share one ID count as one inventory.
                if (!(access.contentsId.invoke(wrapper) instanceof Optional<?> id) || id.isEmpty()
                        || !seenContents.add(id.get())) continue;
                if (access.inventory.invoke(wrapper) instanceof IItemHandlerModifiable handler) {
                    inventories.add(new BackpackInventory(handler, access.infiniteSlot));
                }
            }
            return inventories;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            disable(e);
            return List.of();
        }
    }

    static void disable(Throwable error) {
        access = null;
        GeneratedMod.LOGGER.warn("无法使用精妙背包的库存，撤回将只使用普通物品栏和副手。", error);
    }

    record BackpackInventory(IItemHandlerModifiable handler, Method infiniteSlot) {
        boolean isInfinite(int slot) throws ReflectiveOperationException {
            return Boolean.TRUE.equals(infiniteSlot.invoke(handler, slot));
        }
    }

    private record Access(Class<?> visitor, Class<?> wrapperType, Capability<?> capability, Method provider,
                          Method visit, Method contentsId, Method inventory, Method infiniteSlot) {
        static Access load() throws ReflectiveOperationException {
            Class<?> providerType = Class.forName(PACKAGE + "util.PlayerInventoryProvider");
            Class<?> visitor = Class.forName(providerType.getName() + "$BackpackInventorySlotConsumer");
            Class<?> capabilityType = Class.forName(PACKAGE + "api.CapabilityBackpackWrapper");
            Capability<?> capability = (Capability<?>) capabilityType.getMethod("getCapabilityInstance").invoke(null);
            Class<?> wrapper = Class.forName(PACKAGE + "backpack.wrapper.IBackpackWrapper");
            Method inventory = wrapper.getMethod("getInventoryHandler");
            return new Access(visitor, wrapper, capability, providerType.getMethod("get"),
                    providerType.getMethod("runOnBackpacks", Player.class, visitor), wrapper.getMethod("getContentsUuid"),
                    inventory, inventory.getReturnType().getMethod("isInfinite", int.class));
        }
    }
}
