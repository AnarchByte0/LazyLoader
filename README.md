<div align="center">

<img src="common/src/main/resources/assets/lazyloader/icon.png" alt="Lazy Loader logo" width="96" height="96" />

# Lazy Loader

### Instant Language Switching & Fast Resource Pack Management for Minecraft

**Switch languages in milliseconds, pin favorites, drag-and-drop packs & servers, skip pointless reloads, and swap presets in one click.**

[![Latest Release](https://img.shields.io/github/v/release/AnarchByte0/LazyLoader?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/LazyLoader/releases/latest)
[![Loaders](https://img.shields.io/badge/Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#quick-install)
[![Minecraft](https://img.shields.io/badge/MC%2026.1.2--26.4.1-lightgrey?style=for-the-badge)](#supported-versions)
[![License: MIT](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](#license)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[What You Get](#what-you-get) • [Quick Install](#quick-install) • [Controls](#controls) • [Performance](#performance) • [FAQ](#faq) • [For Developers](#for-developers)

**English** • [Українська](README.uk.md) • [Deutsch](README.de.md) • [Español](README.es.md) • [Français](README.fr.md) • [Polski](README.pl.md) • [中文](README.zh.md)

</div>

---

## What You Get

* **Instant Language Switching** — reloads only the `LanguageManager` instead of triggering a full resource pack reload (~15–50 ms instead of 5–15 seconds).
* **Pinned Languages** — pin your favorite languages to the top of the Language screen (click the star icon on the right or right-click any row) while keeping your active search filter intact.
* **Quick Language Toggle Hotkey** — flip instantly between two configured languages (default `uk_ua` ↔ `en_us`, key `F8`) with an optional actionbar timer readout.
* **Drag & Drop Packs & Servers** — reorder resource packs, drag packs between Available and Selected, and reorder multiplayer servers with edge auto-scroll and drop indicators.
* **Smart Pack Reload** — clicking **Done** in the Resource Pack screen without changing your active packs skips the redundant reload completely.
* **Skip Incompatible Pack Warnings** — optionally bypass the *"Made for an older/newer version — Are you sure?"* confirmation dialog.
* **1-Click Resource Pack Presets** — save named loadouts (e.g. `PvP`, `Default+`, `Building`) and switch between them in one click.
* **Zero Required Dependencies & 16 Languages** — built-in vanilla config screen (Mod Menu / NeoForge config button supported) and JSON config at `config/lazyloader.json`.

---

## Quick Install

Download the latest release from **[Modrinth](https://modrinth.com/project/lazyloader)** or **[GitHub Releases](https://github.com/AnarchByte0/LazyLoader/releases/latest)**.

### Fabric
1. Install **Fabric Loader** and **Fabric API** for your Minecraft version.
2. Put `lazyloader-<version>+mc<mc>-fabric.jar` into your `mods/` folder.
3. *(Optional)* Install **Mod Menu** to open Lazy Loader settings from the Mods screen.

### NeoForge
1. Install **NeoForge** for your Minecraft version.
2. Put `lazyloader-<version>+mc<mc>-neoforge.jar` into your `mods/` folder.
3. Open **Mods → Lazy Loader → Config** to customize every toggle.

---

## Controls

All keys can be rebound in **Options → Controls → Key Binds → Lazy Loader**.

| Action | Default Key |
| :--- | :--- |
| **Quick Toggle Language** | `F8` |
| **Open Lazy Loader Config** | *Unbound* |
| **Pin / Unpin Language** | Right-click row or click `★` |

---

## Performance

| Action | Vanilla | Lazy Loader |
| :--- | :--- | :--- |
| **Switch Language** | `5–15 s` *(full reload)* | **`~15–50 ms`** *(language only)* |
| **Close Packs Screen (no changes)** | Full resource reload | **`0 ms`** *(skipped)* |
| **External Runtime Dependencies** | — | **`0`** *(pure vanilla GUI + Gson)* |
| **Built-in Localizations** | — | **`16`** *(en, uk, pl, de, fr, es, pt, it, cs, tr, ja, ko, zh)* |

---

## Supported Versions

**Minecraft `26.1.2`, `26.2`, `26.3`, `26.4.1`** on both **Fabric** and **NeoForge** (8 targets). See [versions/README.md](versions/README.md) for the full matrix.

---

## FAQ

**Can I turn individual features on or off?**
Yes — every single feature has its own toggle in the in-game settings screen and in `config/lazyloader.json`.

**Does it work on multiplayer servers?**
Yes — Lazy Loader is 100% client-side and works on any server.

**Is Lazy Loader free and open-source?**
Yes — licensed under **MIT**.

**Where do I report a bug?**
Check `logs/latest.log` for `[LazyLoader]` lines and [open an issue on GitHub](https://github.com/AnarchByte0/LazyLoader/issues/new/choose).

---

## For Developers

<details>
<summary><b>Build from Source & Versioning</b></summary>

* **Architecture:** shared `common/` + minimal `compat/` overlays (`screen-gui`/`screen-mc`, `gui-26_4`/`gui-26_1`) + standalone targets under `versions/<loader>/<mc>/`.
* **Docs:** [Version Matrix](versions/README.md)

```powershell
# Build root 26.4.1 workspace (Fabric + NeoForge)
.\gradlew.bat :fabric:build :neoforge:build

# Build a specific target
.\gradlew.bat -p versions\fabric\26.3 build
.\gradlew.bat -p versions\neoforge\26.2 build

# Check or bump base version across all targets
python3 scripts/bump_version.py --check
python3 scripts/bump_version.py 1.0.1
```

</details>

---

## License

MIT License — see [LICENSE](LICENSE).
