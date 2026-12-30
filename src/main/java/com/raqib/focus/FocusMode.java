package com.raqib.focus;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

public class FocusMode implements ClientModInitializer {
    public static final String FAKE_NAME = "PEEJ45";
    public static volatile boolean enabled = false;
    private static volatile Pattern pattern;
    // Remember names, so old chat stays hidden after a player leaves
    private static final Set<String> names = new HashSet<>();

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommands.literal("focus")
                .then(ClientCommands.literal("mode")
                    .then(ClientCommands.literal("on").executes(c -> {
                        enabled = true;
                        c.getSource().sendFeedback(Component.literal("Focus mode ON"));
                        return 1;
                    }))
                    .then(ClientCommands.literal("off").executes(c -> {
                        enabled = false;
                        c.getSource().sendFeedback(Component.literal("Focus mode OFF"));
                        return 1;
                    })))));

        ClientTickEvents.END_CLIENT_TICK.register(FocusMode::update);
    }

    private static void update(Minecraft client) {
        if (client.getConnection() == null || client.player == null) {
            names.clear();
            pattern = null;
            return;
        }
        boolean changed = false;
        // Duel servers may hide opponents from the tab list, so check nearby players too
        if (client.level != null) {
            for (var other : client.level.players()) {
                String n = other.getGameProfile().name();
                if (other != client.player && n.matches("[A-Za-z0-9_]{3,16}")) {
                    changed |= names.add(n);
                }
            }
        }
        for (PlayerInfo info : client.getConnection().getOnlinePlayers()) {
            String name = info.getProfile().name();
            boolean self = info.getProfile().id().equals(client.player.getUUID());
            if (!self && name.matches("[A-Za-z0-9_]{3,16}")) {
                changed |= names.add(name);
            }
        }
        if (changed) {
            pattern = Pattern.compile("(?:(?<=\u00a7.)|(?<![A-Za-z0-9_]))(?:"
                + String.join("|", names) + ")(?![A-Za-z0-9_])");
        }
    }

    public static String hide(String text) {
        Pattern p = pattern;
        if (!enabled || p == null) return text;
        return p.matcher(text).replaceAll(FAKE_NAME);
    }
}
