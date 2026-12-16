use std::ptr;
use std::sync::Arc;
use beatcraft_audiolib::AudioError;
use java_jni_extras::java_class;
use jni::{jni_str, Env, jni_sig, JValue};
use jni::objects::JObject;
use crate::classes::{Beatcraft, BeatcraftNativeError};
use crate::audio_system::{bind_al, JavaAlLink};
use crate::{JavaAudioSystem, DATA, with_data, create_primitive_array};
use crate::type_map::DataKey;

/// Use this because the Arc<> part is important!!
pub type JavaAudio = Arc<beatcraft_audiolib::Audio<JavaAlLink>>;

/// Asks LWJGL for an OpenAL function address. Zero means it doesn't exist.
fn lookup(env: &mut Env, name: &str) -> jni::errors::Result<usize> {
    let name = env.new_string(name)?;
    let address = env
        .call_static_method(
            jni_str!("org/lwjgl/openal/AL10"),
            jni_str!("alGetProcAddress"),
            jni_sig!("(Ljava/lang/CharSequence;)J"),
            &[JValue::Object(&name)],
        )?
        .j()?;
    Ok(address as usize)
}


fn bind(env: &mut Env) -> jni::errors::Result<bool> {
    macro_rules! link {
        ($($field:ident => $symbol:literal),* $(,)?) => {
            JavaAlLink {
                $($field: {
                    let address = lookup(env, $symbol)?;
                    if address == 0 {
                        Beatcraft::logError(env, format!("Missing OpenAL function: {}", $symbol))?;
                        return Ok(false);
                    }
                    // SAFETY: LWJGL returned this address for that function name
                    unsafe { std::mem::transmute::<usize, _>(address) }
                },)*
            }
        };
    }

    let links = link!(
        gen_buffers => "alGenBuffers",
        gen_sources => "alGenSources",
        gen_filters => "alGenFilters",
        filter_i => "alFilteri",
        filter_f => "alFilterf",
        get_source_i => "alGetSourcei",
        get_source_f => "alGetSourcef",
        source_unqueue_buffers => "alSourceUnqueueBuffers",
        buffer_data => "alBufferData",
        source_queue_buffers => "alSourceQueueBuffers",
        source_play => "alSourcePlay",
        source_pause => "alSourcePause",
        source_stop => "alSourceStop",
        source_i => "alSourcei",
        source_f => "alSourcef",
        delete_sources => "alDeleteSources",
        delete_filters => "alDeleteFilters",
        delete_buffers => "alDeleteBuffers",
        get_error => "alGetError",
    );

    // SAFETY: every address was looked up by its OpenAL name above
    unsafe { bind_al(links) }
    Ok(true)
}

java_class! {
    package com.beatcraft.interop.audio;

    class AudioSystem {
        static native fn bindOpenAl() -> boolean {
            bind(env)?
        }

        handle: long;

        static native fn fromExisting(instance: AudioSystem) {
            let system = JavaAudioSystem::from_existing(ptr::null_mut(), ptr::null_mut());

            let id = DATA.with_borrow_mut(|data| {
                data.insert(system)
            });

            #instance.handle = id;
        }

        static native fn getAllAudioIds() -> long[] {
            let ids: Vec<i64> = DATA.with_borrow(|data| {
                data.get_ids_for_type::<JavaAudio>()
                .map(|k| u64::from(k) as i64)
                .collect()
            });

            create_primitive_array(env, ids)?
        }

        native fn update() {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow_mut(|data| {
                if let Some(system) = data.get_mut::<JavaAudioSystem>(id) {
                    system.update();
                }
            });
        }

        native fn destroy() {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow_mut(|data| {
                data.remove::<JavaAudioSystem>(id)
            });
        }

    }
}

use crate::classes::BeatcraftResult;

java_class! {
    package com.beatcraft.interop.audio;

    import java.lang.Float;

    use crate::classes::audio::com.beatcraft.interop.audio.AudioSystem;
    use crate::classes::java::java.nio.file.Path;
    use crate::classes::com.beatcraft.interop.BeatcraftNativeError;

    class Audio {
        handle: long;

        /// Loads audio from a `.ogg` audio file.
        static native fn loadFromFile(audio_system: AudioSystem, path: Path) -> Object {
            let audio_sys_id: DataKey = { #audio_system.handle }.into();

            let path = path.to_rust(env)?;

            let err: Result<_, AudioError> = DATA.with_borrow_mut(|data| {
                let Some(system) = data.get_mut::<JavaAudioSystem>(audio_sys_id) else {
                    return Ok(Err(()));
                };

                let audio = beatcraft_audiolib::Audio::new(system, &path)?;

                let id = data.insert(audio);

                Ok(Ok(id))
            });

            match err {
                Ok(Ok(id)) => {
                    let audio = #alloc Audio();
                    #audio.handle = id;
                    let u: u64 = id.into();
                    Beatcraft::logInfo(env, format!("Created new Audio instance handle={id:?} {u}"))?;
                    BeatcraftResult::Ok(env, &audio)?
                },
                Ok(Err(())) => {
                    let err = BeatcraftNativeError::new(env, "NullPointer", "audioSystem is null")?;
                    BeatcraftResult::Err(env, &err)?
                }
                Err(e) => {
                    let err = BeatcraftNativeError::new(env, "AudioError", &e.to_string())?;
                    BeatcraftResult::Err(env, &err)?
                }
            }
        }

        /// Tries to start playing the audio.
        /// If the audio is not ready os some other error has occurred,
        /// then a `BeatcraftNativeError` is returned
        native fn play() -> BeatcraftNativeError {
            let err = with_data(env, &this, |audio: &JavaAudio| {
                audio.play()
            })?.unwrap_or_else(|| Ok(()));

            if let Err(e) = err {
                let e = BeatcraftNativeError::new(env, "PlaybackError", &e.to_string())?;
                return Ok(e)
            }

            JObject::null().into()
        }

        /// Tells the audio to start playing as soon as it's ready.
        native fn queuePlay() {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.queue_play()
            })?;
        }

        native fn pause() {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.pause();
            })?;
        }

        native fn stop() {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.stop();
            })?;
        }

        native fn seek(second: float) -> BeatcraftNativeError {
            let err = with_data(env, &this, |audio: &JavaAudio| {
                audio.seek(second)
            })?.unwrap_or_else(|| Ok(()));

            if let Err(e) = err {
                let err = BeatcraftNativeError::new(env, "PlaybackError", &e.to_string())?;
                return Ok(err)
            }
            JObject::null().into()
        }

        native fn isPlaying() -> boolean {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.is_playing()
            })?.unwrap_or_default()
        }

        native fn isPaused() -> boolean {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.is_paused()
            })?.unwrap_or_default()
        }

        native fn isStopped() -> boolean {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.is_stopped()
            })?.unwrap_or_default()
        }

        /// Returns NAN if the audio is not valid.
        native fn positionSeconds() -> float {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.position_seconds()
            })?.unwrap_or(f32::NAN)
        }

        native fn speed() -> float {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.speed()
            })?.unwrap_or(f32::NAN)
        }

        native fn volume() -> float {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.volume()
            })?.unwrap_or(f32::NAN)
        }

        /// In rare cases the audio length may be unavailable, thus returning null.
        native fn lengthSeconds() -> Float {
            with_data(env, &this, |env: &mut Env<'c>, audio: &JavaAudio| -> jni::errors::Result<_> {
                match audio.length_seconds() {
                    Some(f) => {
                        Ok(#new Float(f) #["(F)V"])
                    }
                    None => Ok(JObject::null())
                }
            })?.unwrap_or_else(|| Ok(JObject::null()))?
        }

        native fn setVolume(volume: float) {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.set_volume(volume);
            })?;
        }

        /// Sets the speed/pitch
        native fn setSpeed(speed: float) {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.set_speed(speed);
            })?;
        }

        /// Resets playback speed to 1.0
        native fn resetSpeed() {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.reset_speed();
            })?;
        }

        /// Enables obstacle muffling effect.
        native fn enableFx() {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.enable_fx();
            })?;
        }

        /// Disables obstacle muffling effect.
        native fn disableFx() {
            with_data(env, &this, |audio: &JavaAudio| {
                audio.disable_fx();
            })?;
        }

        /// Destroys the audio object.
        /// continuing to use the audio after this
        /// will do nothing or return errors.
        native fn destroy() {
            let id: DataKey = { #this.handle }.into();
            DATA.with_borrow_mut(|data| {
                data.remove::<JavaAudio>(id);
            });
        }

        native fn isValid() -> boolean {
            with_data(env, &this, |_audio: &JavaAudio| {
                true
            })?.unwrap_or_default()
        }

    }
}









