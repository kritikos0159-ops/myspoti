# Hardened WebView branch

Private working branch. Main stays clean.

## What is hardened here

- Per-install fingerprint (Fingerprint.kt) – already strong
- No X-Requested-With header
- Desktop Client Hints + Linux platform
- mediaPlaybackRequiresUserGesture = false
- Extra WebView flags to reduce obvious signals (zoom controls off, no multiple windows)
- databaseEnabled = true for better storage persistence
- Focus on login surviving app restarts via WebView profiles + CookieManager

## How to use

Build from this branch only when you want the hardened version.

## Playback stall recovery (2026-12-03)

- While the page is marked useful (playing), a watchdog checks every 8s that a media element is actually playing.
- After 2 consecutive silent checks it forces a wake and soft-resumes stalled media elements.
- Addresses: progress continues but no sound, or playback dies after some time.

## After-ad resume (2026-12-05)
- When an ad is skipped and unmuted, if the page is still paused/silent, force playOn/resume so the song continues.
