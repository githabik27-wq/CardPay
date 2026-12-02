# CardPay — оплата картами

**CardPay** — Android-приложение для оплаты картами и управления ими. Тёмная тема,
градиенты, плавные анимации и минималистичный интерфейс по референсу.

## Описание проекта

Приложение позволяет:

- добавлять, сохранять, редактировать и удалять банковские карты;
- оплачивать через выбранную карту (экран «Оплата в магазине» с подтверждением суммы);
- просматривать историю транзакций и детали каждой операции;
- блокировать/разблокировать карту;
- получать локальные уведомления об операциях;
- сканировать карту камерой (CameraX + ML Kit);
- выгружать чек операции в PDF;
- защищать доступ биометрией (Face ID / отпечаток);
- выводить виджет быстрой оплаты на рабочий стол.

### Безопасность

- PAN карты шифруется **AES-256-GCM**, ключ хранится в **Android Keystore**;
- **CVV никогда не сохраняется** — он нужен только в момент добавления карты;
- HTTPS с **SSL Pinning** (certificate pinning) и запретом cleartext-трафика;
- подтверждение оплаты биометрией (BiometricPrompt).

### Демо-режим

По умолчанию приложение работает в **демо-режиме**: проверка карты и оплата
имитируются локально, при первом запуске создаются тестовые карты и история
операций. Для подключения боевого API укажите базовый URL в
`data/remote/NetworkModule.kt` и положите `app/google-services.json` для Firebase.

Тестовые карты (проходят проверку Луна):

| Карта | Номер |
|---|---|
| Visa Classic | `4242 4242 4242 4242` |
| Mastercard Gold | `5486 1111 0007 7764` |
| МИР (Tinkoff Black) | `2200 7000 0008 2023` |
| МИР (СберКарта) | `2202 2000 0005 9012` |

## Установка и запуск

### Требования

- Android Studio Hedgehog (2023.1.1) или новее;
- JDK 17;
- Android SDK Platform 35, Build-Tools 35;
- устройство или эмулятор с Android 8.0 (API 26) и выше.

### Сборка из командной строки

```bash
# Клонировать репозиторий
git clone https://github.com/<user>/cardpay-android.git
cd cardpay-android

# Собрать debug-APK
./gradlew :app:assembleDebug

# Установить на подключённое устройство
adb install app/build/outputs/apk/debug/app-debug.apk

# Запустить unit-тесты
./gradlew :app:testDebugUnitTest
```

APK будет создан в `app/build/outputs/apk/debug/app-debug.apk`.

### Запуск в Android Studio

1. Откройте папку проекта в Android Studio.
2. Дождитесь синхронизации Gradle.
3. Выберите конфигурацию `app` и нажмите **Run** (Shift+F10).

## Структура проекта

```
app/src/main/java/com/cardpay/app/
├── CardPayApp.kt                 # Application, инициализация DI
├── MainActivity.kt               # Единственная Activity (Compose)
├── core/
│   └── util/                     # MoneyFormatter, DateFormatter, Result-утилиты
├── data/
│   ├── crypto/                   # AES-256-GCM через Android Keystore
│   ├── demo/                     # Демо-данные при первом запуске
│   ├── local/                    # Room: сущности, DAO, база, мапперы
│   ├── pdf/                      # Экспорт чека в PDF
│   ├── remote/                   # Retrofit API, DTO, шлюзы (боевой и демо)
│   ├── repository/               # Реализации репозиториев
│   └── scanner/                  # Распознавание карты камерой (ML Kit)
├── di/
│   └── AppContainer.kt           # Ручная инъекция зависимостей
├── domain/
│   ├── gateway/                  # Интерфейс платёжного шлюза
│   ├── model/                    # Card, Transaction, Payment, AppSettings
│   ├── repository/               # Интерфейсы репозиториев
│   ├── usecase/                  # Use case'ы (карты, оплата, история, чеки)
│   └── validation/               # CardValidator (Лун), CardBrandDetector
├── presentation/
│   ├── biometric/                # BiometricPrompt и экран блокировки
│   ├── cards/                    # Список, добавление, сканер, детали карты
│   ├── components/               # Кнопки, поля ввода, карточки, состояния
│   ├── history/                  # История и детали операции
│   ├── navigation/               # Маршруты и NavHost
│   ├── onboarding/               # Экраны приветствия
│   ├── payment/                  # Экран оплаты
│   ├── settings/                 # Настройки
│   └── theme/                    # Цвета, типографика, тёмная тема
├── services/                     # Уведомления, Firebase Messaging
└── widget/                       # Виджет быстрой оплаты
```

Архитектура — **MVVM + Clean Architecture**: `presentation` → `domain` (use case'ы,
интерфейсы) → `data` (Room, Retrofit, Keystore). Зависимости направлены только
внутрь, доменный слой не зависит от Android.

## Использованные технологии

| Технология | Назначение |
|---|---|
| Kotlin 2.0 | Язык разработки |
| Jetpack Compose | UI (декларативный интерфейс) |
| Navigation Compose | Навигация между экранами |
| Material 3 | Компоненты и тёмная тема |
| Room | Локальная база данных (карты, история) |
| DataStore | Настройки приложения |
| Android Keystore | Ключи шифрования AES-256-GCM |
| Retrofit + OkHttp | Сетевой слой, SSL Pinning |
| CameraX + ML Kit | Сканирование карты камерой |
| BiometricPrompt | Подтверждение по биометрии |
| Firebase (опционально) | Push-уведомления, Crashlytics |
| Coroutines + Flow | Асинхронность и реактивное состояние |
| JUnit 4, Turbine, MockK | Unit-тесты |

## Локализация

Интерфейс полностью переведён на **русский (по умолчанию)** и **английский**
(`values/strings.xml`, `values-en/strings.xml`).

## Лицензия

Проект создан в учебных целях. Демо-режим не выполняет реальные платежи.
