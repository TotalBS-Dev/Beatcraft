package com.beatcraft.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.commands.Commands;
*///?}

import java.util.function.BiConsumer;

public class BeatcraftCommands {

    public static void registerServer(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(LiteralArgumentBuilder.<CommandSourceStack>literal("beatcraft")
            //? if >=1.21.11 {
            /*.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            *///?} else {
            .requires(source -> source.hasPermission(2))
            //?}
            .then(LiteralArgumentBuilder.<CommandSourceStack>literal("reload")
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal("Reloaded"), true);
                    return 1;
                })));
    }

    public static <S> void registerClient(CommandDispatcher<S> dispatcher, BiConsumer<S, Component> reply) {
        dispatcher.register(LiteralArgumentBuilder.<S>literal("bc")
            .then(LiteralArgumentBuilder.<S>literal("status")
                .executes(ctx -> {
                    reply.accept(ctx.getSource(), Component.literal("Beatcraft is running"));
                    return 1;
                })));
    }

}
