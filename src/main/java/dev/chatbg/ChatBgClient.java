package dev.chatbg;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;

public class ChatBgClient implements ClientModInitializer {
    private static boolean open = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (open) { open = false; mc.setScreen(new ChatBgScreen(null)); }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("chatbg")
                .executes(c -> { open = true; return 1; })
                .then(ClientCommandManager.argument("percent", IntegerArgumentType.integer(0, 100))
                    .executes(c -> {
                        int p = IntegerArgumentType.getInteger(c, "percent");
                        ChatBgScreen.apply(p / 100.0, true);
                        c.getSource().sendFeedback(Component.literal("Chat background: " + p + "%"));
                        return 1;
                    }))));
    }
}
