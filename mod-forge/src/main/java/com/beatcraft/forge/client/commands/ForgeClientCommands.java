package com.beatcraft.forge.client.commands;

//? if >=1.21.6 {
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
//?} else {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
*///?}
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import com.beatcraft.commands.BeatcraftCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.fml.common.Mod;

//? if >=1.21.6 {
@Mod.EventBusSubscriber(modid = "beatcraft", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
 //?} else {
/*@Mod.EventBusSubscriber(modid = "beatcraft", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
*///?}
public class ForgeClientCommands {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent e) {
        BeatcraftCommands.registerClient(e.getDispatcher(), CommandSourceStack::sendSystemMessage);
    }

}
