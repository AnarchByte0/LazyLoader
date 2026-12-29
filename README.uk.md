<div align="center">

<img src="common/src/main/resources/assets/lazyloader/icon.png" alt="Логотип Lazy Loader" width="96" height="96" />

# Lazy Loader

### Миттєве перемикання мов і зручне керування ресурспаками для Minecraft

**Перемикай мови за мілісекунди, закріплюй улюблені, перетягуй паки й сервери мишкою, пропускай зайві релоади та міняй пресети в 1 клік.**

[![Останній реліз](https://img.shields.io/github/v/release/AnarchByte0/LazyLoader?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/LazyLoader/releases/latest)
[![Loaders](https://img.shields.io/badge/Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#швидке-встановлення)
[![Minecraft](https://img.shields.io/badge/MC%2026.1.2--26.4.1-lightgrey?style=for-the-badge)](#підтримувані-версії)
[![Ліцензія](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](#ліцензія)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[Що всередині](#що-всередині) • [Швидке встановлення](#швидке-встановлення) • [Керування](#керування) • [Продуктивність](#продуктивність) • [FAQ](#faq)

[English](README.md) • **Українська** • [Deutsch](README.de.md) • [Español](README.es.md) • [Français](README.fr.md) • [Polski](README.pl.md) • [中文](README.zh.md)

</div>

---

## Що всередині

* **Миттєве перемикання мов** — перезавантажується лише `LanguageManager` замість повного релоаду ресурспаків (~15–50 мс замість 5–15 секунд).
* **Закріплені мови** — закріплюй улюблені мови зверху списку (клік по зірочці `★` праворуч або правий клік по рядку) зі збереженням пошукового запиту.
* **Хоткей 2 мов** — перемикання між двома обраними мовами прямо в грі (за замовчуванням `uk_ua` ↔ `en_us`, клавіша `F8`) з показом часу в actionbar.
* **Drag & Drop паків і серверів** — перетягування ресурспаків усередині списку й між Available/Selected, а також перетягування серверів із авто-скролом.
* **Розумний релоад** — якщо відкрив меню ресурспаків і натиснув **Done** без змін, гра не робить зайвий релоад.
* **Без зайвих попереджень** — опція прибрати вікно *"Made for an older/newer version — Are you sure?"*.
* **Пресети ресурспаків (1 клік)** — зберігай набори (`PvP`, `Default+`, `Building`) і перемикайся між ними в 1 клік.
* **0 обов'язкових залежностей і 16 мов** — вбудований ванільний екран налаштувань (Mod Menu / кнопка Config у NeoForge) і конфіг `config/lazyloader.json`.

---

## Швидке встановлення

Завантажуй актуальний реліз на **[Modrinth](https://modrinth.com/project/lazyloader)** або **[GitHub Releases](https://github.com/AnarchByte0/LazyLoader/releases/latest)**.

### Fabric
1. Встанови **Fabric Loader** і **Fabric API** під свою версію Minecraft.
2. Поклади `lazyloader-<version>+mc<mc>-fabric.jar` у папку `mods/`.
3. *(Опційно)* Встанови **Mod Menu**, щоб відкривати налаштування прямо зі списку модів.

### NeoForge
1. Встанови **NeoForge** під свою версію Minecraft.
2. Поклади `lazyloader-<version>+mc<mc>-neoforge.jar` у папку `mods/`.
3. Відкривай налаштування через **Mods → Lazy Loader → Config**.

---

## Керування

| Дія | Клавіша за замовчуванням |
| :--- | :--- |
| **Швидке перемикання мови** | `F8` |
| **Відкрити налаштування** | *Не призначено* |
| **Закріпити / відкріпити мову** | Правий клік або `★` |

---

## Продуктивність

| Дія | Ванілла | Lazy Loader |
| :--- | :--- | :--- |
| **Зміна мови** | `5–15 с` *(повний релоад)* | **`~15–50 мс`** *(тільки мова)* |
| **Закрити меню паків без змін** | Повний релоад ресурсів | **`0 мс`** *(пропускається)* |
| **Зовнішні залежності** | — | **`0`** |
| **Вбудовані переклади** | — | **`16 мов`** |

---

## Підтримувані версії

**Minecraft `26.1.2`, `26.2`, `26.3`, `26.4.1`** для **Fabric** і **NeoForge** (8 таргетів). Повна матриця — [versions/README.md](versions/README.md).

---

## FAQ

**Чи можна вимикати окремі функції?**
Так — кожна функція вмикається/вимикається окремо в меню налаштувань і в `config/lazyloader.json`.

**Чи працює на мультиплеєрних серверах?**
Так — це 100% клієнтський мод.

**Де повідомити про баг?**
Відкрий [issue на GitHub](https://github.com/AnarchByte0/LazyLoader/issues/new/choose).

---

## Ліцензія

Ліцензія MIT — див. [LICENSE](LICENSE).
