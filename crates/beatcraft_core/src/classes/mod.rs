// TODO: remove when jni updates
#![allow(deprecated)]

use std::sync::OnceLock;
use java_jni_extras::*;
use jni::{jni_str, Env};
use jni::objects::JClass;
use jni::refs::Global;
use jni::strings::JNIStr;
use crate::classes::audio::{Audio, AudioSystem};
use crate::classes::info::Info;

pub use java_result::Result as BeatcraftResult;

pub mod info;
pub mod beatmap;
pub mod audio;
pub mod java;
pub mod render;

pub type GlbCls = Global<JClass<'static>>;

/// Held only to keep these classes loaded.
static CLASSES: OnceLock<Vec<GlbCls>> = OnceLock::new();

const REQUIRED: &[&JNIStr] = &[
    jni_str!("com/beatcraft/interop/unsigned/UByte"),
    jni_str!("com/beatcraft/interop/unsigned/UShort"),
    jni_str!("com/beatcraft/interop/unsigned/UInt"),
    jni_str!("com/beatcraft/interop/unsigned/ULong"),
    jni_str!("com/beatcraft/interop/BeatcraftNativeError"),
    jni_str!("org/joml/Vector2f"),
    jni_str!("org/joml/Vector3f"),
    jni_str!("org/joml/Vector4f"),
    jni_str!("org/joml/Quaternionf"),
    jni_str!("org/joml/Matrix4f"),
];

/// Loads every required class, failing on the first one that is missing.
pub(crate) fn init_types(env: &mut Env<'_>) -> jni::errors::Result<()> {
    let classes = REQUIRED
        .iter()
        .map(|&name| {
            let class = env.find_class(name)?;
            env.new_global_ref(class)
        })
        .collect::<jni::errors::Result<Vec<_>>>()?;
    let _ = CLASSES.set(classes);
    Ok(())
}

java_class! {
    package com.beatcraft;

    class Beatcraft {
        static fn logInfo(msg: String);
        static fn logWarn(msg: String);
        static fn logDebug(msg: String);
        static fn logError(msg: String);
    }
}

java_class! {
    package com.beatcraft.interop;

    class BeatcraftCore {
        /// Initializes all native systems.
        static native fn init() {
            init_types(env)?;
            BeatcraftCore::_validate_interface(env)?;
            AudioSystem::_validate_interface(env)?;
            Audio::_validate_interface(env)?;
            Info::_validate_interface(env)?;

            Beatcraft::logInfo(env, "Native library loaded.")?;
        }
    }
}

java_class! {
    package com.beatcraft.interop;

    class BeatcraftNativeError {

    }
}

impl<'l> BeatcraftNativeError<'l> {
    pub fn new(env: &mut Env<'l>, error: &str, message: &str) -> jni::errors::Result<Self> {
        let error = env.new_string(error)?;
        let message = env.new_string(message)?;
        Ok(java_expr!(#new com.beatcraft.interop.BeatcraftNativeError(&error, &message) #["(Ljava/lang/String;Ljava/lang/String;)V"]).into())

    }
}

/// section of the type so that Result stays as rust's name
pub mod java_result {
    use java_jni_extras::java_class;
    use jni::{jni_str, Env, jni_sig};
    use jni::objects::JObject;
    use crate::classes::BeatcraftNativeError;

    java_class! {
        package com.beatcraft.interop;

        class Result {

        }
    }

    impl<'l> Result<'l> {
        pub fn Ok(env: &mut Env<'l>, value: &JObject) -> jni::errors::Result<JObject<'l>> {
            env.new_object(
                jni_str!("com/beatcraft/interop/Result$Ok"),
                jni_sig!("(Ljava/lang/Object;)V"),
                &[value.into()],
            )
        }
        pub fn Err(env: &mut Env<'l>, error: &BeatcraftNativeError) -> jni::errors::Result<JObject<'l>> {
            env.new_object(
                jni_str!("com/beatcraft/interop/Result$Err"),
                jni_sig!("(Lcom/beatcraft/interop/BeatcraftNativeError;)V"),
                &[error.into()],
            )
        }
    }

}


