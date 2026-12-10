#![allow(non_snake_case, static_mut_refs)]

use std::cell::RefCell;
use crate::audio_system::JavaAlLink;
use crate::type_map::TypeMap;

pub mod classes;
mod type_map;
pub mod audio_system;

pub type JavaAudioSystem = beatcraft_audiolib::AudioSystem<JavaAlLink>;

thread_local! {
    /// Safety:
    /// Passing raw pointers to java may be unsafe (in the modding environment at least),
    /// so as a precaution, all objects are ID'd and
    /// must be looked up, instead of assuming pointers are valid.
    pub static DATA: RefCell<TypeMap> = Default::default();
}
// pub static DATA: LazyLock<RwLock<TypeMap>>
//     = LazyLock::new(Default::default);



