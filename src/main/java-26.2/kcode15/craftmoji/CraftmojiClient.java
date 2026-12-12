package dev.kcode15.craftmoji;

import net.minecraft.client.Minecraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;

public final class CraftmojiClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EmojiCatalog.load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
                dispatcher.register(ClientCommands.literal("craftmoji")
                        .executes(context -> {
                            Minecraft.getInstance().gui.setScreen(new EmojiPickerScreen());
                            return 1;
                        })));
    }
}
