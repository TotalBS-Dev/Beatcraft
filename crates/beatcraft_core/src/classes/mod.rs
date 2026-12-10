#![allow(deprecated)] // TODO: remove when jni updates
use java_jni_extras::*;
use jni::{jni_str, Env, JValue};
use jni::strings::JNIStr;

use crate::{GlbCls, JavaTypes, TYPES};

pub mod info;
pub mod beatmap;
pub mod audio;
pub mod java;

fn get_global_class<S>(env: &mut Env, name: S) -> jni::errors::Result<GlbCls>
where
    S: AsRef<JNIStr>,
{
    let cls = env.find_class(name)?;
    env.new_global_ref(cls)
}

fn init_types(env: &mut Env<'_>) -> jni::errors::Result<()> {
    let types = JavaTypes {
        i8: get_global_class(env, jni_str!("java/lang/Byte"))?,
        i16: get_global_class(env, jni_str!("java/lang/Short"))?,
        i32: get_global_class(env, jni_str!("java/lang/Integer"))?,
        i64: get_global_class(env, jni_str!("java/lang/Long"))?,
        u8: get_global_class(
            env,
            jni_str!("com/beatcraft/interop/unsigned/UByte"),
        )?,
        u16: get_global_class(
            env,
            jni_str!("com/beatcraft/interop/unsigned/UShort"),
        )?,
        u32: get_global_class(
            env,
            jni_str!("com/beatcraft/interop/unsigned/UInt"),
        )?,
        u64: get_global_class(
            env,
            jni_str!("com/beatcraft/interop/unsigned/ULong"),
        )?,
        f32: get_global_class(env, jni_str!("java/lang/Float"))?,
        f64: get_global_class(env, jni_str!("java/lang/Double"))?,
        bool: get_global_class(env, jni_str!("java/lang/Boolean"))?,
        string: get_global_class(env, jni_str!("java/lang/String"))?,
        error: get_global_class(
            env,
            jni_str!("com/beatcraft/interop/BeatcraftNativeError"),
        )?,
        vec2: get_global_class(env, jni_str!("org/joml/Vector2f"))?,
        vec3: get_global_class(env, jni_str!("org/joml/Vector3f"))?,
        vec4: get_global_class(env, jni_str!("org/joml/Vector4f"))?,
        quat: get_global_class(env, jni_str!("org/joml/Quaternionf"))?,
        mat4: get_global_class(env, jni_str!("org/joml/Matrix4f"))?,
        u8buf: get_global_class(env, jni_str!("[B"))?,
        object: get_global_class(env, jni_str!("java/lang/Object"))?,
    };

    unsafe { TYPES.write(types) };

    Ok(())
}

pub(crate) fn jtypes() -> &'static JavaTypes {
    unsafe { TYPES.assume_init_ref() }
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
            info::_validate_interfaces(env)?;
            beatmap::_validate_interfaces(env)?;

            Beatcraft::logInfo(env, "Native library loaded.")?;
        }
    }
}

java_class! {
    package com.beatcraft.interop;

    class BeatcraftNativeError {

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
pub use java_result::Result as JavaResult;

impl<'l> BeatcraftNativeError<'l> {
    pub fn new(env: &mut Env<'l>, error: &str, message: &str) -> jni::errors::Result<Self> {
        let error = env.new_string(error)?;
        let message = env.new_string(message)?;
        Ok(java_expr!(#new com.beatcraft.interop.BeatcraftNativeError(&error, &message) #["(Ljava/lang/String;Ljava/lang/String;)V"]).into())

    }
}







