# getrandom-kotlin

[![GitHub link](https://img.shields.io/badge/GitHub-KotlinMania%2Fgetrandom--kotlin-blue.svg)](https://github.com/KotlinMania/getrandom-kotlin)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.kotlinmania/getrandom-kotlin)](https://central.sonatype.com/artifact/io.github.kotlinmania/getrandom-kotlin)

Kotlin Multiplatform port of the
[`getrandom`](https://crates.io/crates/getrandom) Rust crate (version
`0.2.15`) — a small cross-platform library for retrieving
cryptographically-secure random bytes from the OS-provided RNG.

## Scope

`getrandom` mirrors the upstream Rust crate's single public function:

```rust
pub fn getrandom(dest: &mut [u8]) -> Result<(), Error>
```

becomes Kotlin:

```kotlin
public fun getrandom(dest: ByteArray): GetrandomResult
```

Each platform bridges directly to the operating system's native entropy source via `rust-lang-kotlin` FFI (`cinterop`, JNI, Node.js N-API, Web Crypto, and WASI):

| Target / Source set | Backend                                                       |
|---------------------|---------------------------------------------------------------|
| `macosArm64`        | `getentropy(2)` in `libSystem`                                |
| `ios*` / `tvos*` / `watchos*` | `CCRandomGenerateBytes` from CommonCrypto           |
| `linuxX64` / `linuxArm64` | `getrandom(2)` syscall with `/dev/urandom` fallback     |
| `androidNativeArm64` / `androidNativeX64` | Bionic `getrandom(2)` syscall with `/dev/urandom` fallback |
| `mingwX64`          | `ProcessPrng` / `BCryptGenRandom` via Windows CNG             |
| `jvmMain` / `androidMain` | Native JNI bridge (`getentropy`, `getrandom(2)`, `BCryptGenRandom`) |
| `jsMain`            | Node.js N-API native addon / `crypto.randomFillSync` / Web `crypto.getRandomValues` |
| `wasmJsMain`        | Web / runtime `crypto.getRandomValues`                        |
| `wasmWasiMain`      | `random_get` from `wasi_snapshot_preview1`                    |

## Install

```kotlin
commonMain.dependencies {
    implementation("io.github.kotlinmania:getrandom-kotlin:0.2.0")
}
```

## Upstream

- Crate: [`getrandom 0.2.15`](https://crates.io/crates/getrandom/0.2.15)
- Source: [`rust-random/getrandom`](https://github.com/rust-random/getrandom)
- License: MIT OR Apache-2.0

## License

Dual-licensed under the MIT license and the Apache License, Version 2.0,
matching the upstream crate.
