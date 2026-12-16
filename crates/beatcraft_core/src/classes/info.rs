// TODO: remove when jni updates
#![allow(deprecated)]

use std::collections::HashMap;
use std::ffi::OsStr;
use std::fs;
use std::fs::DirEntry;
use std::ops::Deref;
use std::path::{Path, PathBuf};
use bs_mapping_data::InfoFile;
use java_jni_extras::java_class;
use jni::{jni_str, Env, jni_sig};
use jni::objects::{JObject, JString};
use crate::classes::{BeatcraftNativeError, BeatcraftResult};
use crate::{with_data, DATA, create_string_array};

/// Returns the first path in the folder for which the predicate returns true
pub fn find_in_folder(folder: &Path, predicate: impl Fn(&DirEntry) -> bool) -> Result<Option<PathBuf>, std::io::Error> {
    for file in fs::read_dir(folder)? {
        let file = file?;
        let path = file.path();
        if predicate(&file) {
            return Ok(Some(path));
        }
    }
    Ok(None)
}

pub fn load_info<'l>(env: &mut Env<'l>, path: &Path) -> Result<Result<InfoFile, BeatcraftNativeError<'l>>, jni::errors::Error> {
    match find_in_folder(path, |entry| entry.file_name().to_ascii_lowercase() == OsStr::new("info.dat")) {
        Ok(Some(path)) => {
            match fs::read_to_string(path) {
                Ok(content) => {
                    match serde_json::from_str::<InfoFile>(&content) {
                        Ok(info) => {
                            Ok(Ok(info))
                        }
                        Err(e) => {
                            Ok(Err(BeatcraftNativeError::new(env, "SerdeError", &e.to_string())?))
                        }
                    }
                }
                Err(e) => {
                    Ok(Err(BeatcraftNativeError::new(env, "IoError", &e.to_string())?))
                }
            }
        }
        Ok(None) => {
            Ok(Err(BeatcraftNativeError::new(env, "IoError", "File not found")?))
        }
        Err(e) => {
            Ok(Err(BeatcraftNativeError::new(env, "IoError", &e.to_string())?))
        }
    }
}


pub enum JavaInfo {
    /// Info loaded from a plain folder.
    /// Also holds a reference to the folder
    /// it was opened from.
    Folder {
        info: InfoFile,
        folder: PathBuf,
    },
    /// Info loaded from a zip archive.
    /// Also holds the archive's file contents
    /// keyed by relative directory.
    Zip {
        info: InfoFile,
        archive: HashMap<String, String>,
    }
}

impl Deref for JavaInfo {
    type Target = InfoFile;
    fn deref(&self) -> &Self::Target {
        match self {
            Self::Folder { info, .. } => info,
            Self::Zip { info, .. } => info,
        }
    }
}

java_class! {
    package com.beatcraft.interop.data;

    use crate::classes::java::java.nio.file.Path;
    use self::com.beatcraft.interop.data.BeatmapDifficultyInfo;

    class Info {
        handle: long;

        static native fn loadFromFolder(path: Path) -> Object {
            let path = match path.to_rust(env)?.canonicalize() {
                Ok(p) => p,
                Err(e) => {
                    let err = BeatcraftNativeError::new(env, "IoError", &e.to_string())?;
                    return BeatcraftResult::Err(env, &err)
                }
            };
            let info_file = load_info(env, &path)?;

            match info_file {
                Ok(info) => {

                    let handle = DATA.with_borrow_mut(|data| {
                        data.insert(JavaInfo::Folder { info, folder: path })
                    });

                    let info_inst = #alloc Info();
                    #info_inst.handle = handle;
                    BeatcraftResult::Ok(env, &info_inst)?
                }
                Err(e) => {
                    BeatcraftResult::Err(env, &e)?
                }
            }
        }

        native fn getVersion() -> int {
            with_data(env, &this, |info: &JavaInfo| {
                match &**info {
                    InfoFile::V2(v2) => 2,
                    InfoFile::V4(v3) => 4,
                }
            })?.unwrap_or_default()
        }

        native fn getSongTitle() -> String {
            with_data(env, &this, |env: &mut Env<'c>, info: &JavaInfo| {
                let s = match &**info {
                    InfoFile::V2(v2) => v2.song_name.as_str(),
                    InfoFile::V4(v4) => v4.song.title.as_str(),
                };
                env.new_string(s)
            })?.unwrap_or_else(|| Ok(JString::null()))?
        }

        native fn getSongSubTitle() -> String {
            with_data(env, &this, |env: &mut Env<'c>, info: &JavaInfo| {
                let s = match &**info {
                    InfoFile::V2(v2) => v2.song_sub_name.as_str(),
                    InfoFile::V4(v4) => v4.song.sub_title.as_str(),
                };
                env.new_string(s)
            })?.unwrap_or_else(|| Ok(JString::null()))?
        }

        native fn getSongAuthor() -> String {
            with_data(env, &this, |env: &mut Env<'c>, info: &JavaInfo| {
                let s = match &**info {
                    InfoFile::V2(v2) => v2.song_author_name.as_str(),
                    InfoFile::V4(v4) => v4.song.author.as_str(),
                };
                env.new_string(s)
            })?.unwrap_or_else(|| Ok(JString::null()))?
        }

        native fn getBpm() -> float {
            with_data(env, &this, |info: &JavaInfo| {
                info.bpm()
            })?.unwrap_or(f32::NAN)
        }

        native fn getPreviewFilename() -> String {
            with_data(env, &this, |env: &mut Env<'c>, info: &JavaInfo| {
                let s = match &**info {
                    InfoFile::V2(v2) => v2.song_filename.as_str(),
                    InfoFile::V4(v4) => v4.song_preview_filename.as_str(),
                };
                env.new_string(s)
            })?.unwrap_or_else(|| Ok(JString::null()))?
        }

        native fn getCoverImageFilename() -> String {
            with_data(env, &this, |env: &mut Env<'c>, info: &JavaInfo| {
                let s = match &**info {
                    InfoFile::V2(v2) => v2.cover_image_filename.as_str(),
                    InfoFile::V4(v4) => v4.cover_image_filename.as_str(),
                };
                env.new_string(s)
            })?.unwrap_or_else(|| Ok(JString::null()))?
        }

        native fn getSortedSetNames() -> String[] {
            let strings = with_data(env, &this, |info: &JavaInfo| {
                let mut unsorted = Vec::new();
                match &**info {
                    InfoFile::V2(v2) => {
                        unsorted.reserve_exact(v2.difficulty_beatmap_sets.len());
                        for set in v2.difficulty_beatmap_sets.iter() {
                            unsorted.push(&set.beatmap_characteristic_name);
                        }
                    },
                    InfoFile::V4(v4) => {
                        unsorted.reserve_exact(v4.difficulty_beatmaps.len());
                        for diff in v4.difficulty_beatmaps.iter() {
                            if !unsorted.contains(&&diff.characteristic) {
                                unsorted.push(&diff.characteristic)
                            }
                        }
                    }
                }

                unsorted.sort_by(|a, b| a.sort_order().cmp(&b.sort_order()));
                unsorted.into_iter()
                    .map(|set| set.display_name().to_string())
                    .collect::<Vec<_>>()
            })?.unwrap_or_default();

            create_string_array(env, strings)?
        }

        native fn getSortedDifficultyNames(set: String) -> String[] {
            let target_set = set.to_string();
            let strings = with_data(env, &this, |info: &JavaInfo| {
                let mut unsorted = Vec::new();
                match &**info {
                    InfoFile::V2(v2) => {
                        for set in v2.difficulty_beatmap_sets.iter() {
                            if set.beatmap_characteristic_name == target_set.as_str() {
                                unsorted.reserve_exact(set.difficulty_beatmaps.len());
                                for diff in set.difficulty_beatmaps.iter() {
                                    unsorted.push((diff.difficulty_rank, &diff.difficulty))
                                }
                            }
                        }
                    },
                    InfoFile::V4(v4) => {
                        unsorted.reserve(5);
                        for diff in v4.difficulty_beatmaps.iter() {
                            if diff.characteristic == target_set.as_str() {
                                if !unsorted.iter().any(|(_, d)| d == &&diff.difficulty) {
                                    unsorted.push((diff.difficulty.sort_order(), &diff.difficulty))
                                }
                            }
                        }
                    }
                }

                unsorted.sort_by(|(a, _), (b, _)| a.cmp(&b));
                unsorted.into_iter()
                    .map(|(_, diff)| diff.display_name().to_string())
                    .collect::<Vec<_>>()

            })?.unwrap_or_default();

            create_string_array(env, strings)?
        }

        native fn getDifficultyInfo(set: String, diff: String) -> BeatmapDifficultyInfo {
            let set_name = set.to_string();
            let diff_name = diff.to_string();
            let id = #this.handle;
            with_data(env, &this, |env: &mut Env<'c>, info: &JavaInfo| {
                match &**info {
                    InfoFile::V2(v2) => {
                        for set in v2.difficulty_beatmap_sets.iter() {
                            if set.beatmap_characteristic_name == set_name.as_str() {
                                for diff in set.difficulty_beatmaps.iter() {
                                    if diff.difficulty == diff_name.as_str() {
                                        return BeatmapDifficultyInfo::new(
                                            env,
                                            id,
                                            &diff.beatmap_filename,
                                            &diff.beatmap_filename,
                                            diff.environment_name_index.unwrap_or_default(),
                                            diff.beatmap_color_scheme_index.map(|u| u as i32).unwrap_or(-1),
                                            diff.note_jump_movement_speed,
                                            diff.note_jump_start_beat_offset,
                                        )
                                    }
                                }
                            }
                        }
                        Ok(JObject::null().into())
                    }
                    InfoFile::V4(v4) => {
                        for diff in v4.difficulty_beatmaps.iter() {
                            if diff.characteristic == set_name.as_str() && diff.difficulty == diff_name.as_str() {
                                return BeatmapDifficultyInfo::new(
                                    env,
                                    id,
                                    &diff.beatmap_data_filename,
                                    &diff.lightshow_data_filename,
                                    diff.environment_name_idx,
                                    diff.beatmap_color_scheme_idx,
                                    diff.note_jump_movement_speed,
                                    diff.note_jump_start_beat_offset,
                                )
                            }
                        }
                        Ok(JObject::null().into())
                    }
                }
            })?.unwrap_or_else(|| Ok(JObject::null().into()))?
        }

    }
}

java_class! {
    package com.beatcraft.interop.data;

    class BeatmapDifficultyInfo {

    }
}

impl<'l> BeatmapDifficultyInfo<'l> {
    pub fn new<'c>(
        env: &mut Env<'c>,
        info_handle: i64,
        beatmap_filename: impl AsRef<str>,
        lightshow_filename: impl AsRef<str>,
        environment_name_index: u32,
        color_scheme_index: i32,
        njs: f32,
        njs_offset: f32,
    ) -> jni::errors::Result<BeatmapDifficultyInfo<'c>> {
        let beatmap_filename = env.new_string(beatmap_filename.as_ref())?;
        let lightshow_filename = env.new_string(lightshow_filename.as_ref())?;
        Ok(env.new_object(
            jni_str!("com.beatcraft.interop.data.BeatmapDifficultyInfo"),
            jni_sig!("(JLjava/lang/String;Ljava/lang/String;IIFF)V"),
            &[
                info_handle.into(),
                (&beatmap_filename).into(),
                (&lightshow_filename).into(),
                (environment_name_index as i32).into(),
                color_scheme_index.into(),
                njs.into(),
                njs_offset.into(),
            ],
        )?.into())
    }
}

