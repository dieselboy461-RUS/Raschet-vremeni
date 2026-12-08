# Расчет времени — Android-проект (сборка через GitHub)

Готовые исходники приложения «Расчет времени» (хронометраж ДСЕ, версия
с сегментным табло DSEG7 и тёмной темой). Интерфейс и вся логика — в
`app/src/main/assets/raschet-vremeni.html`; приложение — оболочка WebView
вокруг него. Данные хранятся локально (localStorage), интернет не нужен.
Пошаговая инструкция — в файле «инструкция-сборка-apk-github.docx».

## Сборка APK через GitHub Actions (без установки программ)

1. Создайте аккаунт на github.com (если его ещё нет).
2. «+» → New repository → имя, например `raschet-vremeni` → Public → Create.
3. На странице пустого репозитория нажмите «uploading an existing file»
   и перетащите всё содержимое этой папки: папки `app` и `.github`
   (начинается с точки — включите показ скрытых элементов в проводнике),
   файлы README.md, build.gradle, settings.gradle, gradle.properties.
4. Нажмите Commit changes — сборка «Build APK» запустится автоматически
   (вкладка Actions).
5. Через 5–10 минут: завершённый запуск → внизу раздел Artifacts →
   скачайте `raschet-vremeni-apk` → внутри лежит `app-debug.apk`.
6. Перекиньте APK на телефон и установите (разрешив установку
   из этого источника).

При обновлении интерфейса достаточно заменить raschet-vremeni.html
в app/src/main/assets/ — Actions пересоберёт APK автоматически.

## Запасной способ 1: Android Studio

1. Установите Android Studio (developer.android.com/studio).
2. File → Open → папка RaschetVremeni.
3. Если студия попросит Gradle: согласиться на создание wrapper по умолчанию
   или установить Gradle 8.5+ и указать путь в
   File → Settings → Build Tools → Gradle → Use Gradle from: Specified location.
   Gradle JDK: Embedded JDK (JBR 17).
4. Build → Build Bundle(s)/APK(s) → Build APK(s).
5. APK: app/build/outputs/apk/debug/app-debug.apk.

## Запасной способ 2: терминал

1. JDK 17 (adoptium.net) + Gradle 8.5+ (gradle.org/install).
2. В папке проекта: `gradle assembleDebug`
3. APK: `app/build/outputs/apk/debug/app-debug.apk`

## Настройки

- Название: app/src/main/res/values/strings.xml → app_name.
- Иконка: app/src/main/res/drawable/ic_launcher_foreground.xml
  (на Android 7–7.1 иконка может не отрисоваться — ограничение лаунчеров).
- Версия: app/build.gradle → versionCode / versionName.

## Важно

- Приложение самодостаточно: интерфейс вшит внутрь, офлайн-работа полная.
- Журнал замеров живёт в данных приложения; при удалении приложения — стирается,
  поэтому пользуйтесь экспортом CSV.
- Требования: Android 7.0+ (minSdk 24).

## Обновление от 07.12.2026

- Иконка приложения: секундомер с фирменным градиентом (PNG всех плотностей + адаптивная иконка API 26+).
- `app/src/main/assets/raschet-vremeni.html` обновлён до версии **v22.8**.

## Обновление от 07.12.2026 (v22.8)

- Сегментный ввод времени чч:мм:сс в карточках замеров и в окне ручного добавления.
- Окно ручного добавления замера (кнопка «✍ Вручную» в шапке).
- Плитка «Справка» с инструкцией по пользованию.
- Приборная панель: тёмный блок операции с индикатором статуса замера, секции с цветными значками.
- Новый вид шапки: заголовок + горизонтальный ряд кнопок (Вручную / Справка / Тема).

## Обновление от 08.12.2026 (v23.8 — экспорт в APK)

- Исправлена выгрузка CSV в приложении-APK: файл сохраняется в папку «Загрузки» телефона.
- Добавлен мост AndroidBridge в MainActivity.java и разрешение WRITE_EXTERNAL_STORAGE (maxSdkVersion 28) в манифесте.
- В Chrome (вне APK) поведение прежнее — обычное скачивание.
