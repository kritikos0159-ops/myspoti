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
