use java_jni_extras::java_class;

use crate::classes::Beatcraft;
use crate::audio_system::{bind_al, JavaAlLink};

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

    }
}
