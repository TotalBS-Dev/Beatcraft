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
        Beatcraft.init(id -> ModList.get().isLoaded(id));

        ctx.getModEventBus().addListener(
            (RegisterEvent event) -> event.register(Registries.ITEM, helper -> BeatcraftItems.register(helper::register))
        );

        ForgeCommands.init();

    }
}
