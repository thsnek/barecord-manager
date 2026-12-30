# Barecord Manager

yet another discord mod, but not a plugin one. just no ads/orbs/nitro bullshit.

Barecord is a Discord mod focused on privacy. It deletes ads, orbs, quests,
shop and nitro upsells, decorations and the tracking underneath. No plugins,
no themes, none of that.

This repo is the manager. It downloads the pinned Discord version
(359.24 Stable), patches it on ur phone and installs it as Barecord.
It does not redistribute Discord. That is the whole point of a manager.

## First release

First release of Barecord, based on Discord 359.24. Removed quests, orbs,
shop, profile decorations, badges, activity cards and various promotional
elements. Added local request filtering and cleaned up profiles and
settings. Some things may still be broken.

## Version policy

One pinned Discord version. Updates happen when necessary,
not every time Discord ships a new quest.

## Signing

Release builds sign with a local keystore. Put `keystore.properties`
in the repo root (gitignored) or set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`,
`KEYSTORE_ENTRY_ALIAS`, `KEYSTORE_ENTRY_PASSWORD`. Never commit the keystore.

The patched Discord APK gets its own signing key generated on-device by
the manager at patch time. That key lives in the manager's private storage.

## Credits

Barecord Manager installs and updates Barecord. It's a fork of Revenge
Manager with a bunch of stuff removed.

Developed by thsnek.

Credits to Palm, oSumAtrIX, Nexpid, Pylix, Fiery, Maisy, Wing, Kasi, rushii
and Xinto for their work on Revenge, Bunny and Vendetta.

Licensed under OSL-3.0.

Not affiliated with Discord in any way, thank goodness.
