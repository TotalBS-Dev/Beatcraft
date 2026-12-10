use anyhow::{Context, Result, bail, ensure};
use clap::Parser;
use std::{env, fs, path::Path, process::Command};

const LIB: &str = "beatcraft_core";

#[derive(Clone, Copy, PartialEq)]
struct Target {
    triple: &'static str,
    os: &'static str,
    arch: &'static str,
}

const fn target(triple: &'static str, os: &'static str, arch: &'static str) -> Target {
    Target { triple, os, arch }
}

// `os` and `arch` match std::env::consts and the Java resource folders.
const TARGETS: [Target; 5] = [
    target("x86_64-pc-windows-msvc", "windows", "x86_64"),
    target("x86_64-unknown-linux-gnu", "linux", "x86_64"),
    target("aarch64-unknown-linux-gnu", "linux", "aarch64"),
    target("x86_64-apple-darwin", "macos", "x86_64"),
    target("aarch64-apple-darwin", "macos", "aarch64"),
];

/// Build beatcraft_core and copy it into the mod's resources.
#[derive(Parser)]
struct Args {
    /// Current platform only (the default)
    #[arg(short, long)]
    native: bool,
    /// All five targets
    #[arg(short, long)]
    all: bool,
    /// Linux
    #[arg(short, long)]
    linux: bool,
    /// Windows
    #[arg(short, long, visible_alias = "win")]
    windows: bool,
    /// macOS
    #[arg(short, long, visible_alias = "mac")]
    macos: bool,
    /// Limit Linux/macOS to x86_64
    #[arg(long, visible_aliases = ["x64", "x86"])]
    x86_64: bool,
    /// Limit Linux/macOS to ARM64
    #[arg(long, visible_aliases = ["aarch", "arm"])]
    arm64: bool,
}

impl Args {
    fn selected(&self) -> Vec<Target> {
        let arch_given = self.x86_64 || self.arm64;
        let os_given = self.linux || self.windows || self.macos;
        // An arch flag on its own means "that arch, on Linux and macOS".
        let arch_only = arch_given && !os_given && !self.all && !self.native;
        let default_native = !arch_given && !os_given && !self.all;

        TARGETS
            .into_iter()
            .filter(|t| {
                let is_host = t.os == env::consts::OS && t.arch == env::consts::ARCH;
                if is_host && (self.native || default_native) {
                    return true;
                }
                let os_wanted = self.all
                    || match t.os {
                        "linux" => self.linux || arch_only,
                        "macos" => self.macos || arch_only,
                        _ => self.windows,
                    };
                let arch_wanted = t.os == "windows"
                    || !arch_given
                    || (t.arch == "x86_64" && self.x86_64)
                    || (t.arch == "aarch64" && self.arm64);
                os_wanted && arch_wanted
            })
            .collect()
    }
}

fn run(cmd: &mut Command) -> Result<()> {
    let status = cmd.status().with_context(|| format!("could not start {cmd:?}"))?;
    ensure!(status.success(), "{cmd:?} failed with {status}");
    Ok(())
}

/// Installs a cargo subcommand if it isn't there yet.
fn ensure_tool(subcommand: &str) -> Result<()> {
    let name = format!("cargo-{subcommand}");
    let list = Command::new("cargo").args(["install", "--list"]).output()?;
    let installed = String::from_utf8_lossy(&list.stdout)
        .lines()
        .any(|line| line.starts_with(&format!("{name} ")));
    if !installed {
        run(Command::new("cargo").args(["install", "--locked", &name]))?;
    }
    Ok(())
}

fn build(root: &Path, t: Target) -> Result<()> {
    println!("==> {}", t.triple);
    run(Command::new("rustup").current_dir(root).args(["target", "add", t.triple]))?;

    let host = env::consts::OS;
    let native = t.os == host && t.arch == env::consts::ARCH;
    let subcommand: &[&str] = if native || (t.os == host && host != "linux") {
        &["build"]
    } else if t.os == "windows" {
        ensure_tool("xwin")?;
        &["xwin", "build"]
    } else {
        ensure_tool("zigbuild")?; // also needs Zig itself installed
        &["zigbuild"]
    };

    run(Command::new("cargo")
        .current_dir(root)
        .args(subcommand)
        .args(["--release", "--package", LIB, "--target", t.triple]))?;

    let file = match t.os {
        "windows" => format!("{LIB}.dll"),
        "macos" => format!("lib{LIB}.dylib"),
        _ => format!("lib{LIB}.so"),
    };
    let built = env::var_os("CARGO_TARGET_DIR")
        .map(Into::into)
        .unwrap_or_else(|| root.join("target"))
        .join(t.triple)
        .join("release")
        .join(&file);

    let dest = root
        .join("../mod-core/src/main/resources/natives")
        .join(format!("{}-{}", t.os, t.arch));
    fs::create_dir_all(&dest)?;
    fs::copy(&built, dest.join(&file))
        .with_context(|| format!("could not copy {}", built.display()))?;
    Ok(())
}

fn main() -> Result<()> {
    let targets = Args::parse().selected();
    if targets.is_empty() {
        bail!("no supported target matches those options on this machine");
    }
    let root = Path::new(env!("CARGO_MANIFEST_DIR")).parent().context("no workspace root")?;

    let mut failed = Vec::new();
    for t in targets {
        if let Err(e) = build(root, t) {
            eprintln!("{}: {e:#}", t.triple);
            failed.push(t.triple);
        }
    }
    ensure!(failed.is_empty(), "failed targets: {}", failed.join(", "));
    Ok(())
}