package com.beatcraft.neoforge.client.commands;

import com.beatcraft.commands.BeatcraftCommands;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = "beatcraft", value = Dist.CLIENT)
public class NeoforgeClientCommands {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent e) {
        BeatcraftCommands.registerClient(e.getDispatcher(), CommandSourceStack::sendSystemMessage);
    }

}
