package com.beatcraft.fabric.commands;

import com.beatcraft.commands.BeatcraftCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class FabricCommands {

    public static void init() {
        CommandRegistrationCallback.EVENT.register(
            (dispatcher, registries, environment) -> BeatcraftCommands.registerServer(dispatcher)
        );
        ClientCommandRegistrationCallback.EVENT.register(
            (dispatcher, registries) -> BeatcraftCommands.registerClient(dispatcher, FabricClientCommandSource::sendFeedback)
        );
    }

}
