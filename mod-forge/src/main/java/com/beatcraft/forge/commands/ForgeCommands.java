package com.beatcraft.forge.commands;

import com.beatcraft.commands.BeatcraftCommands;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;

public class ForgeCommands {

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(
            (RegisterCommandsEvent e) -> BeatcraftCommands.registerServer(e.getDispatcher())
        );
    }

}
