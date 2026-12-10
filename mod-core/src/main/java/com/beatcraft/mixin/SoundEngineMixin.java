package com.beatcraft.mixin;

import com.beatcraft.Beatcraft;
import com.beatcraft.interop.BeatcraftNativeError;
import com.beatcraft.interop.audio.Audio;
import com.beatcraft.interop.audio.AudioSystem;
import net.minecraft.client.sounds.SoundEngine;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {

    @Inject(
        method = "loadLibrary",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/sounds/SoundEngine;loaded:Z",
            opcode = Opcodes.PUTFIELD,
            shift = At.Shift.AFTER
        )
    )
    private void beatcraft$loadAudioSystem(CallbackInfo ci) {
        AudioSystem.init();
        Beatcraft.LOGGER.info("Initialized audio system.");

        // 0 is ok because AudioSystem::from_existing causes them to never be used.
        Beatcraft.audioSystem = new AudioSystem(0, 0);
        try {
            Beatcraft.testAudio = Audio.loadFromFile(Beatcraft.audioSystem, Path.of("/home/westbot/IdeaProjects/BeatCraft/fabric/run/beatmaps/11f9c (Tenebrous - Swifter1243)/song.egg")).unwrap();
            Beatcraft.testAudio.setVolume(0.2f);
            Beatcraft.testAudio.queuePlay();
        } catch (BeatcraftNativeError e) {
            throw new RuntimeException(e);
        }
    }
}
