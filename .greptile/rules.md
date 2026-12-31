# VYRA Music — Code Review Rules

## Project context
VYRA Music is a Kotlin/Android music client (GPL-3.0), Jetpack Compose + Media3/ExoPlayer, maintained by `jayanth36951` (`nikk21`) at `https://github.com/jayanth36951/VYRA-MUSIC`. Playback reliability is the #1 priority — watch closely for songs stuck at 0:00, skip bugs, infinite loading, and JNI mismatches (`com.music.echo.metadata.*` must stay aligned with `libecho_metadata.so` until native Rust `.so` binaries are rebuilt).

## Hard rules — flag as high severity
1. **No secrets**: flag committed API keys, tokens, cookies, credentials, or signing keystores.
2. **Licence**: GPL-3.0. Flag incompatible code copying; preserve required third-party copyright and license notices.
3. **Update safety**: Do not change `applicationId` (`echo.music.iad1tya`) or signing identity without explicit approval, and never publish unsigned APKs as production releases.
4. **JNI safety**: Do not rename `com.music.echo.metadata.*`, `echo.music.dsp.core.*`, or `echo.music.usbaudio.*` without rebuilding their native `.so` libraries.

## Review standards
- Prefer small, scoped diffs with unit tests where the repo has coverage.
- Kotlin/Compose: flag main-thread IO/network, leaked coroutines, swallowed `CancellationException`, missing `try/finally` around loading/refresh states, and hardcoded secrets.
- Playback: flag missing error handling, unbounded retries, and anything that can stall playback or leave volume muted after skips.
- Security: HTTPS allowlist for GitHub Releases updater, SHA-256 + signing certificate verification before install handoff.
