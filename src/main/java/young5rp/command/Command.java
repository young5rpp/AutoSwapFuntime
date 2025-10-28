package young5rp.command;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.minecraft.text.Text;

import com.mojang.brigadier.arguments.StringArgumentType;

import java.util.HashMap;
import java.util.Map;

import young5rp.util.Config;

public class Command {
    private static final Map<String, Config> swapConfigs = new HashMap<>();
    private static final Map<Integer, String> keyToConfigMap = new HashMap<>();
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("yswap")
                    .then(ClientCommandManager.argument("fromItem", StringArgumentType.word())
                            .then(ClientCommandManager.argument("toItem", StringArgumentType.word())
                                    .then(ClientCommandManager.argument("key", StringArgumentType.word())
                                            .executes(context -> {
                                                String fromItem = StringArgumentType.getString(context, "fromItem");
                                                String toItem = StringArgumentType.getString(context, "toItem");
                                                String key = StringArgumentType.getString(context, "key");
                                                if (!isValidItem(fromItem) || !isValidItem(toItem)) {
                                                    context.getSource().sendError(Text.literal("§d[AutoSwap] Некоректный предмет. Используйте: totem, shield, gapple, или sphere"));
                                                    return 0;
                                                }
                                                int keyCode = parseKey(key);
                                                if (keyCode == -1) {
                                                    context.getSource().sendError(Text.literal("§d[AutoSwap] Используйте другую клавишу"));
                                                    return 0;
                                                }
                                                if (!swapConfigs.isEmpty()) {
                                                    String[] configKeys = swapConfigs.keySet().toArray(new String[0]);
                                                    for (String configKey : configKeys) {
                                                        Config oldConfig = swapConfigs.get(configKey);
                                                        keyToConfigMap.remove(oldConfig.getKeyCode());
                                                        swapConfigs.remove(configKey);
                                                    }
                                                }
                                                swapConfigs.put(key, new Config(fromItem, toItem, keyCode));
                                                keyToConfigMap.put(keyCode, key);
                                                context.getSource().sendFeedback(Text.literal("§d[AutoSwap] " + fromItem + " §d-> " + toItem + " §dпо кнопке " + key));
                                                return 1;
                                            })
                                    )
                            )
                    )
            );
        });
    }
    private static boolean isValidItem(String item) {
        return item.equals("totem") || item.equals("shield") || item.equals("gapple") || item.equals("sphere");
    }
    private static int parseKey(String key) {
        try {
            if (key.length() > 1) {
                switch (key.toLowerCase()) {
                    case "shift": return 340;
                    case "ctrl": return 341;
                    case "alt": return 342;
                    case "space": return 32;
                    default:
                        if (key.toLowerCase().startsWith("f") && key.length() > 1) {
                            try {
                                int fNum = Integer.parseInt(key.substring(1));
                                if (fNum >= 1 && fNum <= 12) {
                                    return 290 + fNum - 1;
                                }
                            } catch (NumberFormatException e) {
                                return -1;
                            }
                        }
                        return -1;
                }
            }
            return key.toUpperCase().charAt(0);
        } catch (Exception e) {
            return -1;
        }
    }
    public static Config getConfig(String key) {
        return swapConfigs.get(key);
    }
    public static Map<String, Config> getAllConfigs() {
        return swapConfigs;
    }
    public static String getKeyName(int keyCode) {
        switch (keyCode) {
            case 340: return "SHIFT";
            case 341: return "CTRL";
            case 342: return "ALT";
            case 32: return "SPACE";
            default:
                if (keyCode >= 290 && keyCode <= 301) {
                    return "F" + (keyCode - 289);
                }
                return Character.toString((char) keyCode);
        }
    }
    public static Config getConfigByKeyCode(int keyCode) {
        String configKey = keyToConfigMap.get(keyCode);
        if (configKey != null) {
            return swapConfigs.get(configKey);
        }
        return null;
    }
}