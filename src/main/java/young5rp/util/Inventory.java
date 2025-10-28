package young5rp.util;

import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.item.Item;

public class Inventory {
    private static boolean isSwapping = false;
    private static final boolean ENABLE_OPEN_DELAY = true;
    private static final boolean ENABLE_CLICK_DELAY = false;
    private static final boolean ENABLE_CLOSE_DELAY = true;
    private static final int OPEN_DELAY_MS = 50;
    private static final int CLICK_DELAY_MS = 30;
    private static final int CLOSE_DELAY_MS = 55;
    public static void swapItems(MinecraftClient client, String fromItem, String toItem) {
        if (client.player == null || isSwapping) return;
        Item fromItemType = getItemFromString(fromItem);
        Item toItemType = getItemFromString(toItem);
        boolean swapFromOffhandToInventory = client.player.getOffHandStack().getItem().equals(fromItemType);
        boolean swapFromInventoryToOffhand = client.player.getOffHandStack().getItem().equals(toItemType);
        if (!swapFromOffhandToInventory && !swapFromInventoryToOffhand) {
            return;
        }
        final Item targetItemType = swapFromOffhandToInventory ? toItemType : fromItemType;
        final int slot = findItemInInventory(client, targetItemType);
        if (slot == -1) return;
        final boolean wasSprinting = client.player.isSprinting();
        final boolean isReverseSwap = swapFromInventoryToOffhand;
        isSwapping = true;
        client.execute(() -> {
            client.setScreen(new InventoryScreen(client.player));
            if (ENABLE_OPEN_DELAY) {
                new Thread(() -> {
                    try {
                        Thread.sleep(OPEN_DELAY_MS);
                        performSwap(client, slot, isReverseSwap, wasSprinting);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        isSwapping = false;
                    }
                }).start();
            } else {
                performSwap(client, slot, isReverseSwap, wasSprinting);
            }
        });
    }
    private static void performSwap(MinecraftClient client, int slot, boolean isReverseSwap, boolean wasSprinting) {
        client.execute(() -> {
            if (client.player.currentScreenHandler == null) {
                isSwapping = false;
                return;
            }
            final int offhandSlot = 45;
            final int targetSlot = slot;
            if (isReverseSwap) {
                performClickWithDelay(client, offhandSlot, 0, SlotActionType.PICKUP, 0);
                performClickWithDelay(client, targetSlot, 0, SlotActionType.PICKUP, 1);
                performClickWithDelay(client, offhandSlot, 0, SlotActionType.PICKUP, 2);
            } else {
                performClickWithDelay(client, targetSlot, 0, SlotActionType.PICKUP, 0);
                performClickWithDelay(client, offhandSlot, 0, SlotActionType.PICKUP, 1);
                performClickWithDelay(client, targetSlot, 0, SlotActionType.PICKUP, 2);
            }
            if (ENABLE_CLOSE_DELAY) {
                new Thread(() -> {
                    try {
                        Thread.sleep(CLOSE_DELAY_MS);
                        client.execute(() -> {
                            client.player.closeHandledScreen();
                            isSwapping = false;
                            if (wasSprinting && client.player != null) {
                                client.options.sprintKey.setPressed(true);
                            }
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        isSwapping = false;
                    }
                }).start();
            } else {
                client.execute(() -> {
                    client.player.closeHandledScreen();
                    isSwapping = false;
                    if (wasSprinting && client.player != null) {
                        client.options.sprintKey.setPressed(true);
                    }
                });
            }
        });
    }
    private static void performClickWithDelay(MinecraftClient client, int slot, int button, SlotActionType action, int clickIndex) {
        if (ENABLE_CLICK_DELAY && clickIndex > 0) {
            new Thread(() -> {
                try {
                    Thread.sleep(CLICK_DELAY_MS);
                    client.execute(() -> {
                        client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, slot, button, action, client.player);
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        } else {
            client.execute(() -> {
                client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId, slot, button, action, client.player);
            });
        }
    }
    private static Item getItemFromString(String itemStr) {
        switch (itemStr) {
            case "totem": return Items.TOTEM_OF_UNDYING;
            case "shield": return Items.SHIELD;
            case "gapple": return Items.GOLDEN_APPLE;
            case "sphere": return Items.PLAYER_HEAD;
            default: return Items.AIR;
        }
    }
    private static int findItemInInventory(MinecraftClient client, Item item) {
        if (client.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).getItem().equals(item)) {
                return i + 36;
            }
        }
        for (int i = 9; i < 36; i++) {
            if (client.player.getInventory().getStack(i).getItem().equals(item)) {
                return i;
            }
        }
        return -1;
    }
}