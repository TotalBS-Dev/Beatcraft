package com.beatcraft.forge.commands;

import com.beatcraft.commands.BeatcraftCommands;
import net.minecraftforge.event.RegisterCommandsEvent;
//? if <1.21.6 {
/*import net.minecraftforge.common.MinecraftForge;
*///?}

public class ForgeCommands {
    public static void init() {
        //? if >=1.21.6 {
        RegisterCommandsEvent.BUS.addListener(
            e -> BeatcraftCommands.registerServer(e.getDispatcher())
        );
        //?} else {
        /*MinecraftForge.EVENT_BUS.addListener(
            (RegisterCommandsEvent e) -> BeatcraftCommands.registerServer(e.getDispatcher())
        );
        *///?}
    }
}