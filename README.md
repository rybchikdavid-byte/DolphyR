# Dolphy:R (Dolphy Reborn)

Независимый open-source Android-клиент на **Kotlin + Jetpack Compose (Material 3)** с глубокой
кастомизацией в духе соло-модов: темы, жидкое стекло, свои шрифты, смена иконки и JS-плагины.
Никакой связи с официальным Dolphy — это собственная реализация.

- `applicationId`: `com.dolphy.reborn`
- `minSdk`: 26, `targetSdk`: 35, `compileSdk`: 35
- ABI: `arm64-v8a`
- UI: Jetpack Compose, Material 3, Navigation Compose
- Конфиг: JSON в DataStore + экспорт/импорт одним файлом
- Плагины: Rhino (JavaScript), песочница без Java-доступа

## Возможности

### Dolphy:R Mod Settings

Отдельный экран, из которого открывается всё остальное: стиль, типографика, сеть, иконки,
плагины, экспорт/импорт/сброс конфига. Любое изменение сохраняется сразу и переживает перезапуск.

### Liquid Glass и темы

- **Liquid Glass** — полупрозрачные стеклянные карточки, градиентные блики и реальный блюр через
  `RenderEffect.createBlurEffect` на Android 12+ (на старых версиях — мягкие градиенты).
- **Material You** — динамическая палитра обоев на Android 12+.
- **AMOLED** — чистый чёрный.
- **Retro** — тёплая бумага и винтажные оттенки.
- Ползунки в реальном времени: радиус скругления `0…32 dp`, прозрачность `0…100%`,
  интенсивность блюра `0…48 dp`, акцентный цвет.

### Шрифты

Импорт `.ttf` / `.otf` через системный проводник. Файл копируется в `files/fonts`, проверяется
по сигнатуре, применяется ко всем текстам без перезапуска. Есть масштаб шрифта и отступы по краям.
Кнопка «Системный» возвращает встроенный шрифт.

### Иконка приложения

Четыре вектора: стандартная, **Neon / GTA 6**, Retro, Minimal. В манифесте — четыре
`<activity-alias>`; `PackageManager.setComponentEnabledSetting` включает ровно один, поэтому
второй ярлык на рабочем столе не появляется. Выбор сохраняется в конфиге и применяется при импорте.

### Плагины

Экран с импортом `.js`, тумблерами и журналом. Движок Rhino выполняет плагины в
`initSafeStandardObjects()` — без доступа к Java-классам. Плагин может менять акцент, радиус,
прозрачность и показывать баннер; изменения живут, пока плагин включён.

API:

```js
// Первая строка — имя плагина
dolphy.setAccent("#FF2D95");
dolphy.setCornerRadius(28);      // 0…32
dolphy.setOpacity(0.72);         // 0…1
dolphy.setBanner("Мой плагин активен");
dolphy.log("загружен");
dolphy.toast("Привет из плагина");
```

Файлы плагинов лежат в `files/plugins`. Ошибка в плагине не роняет приложение: она попадает
в журнал, а плагин пропускается до следующей перезагрузки.

### Серверы

API Base URL и WebSocket URL редактируются в настройках и сохраняются в конфиге — пересобирать APK
не нужно. На экране «Серверы» есть проверка HTTP-ответа и WebSocket-рукопожатия.

## Структура проекта

```
DolphyR/
├── .github/workflows/build.yml
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/dolphy/reborn/
│       │   ├── DolphyApp.kt
│       │   ├── MainActivity.kt
│       │   ├── data/
│       │   │   ├── ChatStore.kt
│       │   │   ├── ConfigRepository.kt
│       │   │   └── ModConfig.kt
│       │   ├── net/
│       │   │   └── DolphyApi.kt
│       │   ├── plugins/
│       │   │   ├── PluginApi.kt
│       │   │   └── PluginEngine.kt
│       │   ├── ui/
│       │   │   ├── Navigation.kt
│       │   │   ├── components/
│       │   │   │   ├── Components.kt
│       │   │   │   └── Screen.kt
│       │   │   ├── screens/
│       │   │   │   ├── AppearanceScreen.kt
│       │   │   │   ├── ChatScreen.kt
│       │   │   │   ├── HomeScreen.kt
│       │   │   │   ├── IconsScreen.kt
│       │   │   │   ├── ModSettingsScreen.kt
│       │   │   │   ├── NetworkScreen.kt
│       │   │   │   ├── PluginsScreen.kt
│       │   │   │   └── TypographyScreen.kt
│       │   │   └── theme/
│       │   │       ├── Glass.kt
│       │   │       └── Theme.kt
│       │   └── util/
│       │       ├── FontStore.kt
│       │       └── IconSwitcher.kt
│       └── res/
│           ├── drawable/ic_launcher_{default,gta6,retro,minimal}.xml
│           ├── values/{strings,themes}.xml
│           └── xml/backup_rules.xml
├── gradle/wrapper/
│   ├── gradle-wrapper.jar
│   └── gradle-wrapper.properties
├── build.gradle.kts
├── gradlew
├── gradlew.bat
├── gradle.properties
└── settings.gradle.kts
```

## Сборка

### Android Studio

Открыть папку проекта, дождаться синхронизации Gradle, **Build → Build Bundle(s) / APK(s) →
Build APK(s)**. Готовый файл: `app/build/outputs/apk/debug/app-debug.apk`.

### Командная строка

```bash
./gradlew :app:assembleDebug
```

Нужен JDK 17. Release-сборка:

```bash
./gradlew :app:assembleRelease
```

Подпись release добавьте своим keystore в `app/build.gradle.kts` — в репозитории ключей нет.

### GitHub Actions

Workflow `.github/workflows/build.yml` собирает debug APK на каждый push в `main` и кладёт его
в артефакты сборки.

## Конфиг

Единый JSON хранится в DataStore (`dolphy_config`). Поля:

`theme`, `dynamicColor`, `cornerRadius`, `opacity`, `blur`, `fontScale`, `contentPadding`,
`apiBaseUrl`, `wsUrl`, `activeIcon`, `fontPath`, `accentOverride`, `reduceMotion`, `plugins`.

Экспорт: **Mod Settings → Экспорт конфига**. Импорт заменяет настройки и сразу применяет иконку.
Сброс возвращает значения по умолчанию.

## Приватность и границы

Клиент не отправляет сообщения на сервер по умолчанию: демо-диалоги живут локально. Плагины не
имеют доступа к сети через API движка. В проекте нет и не будет инструментов для подбора паролей
Wi-Fi или доступа к чужим сетям — такое сюда не входит.

## Лицензия

MIT. Делайте форки, меняйте, публикуйте — только не выдавайте за официальный Dolphy.
