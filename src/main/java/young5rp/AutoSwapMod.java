package young5rp;

import young5rp.command.Command;
import young5rp.keybind.Keybind;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class AutoSwapMod implements ModInitializer {
    @Override
    public void onInitialize() {
        Command.register();
        Keybind.registerKeybinds();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Keybind.checkKeybinds(client);
        });
    }
}