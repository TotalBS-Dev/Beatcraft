use std::path::PathBuf;
use java_jni_extras::{java_class, java_expr};
use jni::Env;
use jni::objects::JString;

java_class! {
    package java.nio.file;

    // Actually an interface
    class Path {

    }
}

impl<'l> Path<'l> {
    pub fn to_rust(&self, env: &mut Env<'l>) -> Result<PathBuf, jni::errors::Error> {
        let this = self;
        let absolute = java_expr!(#this.toAbsolutePath() #["()Ljava/nio/file/Path;"]).l()?;
        let string = java_expr!(#absolute.toString() #["()Ljava/lang/String;"]).l()?;
        let string = env.cast_local::<JString>(string)?;
        Ok(PathBuf::from(string.to_string()))
    }
}


