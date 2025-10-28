package young5rp.keybind;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import java.util.Map;

import young5rp.command.Command;
import young5rp.util.Inventory;
import young5rp.util.Config;

public class Keybind {
    private static boolean[] wasPressed = new boolean[350];
    public static void registerKeybinds() {
    }
    public static void checkKeybinds(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) return;
        Map<String, Config> configs = Command.getAllConfigs();
        for (Map.Entry<String, Config> entry : configs.entrySet()) {
            Config config = entry.getValue();
            int keyCode = config.getKeyCode();
            boolean isPressed = InputUtil.isKeyPressed(client.getWindow().getHandle(), keyCode);
            if (isPressed && !wasPressed[keyCode]) {
                performSwap(client, config);
            }
            wasPressed[keyCode] = isPressed;
        }
    }
    private static void performSwap(MinecraftClient client, Config config) {
        String fromItem = config.getFromItem();
        String toItem = config.getToItem();
        String keyName = Command.getKeyName(config.getKeyCode());
        Inventory.swapItems(client, fromItem, toItem);
    }
}