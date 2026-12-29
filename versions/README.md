# versions

Lazy Loader uses **shared `common/` + minimal `compat/` overlays** with Atom-style `+mc<ver>-<loader>` JAR naming (`lazyloader-<version>+mc<mc>-fabric.jar` / `lazyloader-<version>+mc<mc>-neoforge.jar`).

## Fabric targets (4)

| Minecraft | Java | Loader | Fabric API | Compat | Output JAR |
| --- | --- | --- | --- | --- | --- |
| `26.4.1` | 25 | `>=0.20.1` | `0.170.1+26.4.1` | `screen-gui` + `gui-26_4` | `lazyloader-1.0.2+mc26.4.1-fabric.jar` |
| `26.3` | 25 | `>=0.20.1` | `0.170.0+26.3` | `screen-gui` + `gui-26_1` | `lazyloader-1.0.2+mc26.3-fabric.jar` |
| `26.2` | 25 | `>=0.20.1` | `0.161.2+26.2` | `screen-gui` + `gui-26_1` | `lazyloader-1.0.2+mc26.2-fabric.jar` |
| `26.1.2` | 25 | `>=0.19.2` | `0.146.1+26.1.2` | `screen-mc` + `gui-26_1` | `lazyloader-1.0.2+mc26.1.2-fabric.jar` |

## NeoForge targets (4)

| Minecraft | Java | NeoForge | Compat | Output JAR |
| --- | --- | --- | --- | --- |
| `26.4.1` | 25 | `26.4.1.5-beta` | `screen-gui` + `gui-26_4` | `lazyloader-1.0.2+mc26.4.1-neoforge.jar` |
| `26.3` | 25 | `26.3.0.119` | `screen-gui` + `gui-26_1` | `lazyloader-1.0.2+mc26.3-neoforge.jar` |
| `26.2` | 25 | `26.2.0.95` | `screen-gui` + `gui-26_1` | `lazyloader-1.0.2+mc26.2-neoforge.jar` |
| `26.1.2` | 25 | `26.1.2.130` | `screen-mc` + `gui-26_1` | `lazyloader-1.0.2+mc26.1.2-neoforge.jar` |

## Notes

- Includes **16 translations**: `en_us`, `en_gb`, `uk_ua`, `pl_pl`, `es_es`, `es_mx`, `pt_br`, `fr_fr`, `de_de`, `it_it`, `cs_cz`, `tr_tr`, `ja_jp`, `ko_kr`, `zh_cn`, `zh_tw`.
- Bump version across all targets in one command:
  ```powershell
  .\scripts\bump_version.ps1 -Check
  .\scripts\bump_version.ps1 1.0.2
  ```
  or with Python:
  ```bash
  python3 scripts/bump_version.py --check
  python3 scripts/bump_version.py 1.0.2
  ```

## Building locally

Build a single target:

```powershell
.\gradlew.bat -p versions\fabric\26.3 build
.\gradlew.bat -p versions\neoforge\26.2 build
```

Build the root `26.4.1` multi-loader workspace:

```powershell
.\gradlew.bat :fabric:build :neoforge:build
```
