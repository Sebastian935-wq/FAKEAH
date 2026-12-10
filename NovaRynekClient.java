package pl.novarynek;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NovaRynekClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("NovaRynek");
    private static ClientWorld pendingWorld;

    @Override
    public void onInitializeClient() {
        MarketCommands.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (pendingWorld == null) return;
            ClientWorld requestedWorld = pendingWorld;
            pendingWorld = null;
            if (client.world != requestedWorld || client.player == null) return;
            // Nie zastępuj GUI otwartego w międzyczasie przez serwer.
            if (client.currentScreen != null && !(client.currentScreen instanceof ChatScreen)) return;
            client.setScreen(new MarketScreen(client));
        });
    }

    public static void requestOpen(MinecraftClient client) {
        // Odroczenie do ticka: ekran czatu zdąży się zamknąć po komendzie.
        pendingWorld = client.world;
    }

    public static void chat(MinecraftClient client, Text message) {
        client.inGameHud.getChatHud().addMessage(message);
    }
}
