#![allow(non_snake_case, static_mut_refs)]

use std::cell::RefCell;
use java_jni_extras::java_expr;
use jni::Env;
use jni::objects::{JObject, JObjectArray, JPrimitiveArray, JString, TypeArray};
use crate::audio_system::JavaAlLink;
use crate::type_map::{DataKey, TypeMap};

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

pub struct NoEnv;
pub struct WithEnv;
pub struct WithEnvFirst;

pub trait DataVisitor<'l, T, R, Marker>: Sized {
    fn visit(self, t: &T, env: &mut Env<'l>) -> R;
}

impl<'l, T, R, F> DataVisitor<'l, T, R, NoEnv> for F
where
    F: FnOnce(&T) -> R
{
    #[inline]
    fn visit(self, t: &T, _env: &mut Env<'l>) -> R { self(t) }
}

impl<'l, T, R, F> DataVisitor<'l, T, R, WithEnv> for F
where
    F: FnOnce(&T, &mut Env<'l>) -> R
{
    #[inline]
    fn visit(self, t: &T, env: &mut Env<'l>) -> R { self(t, env) }
}

impl<'l, T, R, F> DataVisitor<'l, T, R, WithEnvFirst> for F
where
    F: FnOnce(&mut Env<'l>, &T) -> R
{
    #[inline]
    fn visit(self, t: &T, env: &mut Env<'l>) -> R { self(env, t) }
}

/// Fetches an object from the DATA map, and passes it to `visitor`
/// if the value is not present, this returns Ok(None)
/// Assumes the DataKey is in `this.handle`
#[inline]
pub fn with_data<'l, T: 'static, R, M>(
    env: &mut Env<'l>,
    this: &JObject<'l>,
    visitor: impl DataVisitor<'l, T, R, M>
) -> jni::errors::Result<Option<R>> {
    let id: DataKey = java_expr!(#this.handle #["J"]).into();
    DATA.with_borrow(|data| {
        Ok(data.get::<T>(id).map(|t| visitor.visit(t, env)))
    })
}

/// Same as `with_data` but requires key lookup to be done by the user
/// if the key is under `<obj>.handle`, then `with_data` can be used instead.
#[inline]
pub fn with_data_from<'l, T: 'static, R, M>(
    env: &mut Env<'l>,
    key: DataKey,
    visitor: impl DataVisitor<'l, T, R, M>
) -> jni::errors::Result<Option<R>> {
    DATA.with_borrow(|data| {
        Ok(data.get::<T>(key).map(|t| visitor.visit(t, env)))
    })
}

pub trait DataVisitorMut<'l, T, R, Marker>: Sized {
    fn visit(self, t: &mut T, env: &mut Env<'l>) -> R;
}

impl<'l, T, R, F> DataVisitorMut<'l, T, R, NoEnv> for F
where
    F: FnOnce(&mut T) -> R,
{
    #[inline]
    fn visit(self, t: &mut T, _env: &mut Env<'l>) -> R {
        self(t)
    }
}

impl<'l, T, R, F> DataVisitorMut<'l, T, R, WithEnv> for F
where
    F: FnOnce(&mut T, &mut Env<'l>) -> R,
{
    #[inline]
    fn visit(self, t: &mut T, env: &mut Env<'l>) -> R {
        self(t, env)
    }
}

impl<'l, T, R, F> DataVisitorMut<'l, T, R, WithEnvFirst> for F
where
    F: FnOnce(&mut Env<'l>, &mut T) -> R,
{
    #[inline]
    fn visit(self, t: &mut T, env: &mut Env<'l>) -> R {
        self(env, t)
    }
}

/// Fetches an object from the DATA map, and passes it to `visitor`
/// if the value is not present, this returns Ok(None)
/// Assumes the DataKey is in `this.handle`
#[inline]
pub fn with_data_mut<'l, T: 'static, R, M>(
    env: &mut Env<'l>,
    this: &JObject<'l>,
    visitor: impl DataVisitorMut<'l, T, R, M>,
) -> jni::errors::Result<Option<R>> {
    let id: DataKey = java_expr!(#this.handle #["J"]).into();
    DATA.with_borrow_mut(|data| {
        Ok(data.get_mut::<T>(id).map(|t| visitor.visit(t, env)))
    })
}

/// Same as `with_data_mut` but requires key lookup to be done by the user
/// if the key is under `<obj>.handle`, then `with_data` can be used instead.
#[inline]
pub fn with_data_mut_from<'l, T: 'static, R, M>(
    env: &mut Env<'l>,
    key: DataKey,
    visitor: impl DataVisitorMut<'l, T, R, M>
) -> jni::errors::Result<Option<R>> {
    DATA.with_borrow_mut(|data| {
        Ok(data.get_mut::<T>(key).map(|t| visitor.visit(t, env)))
    })
}

pub fn create_string_array<'l, S, A>(
    env: &mut Env<'l>,
    strings: A,
) -> jni::errors::Result<JObjectArray<'l, JString<'l>>>
where
    A: AsRef<[S]>,
    S: AsRef<str>,
{
    let strings = strings.as_ref();
    let arr = JObjectArray::<JString>::new(
        env,
        strings.len(),
        JString::null(),
    )?;
    for (i, s) in strings.iter().enumerate() {
        let s = s.as_ref();
        let s = env.new_string(s)?;
        arr.set_element(env, i, s)?;
    }
    Ok(arr)
}

pub fn create_primitive_array<'l, A, P>(
    env: &mut Env<'l>,
    primitives: A,
) -> jni::errors::Result<JPrimitiveArray<'l, P>>
where
    A: AsRef<[P]>,
    P: TypeArray,
{
    let primitives = primitives.as_ref();
    let arr = JPrimitiveArray::<P>::new(env, primitives.len())?;
    arr.set_region(env, 0, primitives)?;
    Ok(arr)
}

pub fn create_object_array<'l>(
    env: &mut Env<'l>,
    objects: Vec<JObject<'l>>,
) -> jni::errors::Result<JObjectArray<'l>> {
    let arr = JObjectArray::<JObject>::new(
        env,
        objects.len(),
        JObject::null(),
    )?;
    for (i, obj) in objects.into_iter().enumerate() {
        arr.set_element(env, i, obj)?;
    }
    Ok(arr)
}

