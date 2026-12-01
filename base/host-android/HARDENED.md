# Hardened WebView branch

Private working branch for a more resilient Spotify WebView host.

- Stronger per-install fingerprint
- No X-Requested-With header
- Desktop Client Hints
- mediaPlaybackRequiresUserGesture = false
- Focus on login surviving restarts
- Main branch stays untouched for public builds
