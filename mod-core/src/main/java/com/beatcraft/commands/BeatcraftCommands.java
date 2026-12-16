package com.beatcraft.commands;

import com.beatcraft.Beatcraft;
import com.beatcraft.interop.BeatcraftNativeError;
import com.beatcraft.interop.Result;
import com.beatcraft.interop.audio.Audio;
import com.beatcraft.interop.audio.AudioSystem;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.commands.Commands;
*///?}

import java.nio.file.Path;
import java.util.Arrays;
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
        dispatcher.register(
            LiteralArgumentBuilder
                .<S>literal("bc")
                .then(
                    LiteralArgumentBuilder
                        .<S>literal("status")
                        .executes(ctx -> {
                            reply.accept(ctx.getSource(), Component.literal("Beatcraft is running"));
                            return 1;
                        })
                )
                .then(
                    LiteralArgumentBuilder
                        .<S>literal("audio")
                        .then(
                            LiteralArgumentBuilder
                                .<S>literal("list")
                                .executes(ctx -> {
                                    var out = String.format("Audio IDs: %s", Arrays.toString(AudioSystem.getAllAudioIds()));
                                    reply.accept(ctx.getSource(), Component.literal(out));
                                    return 1;
                                })
                        )
                        .then(
                            LiteralArgumentBuilder
                                .<S>literal("loadFromFile")
                                .then(
                                    RequiredArgumentBuilder
                                        .<S, String>argument("path", StringArgumentType.string())
                                        .executes(ctx -> {
                                            var path_str = StringArgumentType.getString(ctx, "path");
                                            var path = Path.of(path_str);
                                            var audio = Audio.loadFromFile(Beatcraft.audioSystem, path);
                                            switch (audio) {
                                                case Result.Ok<Audio>(Audio a) -> {
                                                    reply.accept(ctx.getSource(), Component.literal(String.format("Created audio with id: %s", a.getHandle())));
                                                    return 1;
                                                }
                                                case Result.Err(BeatcraftNativeError error) -> {
                                                    reply.accept(ctx.getSource(), Component.literal(error.getMessage()));
                                                    return -1;
                                                }
                                            }
                                        })
                                )
                        )
                        .then(
                            RequiredArgumentBuilder
                                .<S, Long>argument("id", LongArgumentType.longArg())
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("play")
                                        .executes(ctx -> {
                                            var handle = LongArgumentType.getLong(ctx, "id");
                                            var audio = Audio.fromRaw(handle);
                                            if (!audio.isValid()) {
                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                return -1;
                                            }
                                            var time = audio.positionSeconds();
                                            var err0 = audio.seek(time);
                                            if (err0 != null) {
                                                reply.accept(ctx.getSource(), Component.literal(err0.getMessage()));
                                                return -1;
                                            }
                                            var err = audio.play();
                                            if (err != null) {
                                                reply.accept(ctx.getSource(), Component.literal(err.getMessage()));
                                                return -1;
                                            } else {
                                                reply.accept(ctx.getSource(), Component.literal("Playing audio"));
                                                return 1;
                                            }
                                        })
                                )
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("pause")
                                        .executes(ctx -> {
                                            var handle = LongArgumentType.getLong(ctx, "id");
                                            var audio = Audio.fromRaw(handle);
                                            if (!audio.isValid()) {
                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                return -1;
                                            }
                                            audio.pause();
                                            return 1;
                                        })
                                )
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("stop")
                                        .executes(ctx -> {
                                            var handle = LongArgumentType.getLong(ctx, "id");
                                            var audio = Audio.fromRaw(handle);
                                            if (!audio.isValid()) {
                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                return -1;
                                            }
                                            audio.stop();
                                            return 1;
                                        })
                                )
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("length")
                                        .executes(ctx -> {
                                            var handle = LongArgumentType.getLong(ctx, "id");
                                            var audio = Audio.fromRaw(handle);
                                            if (!audio.isValid()) {
                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                return -1;
                                            }
                                            var length = audio.lengthSeconds();
                                            reply.accept(ctx.getSource(), Component.literal(String.format("Audio length is %.2f seconds long", length)));
                                            return 1;
                                        })
                                )
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("time")
                                        .executes(ctx -> {
                                            var handle = LongArgumentType.getLong(ctx, "id");
                                            var audio = Audio.fromRaw(handle);
                                            if (!audio.isValid()) {
                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                return -1;
                                            }
                                            var length = audio.positionSeconds();
                                            reply.accept(ctx.getSource(), Component.literal(String.format("Audio is currently at %.2f seconds", length)));
                                            return 1;
                                        })
                                )
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("destroy")
                                        .executes(ctx -> {
                                            var handle = LongArgumentType.getLong(ctx, "id");
                                            var audio = Audio.fromRaw(handle);
                                            if (!audio.isValid()) {
                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                return -1;
                                            }
                                            audio.destroy();
                                            reply.accept(ctx.getSource(), Component.literal("Destroyed audio"));
                                            return 1;
                                        })
                                )
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("speed")
                                        .then(
                                            RequiredArgumentBuilder
                                                .<S, Float>argument("speed", FloatArgumentType.floatArg(0.001f, 5f))
                                                .executes(ctx -> {
                                                    var handle = LongArgumentType.getLong(ctx, "id");
                                                    var audio = Audio.fromRaw(handle);
                                                    if (!audio.isValid()) {
                                                        reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                        return -1;
                                                    }
                                                    var speed = FloatArgumentType.getFloat(ctx, "speed");
                                                    audio.setSpeed(speed);
                                                    reply.accept(ctx.getSource(), Component.literal(String.format("Set speed to %.2f", speed)));
                                                    return 1;
                                                })
                                        )
                                        .executes(ctx -> {
                                            var handle = LongArgumentType.getLong(ctx, "id");
                                            var audio = Audio.fromRaw(handle);
                                            if (!audio.isValid()) {
                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                return -1;
                                            }
                                            var speed = audio.speed();
                                            reply.accept(ctx.getSource(), Component.literal(String.format("Current speed if %.2f", speed)));
                                            return 1;
                                        })
                                )
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("volume")
                                        .then(
                                            RequiredArgumentBuilder
                                                .<S, Float>argument("volume", FloatArgumentType.floatArg(0f, 1.2f))
                                                .executes(ctx -> {
                                                    var handle = LongArgumentType.getLong(ctx, "id");
                                                    var audio = Audio.fromRaw(handle);
                                                    if (!audio.isValid()) {
                                                        reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                        return -1;
                                                    }
                                                    var volume = FloatArgumentType.getFloat(ctx, "volume");
                                                    audio.setVolume(volume);
                                                    reply.accept(ctx.getSource(), Component.literal(String.format("Set volume to %.2f", volume)));
                                                    return 1;
                                                })
                                        )
                                        .executes(ctx -> {
                                            var handle = LongArgumentType.getLong(ctx, "id");
                                            var audio = Audio.fromRaw(handle);
                                            if (!audio.isValid()) {
                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                return -1;
                                            }
                                            var volume = audio.volume();
                                            reply.accept(ctx.getSource(), Component.literal(String.format("Current volume is %.2f", volume)));
                                            return 1;
                                        })
                                )
                                .then(
                                    LiteralArgumentBuilder
                                        .<S>literal("seek")
                                        .then(
                                            LiteralArgumentBuilder
                                                .<S>literal("to")
                                                .then(
                                                    RequiredArgumentBuilder
                                                        .<S, Float>argument("time", FloatArgumentType.floatArg(0f))
                                                        .executes(ctx -> {
                                                            var handle = LongArgumentType.getLong(ctx, "id");
                                                            var audio = Audio.fromRaw(handle);
                                                            if (!audio.isValid()) {
                                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                                return -1;
                                                            }
                                                            var time = FloatArgumentType.getFloat(ctx, "time");
                                                            var err = audio.seek(time);
                                                            if (err != null) {
                                                                reply.accept(ctx.getSource(), Component.literal(err.getMessage()));
                                                                return -1;
                                                            } else {
                                                                reply.accept(ctx.getSource(), Component.literal(String.format("Seeking to %.2f", time)));
                                                                return 1;
                                                            }
                                                        })
                                                )
                                        )
                                        .then(
                                            LiteralArgumentBuilder
                                                .<S>literal("by")
                                                .then(
                                                    RequiredArgumentBuilder
                                                        .<S, Float>argument("offset", FloatArgumentType.floatArg())
                                                        .executes(ctx -> {
                                                            var handle = LongArgumentType.getLong(ctx, "id");
                                                            var audio = Audio.fromRaw(handle);
                                                            if (!audio.isValid()) {
                                                                reply.accept(ctx.getSource(), Component.literal("Audio is invalid"));
                                                                return -1;
                                                            }
                                                            var offset = FloatArgumentType.getFloat(ctx, "offset");

                                                            var current = audio.positionSeconds();

                                                            var target = current + offset;

                                                            var err = audio.seek(target);
                                                            if (err != null) {
                                                                reply.accept(ctx.getSource(), Component.literal(err.getMessage()));
                                                                return -1;
                                                            } else {
                                                                reply.accept(ctx.getSource(), Component.literal(String.format(
                                                                    "Seeking to %f (%.2f %+.2f)",
                                                                    target,
                                                                    current,
                                                                    offset
                                                                )));
                                                                return 1;
                                                            }
                                                        })
                                                )
                                        )
                                )
                        )
                )
        );
    }

}
