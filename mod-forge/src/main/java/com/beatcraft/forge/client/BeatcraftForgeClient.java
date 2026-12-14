package com.beatcraft.forge.client;

//? if >=1.21.6 {
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
//?} else {
/*import net.minecraftforge.eventbus.api.SubscribeEvent;
 *///?}
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;


//? if >=1.21.6 {
@Mod.EventBusSubscriber(modid = "beatcraft", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
//?} else {
/*@Mod.EventBusSubscriber(modid = "beatcraft", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
 *///?}
public class BeatcraftForgeClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {});
    }

}
