package com.typeinscreen.mod;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;

import java.util.LinkedHashMap;
import java.util.Map;

public class TypeInScreenMod implements ModInitializer {
    private static final Map<String, ChatFormatting> COLOR_MAP = new LinkedHashMap<>();

    static {
        COLOR_MAP.put("red", ChatFormatting.RED);
        COLOR_MAP.put("blue", ChatFormatting.BLUE);
        COLOR_MAP.put("purple", ChatFormatting.DARK_PURPLE);
        COLOR_MAP.put("pink", ChatFormatting.LIGHT_PURPLE);
        COLOR_MAP.put("yellow", ChatFormatting.YELLOW);
        COLOR_MAP.put("orange", ChatFormatting.GOLD);
        COLOR_MAP.put("green", ChatFormatting.GREEN);
        COLOR_MAP.put("cyan", ChatFormatting.AQUA);
        COLOR_MAP.put("black", ChatFormatting.BLACK);
        COLOR_MAP.put("white", ChatFormatting.WHITE);
        COLOR_MAP.put("gray", ChatFormatting.GRAY);
    }

    private static final SuggestionProvider<CommandSourceStack> COLOR_SUGGESTIONS = (context, builder) -> {
        String remaining = builder.getRemaining().toLowerCase();
        for (String color : COLOR_MAP.keySet()) {
            if (color.startsWith(remaining)) {
                builder.suggest(color);
            }
        }
        return builder.buildFuture();
    };

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(server ->
                server.getCommands().getDispatcher().register(
                        Commands.literal("type")
                                .then(Commands.argument("color", StringArgumentType.word())
                                        .suggests(COLOR_SUGGESTIONS)
                                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                                .executes(context -> {
                                                    String colorName = StringArgumentType.getString(context, "color").toLowerCase();
                                                    String message = StringArgumentType.getString(context, "message");

                                                    ChatFormatting formatting = COLOR_MAP.get(colorName);
                                                    if (formatting == null) {
                                                        context.getSource().sendFailure(Component.literal("لون غلط! اختار لون من القائمة."));
                                                        return 0;
                                                    }

                                                    MutableComponent titleText = Component.literal(message).withStyle(formatting, ChatFormatting.BOLD);

                                                    for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                                        player.connection.send(new ClientboundSetTitlesAnimationPacket(3, 24, 3));
                                                        player.connection.send(new ClientboundSetTitleTextPacket(titleText));
                                                    }

                                                    return 1;
                                                })))
                )
        );
    }
}
