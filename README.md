# EthereumExchange

Telegram-бот и REST-сервис для P2P-обмена криптовалютой на Ethereum. Пользователь проходит пошаговые сценарии через Telegram-кнопки, состояние диалога хранится в PostgreSQL через Spring State Machine, курсы берутся из Chainlink, а работа с блокчейном идёт через web3j.

> **Статус:** учебный MVP в разработке. Работает создание объявления на продажу и добавление банковского счёта. Покупка, сделка, эскроу, балансы и банковские карты не завершены.

## Возможности

- регистрация пользователя Telegram и автоматическое создание аккаунта;
- генерация кошельков для сетей `ethereum` и `arbitrum`;
- пошаговые сценарии на Spring State Machine с сохранением состояния в БД;
- создание объявления на продажу: сеть → валюта → способ оплаты → цена → лимиты → подтверждение;
- цены трёх типов: фиксированная, процент от курса, отклонение от курса;
- добавление банковского счёта (банковская карта — в разработке);
- обновление курсов из Chainlink по расписанию (раз в 5 минут);
- REST API и Swagger UI;
- web3j: ERC20-перевод, чтение цен Uniswap V3 и SushiSwap, заготовка слушателя `Transfer`.

## Стек

Java 11 · Spring Boot 2.7.6 · Maven · PostgreSQL · Spring Data JPA · Spring State Machine 3.2.1 (JPA persistence) · web3j 4.9.4 · TelegramBots 6.7.0 · MapStruct · Lombok · springdoc-openapi.

## Как устроено

```text
Telegram Update → ExchangeBot → TelegramService → StateService → Spring State Machine
                                                                    ↓
                                                              Actions / сервисы
                                                                    ↓
                                                     PostgreSQL · Ethereum RPC
                                                                    ↓
                                             Result → Telegram Result Service → Telegram API
```

- `api` — REST-контроллеры и DTO;
- `bot` — Telegram-бот (long polling);
- `domain` — модели, сервисы, MapStruct-мапперы и рендеринг ответов Telegram;
- `jpa` — сущности и репозитории;
- `statemachine` — действия и фабрика переходов FSM;
- `config`, `listener`, `utils` — конфигурация, слушатели и утилиты.

Идентификатор state machine — `id` пользователя в приложении. В `ExtendedState` передаются `user`, `event`, `result`, `session`, `accountDetails`. Состояние сохраняется через `JpaPersistingStateMachineInterceptor`.

## Основной сценарий в боте

1. Первое сообщение создаёт пользователя, аккаунт и кошельки (сейчас ответ приходит в виде JSON с кнопкой `🔄 Обмен`).
2. `🔄 Обмен` → меню `Купить` / `Продать` / `Мои объявления` / `Отчет`.
3. `Продать` → выбор сети → выбор валюты.
4. Выбор способа оплаты или добавление нового:
   - `Счёт` → номер счёта → название банка → подтверждение;
   - `Банковская карта` → сценарий не завершён.
5. Ввод цены: `123.45` (фиксированная), `+7%` / `-5.3%` (процент), `+100` / `-500` (отклонение в долларах).
6. Ввод лимитов: `1-1000`.
7. Предпросмотр → `Подтвердить` → объявление сохраняется в `offers`.

Цена считается в `RateUtils`: `FIX` — как есть; `PERCENTAGE` — `rate × (100 + price) / 100`; `MONEY` — `rate + price`.

## Блокчейн

- `CurrencyRateSchedulerService` раз в 5 минут вызывает `latestRoundData()` у Chainlink-фидов и сохраняет курс и время обновления.
- `CryptoCurrencyAccountService` генерирует EC-пару, адрес, приватный ключ и пароль кошелька.
- `EthereumService` отправляет ERC20-токены, читает `slot0` пула Uniswap V3 и `getReserves()` пула SushiSwap.
- ABI лежат в `src/main/resources/contracts`; Java-обёртки генерируются web3j Maven plugin. `ERC20.sol` — справочный интерфейс.
- Слушатель событий `Transfer` и сохранение балансов пока отключены.

## REST API

Базовый URL: `http://localhost:8100`. Swagger UI: `/swagger-ui`, OpenAPI: `/swagger/api-docs`.

| Метод | Путь | Назначение |
|---|---|---|
| `GET` | `/users/{telegramId}` | Получить пользователя |
| `POST` | `/users?telegramId=...` | Создать пользователя |
| `POST` | `/users/transfer?amount=&tokenAddress=&from=&to=` | ERC20-перевод |
| `GET` | `/users/price/{from}` | Цены `USDC/WETH` (Uniswap V3, SushiSwap) |
| `POST` | `/offers` | Создать объявление |
| `POST` | `/account-details` | Добавить способ оплаты |
| `GET` | `/currency-rates` | Сохранённые курсы |

Примеры тел запросов:

```json
// POST /offers
{
  "telegramId": 123456789,
  "offer": { "cryptoCurrencyId": 1, "price": 3000, "minLimit": 10, "maxLimit": 1000 }
}

// POST /account-details
{
  "telegramId": 123456789,
  "accountDetail": {
    "type": "bankAccount",
    "bankName": "Пример Банка",
    "bankAccount": "40817810000000000000"
  }
}
```

Для карты используется `"type": "creditCard"` с полями `cardNumber`, `cardHolder`, `bankName`.

## Данные

Скрипты: `src/main/resources/sql/init.sql` (схема и справочники) и `statemachine.sql` (служебные таблицы Spring State Machine). `ddl-auto: none`, поэтому схема создаётся только SQL-скриптами.

Основные таблицы: `users`, `accounts`, `crypto_networks`, `crypto_currencies`, `crypto_currency_accounts`, `crypto_currency_rates`, `crypto_balance`, `account_details`, `bank_accounts`, `credit_cards`, `offers`.

Связи: `User` 1:1 `Account`; `Account` 1:N кошельки и способы оплаты; `Offer` ссылается на аккаунт, валюту и способ оплаты. `bank_accounts` и `credit_cards` наследуют `account_details` (JOINED).

Начальные данные: сети `ethereum`, `arbitrum`; токены `WETH`, `USDC`, `DAI`, `LINK`, `UNI`; 4 курса Chainlink.

## Конфигурация

Файл: `src/main/resources/application.yaml`.

| Переменная / параметр | Назначение | По умолчанию |
|---|---|---|
| `server.port` | Порт HTTP | `8100` |
| `spring.datasource.*` | Подключение к PostgreSQL | `localhost:5432/ethereum`, `ethereum` / `ethereum` |
| `TELEGRAM_BOT_TOKEN` | Токен бота | обязателен |
| `TELEGRAM_BOT_NAME` | Username бота | обязателен |
| `ETHEREUM_NODE_URL` | Ethereum JSON-RPC | обязателен |
| `ETHEREUM_TRANSFER_ABI` | Signature `Transfer` | обязателен |
| `ARBITRUM_TRANSFER_ABI` | Сейчас используется как URL ноды Arbitrum | обязателен |
| `scheduler.currency-rate.period` | Период обновления курсов | `PT5M` |

БД можно переопределить через `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.

```powershell
$env:TELEGRAM_BOT_TOKEN = "123456:ABC..."
$env:TELEGRAM_BOT_NAME = "my_exchange_bot"
$env:ETHEREUM_NODE_URL = "https://mainnet.infura.io/v3/..."
$env:ETHEREUM_TRANSFER_ABI = "0xddf252ad1be2c89b69c2b068fc378daa952ba7f163c4a11628f55a4df523b3ef"
$env:ARBITRUM_TRANSFER_ABI = "https://arb1.arbitrum.io/rpc"
```

## Запуск

Требования: JDK 11, Maven 3.8+, PostgreSQL, Ethereum RPC, Telegram-бот.

```sql
CREATE ROLE ethereum LOGIN PASSWORD 'ethereum';
CREATE DATABASE ethereum OWNER ethereum;
```

```powershell
psql -h localhost -U ethereum -d ethereum -f src/main/resources/sql/init.sql
psql -h localhost -U ethereum -d ethereum -f src/main/resources/sql/statemachine.sql
mvn clean package
```

Запуск из IntelliJ IDEA: `com.exchange.ethereum.EthereumExchangeLauncher`.  
Через Maven: `mvn org.springframework.boot:spring-boot-maven-plugin:2.7.6:run`.

Примечания: `statemachine.sql` не создаёт таблицу `guard`, на которую ссылается FK (на чистой БД скрипт нужно доработать); `init.sql` не идемпотентен; `spring-boot-maven-plugin` не подключён, поэтому jar не является исполняемым; автотестов нет.

## Ограничения

- Покупка, сделка, эскроу, `Купить`, `Отчет`, отмена объявления и ветка `EXCHANGE → SELL` не реализованы.
- Банковская карта не завершена; непустой список объявлений не отображается.
- Нет валидации ввода и понятной обработки ошибок FSM; отрицательное отклонение `-500` ошибочно трактуется как положительное.
- В seed-данных: у DAI нет курса, USDC привязан к фиду USDT/USD, у Arbitrum нет валют, все валюты добавлены в Ethereum.
- REST-создание объявления не заполняет `type` и `accountDetail`.
- Балансы не синхронизируются; приватные ключи хранятся в БД открыто; REST API и Swagger без авторизации.
- Цены пулов захардкожены для mainnet, параметр `from` не используется; `ARBITRUM_TRANSFER_ABI` ошибочно используется как URL ноды; планировщик создаёт временный кошелёк для чтения контрактов.
- Нет миграций, Docker и `.gitignore`; `musor/` — старый черновик FSM, не участвующий в сборке.

## Лицензия

Не указана.
