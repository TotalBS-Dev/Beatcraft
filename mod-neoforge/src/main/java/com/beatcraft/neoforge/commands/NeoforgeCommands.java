package com.beatcraft.neoforge.commands;

import com.beatcraft.commands.BeatcraftCommands;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class NeoforgeCommands {

    public static void init() {
        NeoForge.EVENT_BUS.addListener(
            (RegisterCommandsEvent e) -> BeatcraftCommands.registerServer(e.getDispatcher())
        );
    }

}
