package com.beatcraft.forge;

import com.beatcraft.Beatcraft;
import com.beatcraft.forge.commands.ForgeCommands;
import com.beatcraft.item.BeatcraftItems;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Beatcraft.MOD_ID)
public final class BeatcraftForge {
    public BeatcraftForge(FMLJavaModLoadingContext ctx) {
        //? if >= 26.1 {
        /*Beatcraft.init(ModList::isLoaded);
        *///?} else {
        Beatcraft.init(id -> ModList.get().isLoaded(id));
        //?}

        //? if >=1.21.6 {
        RegisterEvent.getBus(ctx.getModBusGroup()).addListener(
            event -> event.register(Registries.ITEM, helper -> BeatcraftItems.register(helper::register))
        );
        //?} else {
        /*ctx.getModEventBus().addListener(
            (RegisterEvent event) -> event.register(Registries.ITEM, helper -> BeatcraftItems.register(helper::register))
        );
        *///?}

        ForgeCommands.init();
    }
}