package com.beatcraft.forge.client.commands;

import com.beatcraft.commands.BeatcraftCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
    modid = "beatcraft",
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class ForgeClientCommands {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent e) {
        BeatcraftCommands.registerClient(e.getDispatcher(), CommandSourceStack::sendSystemMessage);
    }

}
