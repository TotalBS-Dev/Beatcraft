package com.beatcraft.neoforge;

import com.beatcraft.Beatcraft;
import com.beatcraft.item.BeatcraftItems;
import com.beatcraft.neoforge.commands.NeoforgeCommands;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Beatcraft.MOD_ID)
public final class BeatcraftNeoForge {
    public BeatcraftNeoForge(IEventBus modEventBus) {
        Beatcraft.init(id -> ModList.get().isLoaded(id));

        modEventBus.addListener(
            (RegisterEvent event) -> event.register(Registries.ITEM, helper -> BeatcraftItems.register(helper::register))
        );

        NeoforgeCommands.init();
    }
}
