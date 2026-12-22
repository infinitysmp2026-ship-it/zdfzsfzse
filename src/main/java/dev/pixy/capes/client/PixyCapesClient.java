package dev.pixy.capes.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.pixy.capes.config.CapeType;
import dev.pixy.capes.config.PixyConfig;
import dev.pixy.capes.gui.CapeScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class PixyCapesClient implements ClientModInitializer {
    private static boolean openScreen;

    @Override
    public void onInitializeClient() {
        PixyConfig.load();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openScreen) { openScreen = false; mc.setScreen(new CapeScreen(null)); }
        });

        // "PIXY Capes" button on the pause menu (Esc) -> equip / unequip screen.
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof PauseScreen) {
                Screens.getButtons(screen).add(Button.builder(Component.literal("PIXY Capes"),
                        b -> client.setScreen(new CapeScreen(screen))).bounds(6, 6, 90, 20).build());
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("pixycapes")
                .executes(ctx -> { openScreen = true; return 1; })
                .then(ClientCommandManager.literal("unequip").executes(ctx -> {
                    PixyConfig.get().setEnabled(false);
                    ctx.getSource().sendFeedback(Component.literal("PIXY cape unequipped")); return 1; }))
                .then(ClientCommandManager.literal("equip")
                    .then(ClientCommandManager.argument("cape", StringArgumentType.word())
                        .suggests((c, b) -> { for (CapeType t : CapeType.values()) b.suggest(t.id); return b.buildFuture(); })
                        .executes(ctx -> {
                            CapeType t = CapeType.byId(StringArgumentType.getString(ctx, "cape"));
                            PixyConfig.get().equip(t);
                            ctx.getSource().sendFeedback(Component.translatable(t.langKey).append(" equipped")); return 1; })))));
    }
}
