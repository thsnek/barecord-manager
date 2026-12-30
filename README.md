<div align="center">

<img src="assets/logo/barecord-logo.png" width="112" height="112" alt="Barecord logo" />

# Barecord Manager

**A discord mod focused on removing features rather than adding them.**

<p>
  <a href="https://github.com/thsnek/barecord/releases/latest">
    <img src="https://img.shields.io/github/v/release/thsnek/barecord?style=flat-square&label=Release&labelColor=3E2723&color=795548" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Discord-359.24%20Stable-795548?style=flat-square&labelColor=3E2723" alt="Discord 359.24 Stable" />
  <img src="https://img.shields.io/badge/Platform-Android%209%2B-795548?style=flat-square&labelColor=3E2723" alt="Platform Android 9+" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-OSL--3.0-795548?style=flat-square&labelColor=3E2723" alt="License OSL-3.0" />
  </a>
</p>

<p>
  <a href="#overview">Overview</a> &nbsp;·&nbsp;
  <a href="#first-release">First release</a> &nbsp;·&nbsp;
  <a href="#version-policy">Version policy</a> &nbsp;·&nbsp;
  <a href="#signing">Signing</a> &nbsp;·&nbsp;
  <a href="#credits">Credits</a>
</p>

</div>

---

## Overview

Barecord is a Discord mod focused on privacy. It deletes ads, orbs, quests, shop and nitro upsells, decorations and the tracking underneath. No plugins, no themes, none of that.

This repo is the manager. It downloads the pinned Discord version (359.24 Stable), patches it on ur phone and installs it as Barecord. It does not redistribute Discord. That is the whole point of a manager.

| Component | Value |
| :--- | :--- |
| **Manager package** | `app.barecord.manager` |
| **Client package** | `app.barecord` |
| **Target Discord** | `359.24 Stable` |
| **Minimum Android** | Android 9 (API 28) |
| **Payload repository** | [thsnek/barecord](https://github.com/thsnek/barecord) |
| **License** | [OSL-3.0](LICENSE) |

## First release

> [!NOTE]
> First release of Barecord, based on Discord 359.24. Removed quests, orbs, shop, profile decorations, badges, activity cards and various promotional elements. Added local request filtering and cleaned up profiles and settings. Some things may still be broken.

## Version policy

One pinned Discord version. Updates happen when necessary, not every time Discord ships a new quest.

## Signing

Release builds sign with a local keystore. Put `keystore.properties` in the repo root (gitignored) or set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEYSTORE_ENTRY_ALIAS`, `KEYSTORE_ENTRY_PASSWORD`. Never commit the keystore.

The patched Discord APK gets its own signing key generated on-device by the manager at patch time. That key lives in the manager's private storage.

<details>
<summary>Release signing configuration reference</summary>

<br />

| Environment Variable | `keystore.properties` Key | Default |
| :--- | :--- | :--- |
| `KEYSTORE_PATH` | `storeFile` | — |
| `KEYSTORE_PASSWORD` | `storePassword` | — |
| `KEYSTORE_ENTRY_ALIAS` | `keyAlias` | `barecord` |
| `KEYSTORE_ENTRY_PASSWORD` | `keyPassword` | — |

```properties
# keystore.properties (repo root, gitignored)
storeFile=/path/to/release.jks
storePassword=your-store-password
keyAlias=barecord
keyPassword=your-key-password
```

</details>

## Credits

Barecord Manager installs and updates Barecord. It's a fork of Revenge Manager with a bunch of stuff removed.

Developed by **thsnek**.

Credits to Palm, oSumAtrIX, Nexpid, Pylix, Fiery, Maisy, Wing, Kasi, rushii and Xinto for their work on Revenge, Bunny and Vendetta.

---

<div align="center">

Licensed under [OSL-3.0](LICENSE).

<sub>Not affiliated with Discord in any way, thank goodness.</sub>

</div>
