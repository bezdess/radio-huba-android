<div align="center">

<img src="docs/images/icon-512.png" width="128" alt="Значок Radio Huba" />

# Radio Huba

**Интернет-радио для Android: десятки тысяч станций и одна ручка настройки.**
Бесплатно, с открытым кодом, без рекламы, без аккаунтов и без слежки.

[![CI](https://github.com/bezdess/radio-huba-android/actions/workflows/ci.yml/badge.svg)](https://github.com/bezdess/radio-huba-android/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/bezdess/radio-huba-android?color=ff4eb8&label=release)](https://github.com/bezdess/radio-huba-android/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)

[**⬇ Скачать APK**](https://github.com/bezdess/radio-huba-android/releases/latest) ·
[Веб-версия](https://radio.musicinfratechlive.life) ·
[🇬🇧 English](README.md)

<img src="docs/images/screenshots-overview.png" alt="Radio Huba: плеер (тёмная и светлая тема), список станций, карта стран" width="900" />

</div>

---

## О приложении

Radio Huba работает напрямую с открытой базой [Radio Browser](https://www.radio-browser.info), поэтому
в нём можно включить практически любую радиостанцию мира. Внешне это аккуратный «прибор»:
стрелка VU, которая действительно следует за звуком, две живые волны и ручка громкости в децибелах.

## Возможности

- **Станции со всего мира.** Данные приходят из Radio Browser в реальном времени (автоматический поиск
  серверов и запасные зеркала). Поиск по названию, сортировка по голосам, названию, битрейту и тренду.
- **Жанры, которые находят музыку.** 19 чипов: `FAV`, `ALL`, Jazz, Pop, Rock, **Electronic**, Ambient, Classical,
  Hip-Hop, Metal, Folk, World, Reggae, Latin, Blues, Soul, Country, News, Talk. Жанр собирается из многих тегов
  Radio Browser (параллельные запросы, без дублей, с кэшем). Electronic включает ambient, IDM, techno, house,
  trance, drum & bass, dubstep, synthwave, vaporwave, lounge и другие: в тестах около 3 300 станций
  против примерно 900 по одному тегу `electronic`. Каналы SomaFM распознаются и раскладываются по жанрам.
- **Страны на точечной карте.** Нажмите на страну на карте или выберите её из списка с числом станций.
- **RANDOM.** Одно нажатие включает случайную рабочую станцию из любой точки мира.
- **Избранное (FAV).** Отметьте станцию звёздочкой; список хранится на устройстве.
- **Сейчас играет.** Название станции, жанр, страна, битрейт и кодек, а также название трека из потока
  (ICY), если станция его передаёт.
- **Настоящие индикаторы.** Аналоговый VU-циферблат, волны левого и правого каналов и полоски уровня
  строятся по тому звуку, который сейчас играет.
- **Громкость в дБ.** Тонкая ретро-ручка от −48 до 0 дБ (по умолчанию −6 дБ).
- **Фоновое воспроизведение.** Служба с уведомлением и управлением на экране блокировки (Media3 MediaSession);
  пауза при отключении наушников, учёт аудиофокуса. Поддерживаются MP3, AAC, Ogg, FLAC и HLS.
- **Таймер сна.** Выкл / 15 / 30 / 45 / 60 / 90 минут.
- **Тема Neon Ink.** Тёмная и светлая, фуксия и циан на чернильно-синем, цвет шапки меняется вместе с жанром.
  Приложение помнит последнюю станцию, жанр, страну, сортировку, громкость и тему.

## Установка

1. Откройте [**последний релиз**](https://github.com/bezdess/radio-huba-android/releases/latest) на телефоне
   и скачайте `Radio-Huba-Android-<версия>.apk`.
2. Нажмите на файл. Если Android спросит, разрешите установку из браузера или файлового менеджера
   (*Настройки → Приложения → Специальный доступ → Установка неизвестных приложений*).
3. Откройте **Radio Huba**, разрешите уведомления (нужны для карточки плеера) и нажмите **RANDOM**.

Нужен Android 8.0 (API 26) или новее. Обновление ставится поверх предыдущей версии.

Проверить файл можно по SHA-256 из описания релиза: `sha256sum Radio-Huba-Android-1.1.4.apk`.

## Сборка из исходников

Нужны **JDK 17** и **Android SDK** (platform 35, build-tools 35). Ключ подписи не требуется.

```bash
git clone https://github.com/bezdess/radio-huba-android.git
cd radio-huba-android
echo "sdk.dir=$ANDROID_HOME" > local.properties   # или просто задайте ANDROID_HOME

./gradlew assembleDebug        # → app/build/outputs/apk/debug/app-debug.apk
./gradlew test                 # модульные тесты
```

**Подписанная релизная сборка.** Подпись необязательна и в репозитории не хранится. Передайте свой ключ
переменными окружения `HUBA_KEYSTORE_FILE`, `HUBA_KEYSTORE_PASSWORD`, `HUBA_KEY_ALIAS`, `HUBA_KEY_PASSWORD`
или через `keystore.properties` в корне (он в `.gitignore`, образец: `keystore.properties.example`),
затем `./gradlew assembleRelease`. Без ключа получится неподписанный APK. APK, подписанный вашим ключом,
нельзя установить поверх официального: подпись другая.

## Приватность

Нет аккаунтов, аналитики, рекламы, доступа к геолокации и контактам. Приложение обращается только к API
Radio Browser и к потокам станций, которые вы включаете. Подробности: [PRIVACY.md](PRIVACY.md) (на английском).

## Благодарности

- Данные станций: **[Radio Browser](https://www.radio-browser.info)**. Спасибо его авторам и всем, кто
  добавляет и проверяет станции. Если станции нет или она неверная, поправьте её там, и выиграют все приложения.
- Автор: **[glinki audio](https://github.com/bezdess)**.
- Библиотеки, шрифты и данные карты: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- Radio Huba воспроизводит сторонние потоки; контент принадлежит вещателям.

## Связанное

- 🌐 **Веб-версия:** <https://radio.musicinfratechlive.life> (те же станции, прямо в браузере).

## Участие и лицензия

Issues и pull request приветствуются: [CONTRIBUTING.md](CONTRIBUTING.md), [CHANGELOG.md](CHANGELOG.md).
Лицензия: [MIT](LICENSE).

> **Скриншоты** — реальные кадры экранов самого приложения с демонстрационными данными станций,
> см. [`tools/screenshots`](tools/screenshots/README.md).
