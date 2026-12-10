use std::sync::Arc;
use beatcraft_audiolib::AudioError;
use java_jni_extras::java_class;
use jni::objects::JObject;
use crate::classes::{Beatcraft, BeatcraftNativeError};
use crate::audio_system::{bind_al, JavaAlLink};
use crate::{JavaAudioSystem, DATA};
use crate::type_map::DataKey;

/// Use this because the Arc<> part is important!!
pub type JavaAudio = Arc<beatcraft_audiolib::Audio<JavaAlLink>>;

java_class! {
    package com.beatcraft.interop.audio;

    class AudioSystem {
        static native fn bindOpenAl(
            gen_buffers: long,
            gen_sources: long,
            gen_filters: long,
            filter_i: long,
            filter_f: long,
            get_source_i: long,
            source_unqueue_buffers: long,
            buffer_data: long,
            source_queue_buffers: long,
            source_play: long,
            source_pause: long,
            source_stop: long,
            source_i: long,
            source_f: long,
            delete_sources: long,
            delete_filters: long,
            delete_buffers: long,
            get_error: long,
        ) -> boolean {
            macro_rules! link {
                ($($name:ident),*) => {
                    JavaAlLink {
                        $($name: if $name == 0 {
                            Beatcraft::logError(env, format!("Missing OpenAL function: {}", stringify!($name)))?;
                            return Ok(false);
                        } else {
                            unsafe { std::mem::transmute::<usize, _>($name as usize) }
                        }),*
                    }
                };
            }

            let links = link!(
                gen_buffers,
                gen_sources,
                gen_filters,
                filter_i,
                filter_f,
                get_source_i,
                source_unqueue_buffers,
                buffer_data,
                source_queue_buffers,
                source_play,
                source_pause,
                source_stop,
                source_i,
                source_f,
                delete_sources,
                delete_filters,
                delete_buffers,
                get_error
            );

            // SAFETY: Java looked up each address.
            unsafe { bind_al(links) }

            true
        }

        handle: long;

        static native fn fromExisting(device: long, context: long, instance: AudioSystem) {
            let system = JavaAudioSystem::from_existing(device as *mut _, context as *mut _);

            let id = DATA.with_borrow_mut(|data| {
                data.insert(system)
            });

            #instance.handle = id;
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

            let id: DataKey = { #this.handle }.into();

            let err = DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.play()
                } else { Ok(()) }
            });

            if let Err(e) = err {
                let e = BeatcraftNativeError::new(env, "PlaybackError", &e.to_string())?;
                return Ok(e)
            }

            JObject::null().into()
        }

        /// Tells the audio to start playing as soon as it's ready.
        native fn queuePlay() {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.queue_play();
                }
            });
        }

        native fn pause() {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.pause();
                }
            });
        }

        native fn stop() {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.stop();
                }
            });
        }

        native fn seek(second: float) -> BeatcraftNativeError {
            let id: DataKey = { #this.handle }.into();

            let err = DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.seek(second)
                } else { Ok(()) }
            });

            if let Err(e) = err {
                let err = BeatcraftNativeError::new(env, "PlaybackError", &e.to_string())?;
                return Ok(err)
            }
            JObject::null().into()
        }

        native fn isPlaying() -> boolean {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.is_playing()
                } else { false }
            })
        }

        native fn isPaused() -> boolean {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.is_paused()
                } else { false }
            })
        }

        native fn isStopped() -> boolean {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.is_stopped()
                } else { false }
            })
        }

        /// Returns NAN if the audio is not valid.
        native fn positionSeconds() -> float {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.position_seconds()
                } else { f32::NAN }
            })
        }

        /// In rare cases the audio length may be unavailable, thus returning null.
        native fn lengthSeconds() -> Float {
            let id: DataKey = { #this.handle }.into();

            DATA.with_borrow(|data| -> Result<_, jni::errors::Error> {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    match audio.length_seconds() {
                        Some(f) => {
                            Ok(#new Float(f) #["(F)V"])
                        }
                        None => Ok(JObject::null())
                    }
                } else {
                    Ok(JObject::null())
                }
            })?
        }

        native fn setVolume(volume: float) {
            let id: DataKey = { #this.handle }.into();
            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.set_volume(volume);
                }
            });
        }

        /// Sets the speed/pitch
        native fn setSpeed(speed: float) {
            let id: DataKey = { #this.handle }.into();
            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.set_speed(speed);
                }
            });
        }

        /// Resets playback speed to 1.0
        native fn resetSpeed() {
            let id: DataKey = { #this.handle }.into();
            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.reset_speed();
                }
            });
        }

        /// Enables obstacle muffling effect.
        native fn enableFx() {
            let id: DataKey = { #this.handle }.into();
            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.enable_fx();
                }
            });
        }

        /// Disables obstacle muffling effect.
        native fn disableFx() {
            let id: DataKey = { #this.handle }.into();
            DATA.with_borrow(|data| {
                if let Some(audio) = data.get::<JavaAudio>(id) {
                    audio.disable_fx();
                }
            });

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

    }
}









