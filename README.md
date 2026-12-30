# Barecord Manager

yet another discord mod, but not a plugin one. just no ads/orbs/nitro bullshit.

Barecord is a Discord mod focused on privacy. It deletes ads, orbs, quests,
shop and nitro upsells, decorations and the tracking underneath. No plugins,
no themes, none of that.

This repo is the manager. It downloads the pinned Discord version
(359.24 Stable), patches it on ur phone and installs it as Barecord.
It does not redistribute Discord. That is the whole point of a manager.

## Status

v0.1.0 is manager only. The Barecord payload is phase 2 and does not exist
yet. The payload download URL is a placeholder constant
(`PAYLOAD_URL` in `app/build.gradle.kts`) and the install will fail at
"Downloading Barecord" until the payload ships. It will not silently
download someone else's mod and call it Barecord.

## Version policy

One pinned Discord version, tested. Updates happen when necessary,
not every time Discord ships a new quest.

## Signing

Release builds sign with a local keystore. Put `keystore.properties`
in the repo root (gitignored) or set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`,
`KEYSTORE_ENTRY_ALIAS`, `KEYSTORE_ENTRY_PASSWORD`. Never commit the keystore.

The patched Discord APK gets its own signing key generated on-device by
the manager at patch time. That key lives in the manager's private storage.

## Credits

Forked from Revenge Manager. Lineage: Vendetta, Bunny, Revenge.
Licensed OSL-3.0, same as upstream. Not affiliated with Discord Inc.
