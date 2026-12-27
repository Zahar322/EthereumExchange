# EthereumExchange

Telegram-бот и REST-сервис для P2P-обмена криптовалютой на Ethereum. Пользователь проходит пошаговые сценарии через Telegram-кнопки, состояние диалога хранится в PostgreSQL через Spring State Machine, курсы берутся из Chainlink, а работа с блокчейном идёт через web3j.

> **Статус:** учебный MVP в разработке. Работают создание/отмена объявлений на продажу, покупка по объявлению, сделка с эскроу, отчёт и добавление банковского счёта. Балансы и банковские карты не завершены.

## Возможности

- регистрация пользователя Telegram и автоматическое создание аккаунта;
- генерация кошельков для сетей `ethereum` и `arbitrum`;
- пошаговые сценарии на Spring State Machine с сохранением состояния в БД;
- создание объявления на продажу: сеть → валюта → способ оплаты → цена → лимиты → подтверждение (из меню «Продать» или «Мои объявления»);
- просмотр и отмена своих объявлений;
- покупка: сеть → валюта → выбор объявления → сумма → подтверждение;
- сделка и эскроу: удержание криптовалюты продавца, отметка оплаты покупателем, подтверждение продавцом и завершение/отмена с возвратом;
- отчёт по кошелькам, объявлениям, сделкам и эскроу с кнопками открытия активных сделок;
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
7. Предпросмотр → `Подтвердить` → объявление сохраняется в `offers` (статус `ACTIVE`).
8. `Мои объявления` показывает активные и отменённые объявления; активное можно отменить кнопкой.
9. `Купить` → выбор сети → валюты → активного объявления другого пользователя → суммы в USD → предпросмотр → подтверждение.
10. Создаётся сделка (`deals`) и запись эскроу (`escrow`, статус `LOCKED`). Покупатель нажимает «Я оплатил» (`PAID`), продавец подтверждает получение оплаты — эскроу `RELEASED`, сделка `COMPLETED`. Отмена до завершения возвращает эскроу (`REFUNDED`).
11. `Отчет` показывает кошельки, статистику объявлений/сделок/эскроу и активные сделки; нажатие на сделку открывает карточку с доступными действиями.
12. `EXCHANGE → SELL` ведёт по ветке выбора сети и валюты в создание объявления на продажу.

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

Скрипты: `src/main/resources/sql/init.sql` (схема и справочники), `statemachine.sql` (служебные таблицы Spring State Machine) и `deal.sql` (идемпотентная миграция для уже созданной БД: колонка `offers.status`, таблицы `deals` и `escrow`). `ddl-auto: none`, поэтому схема создаётся только SQL-скриптами.

Основные таблицы: `users`, `accounts`, `crypto_networks`, `crypto_currencies`, `crypto_currency_accounts`, `crypto_currency_rates`, `crypto_balance`, `account_details`, `bank_accounts`, `credit_cards`, `offers`, `deals`, `escrow`.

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
# для уже созданной БД:
psql -h localhost -U ethereum -d ethereum -f src/main/resources/sql/deal.sql
mvn clean package
```

Запуск из IntelliJ IDEA: `com.exchange.ethereum.EthereumExchangeLauncher`.  
Через Maven: `mvn org.springframework.boot:spring-boot-maven-plugin:2.7.6:run`.

Примечания: `statemachine.sql` не создаёт таблицу `guard`, на которую ссылается FK (на чистой БД скрипт нужно доработать); `init.sql` не идемпотентен; `spring-boot-maven-plugin` не подключён, поэтому jar не является исполняемым; автотестов нет.

## Ограничения

- Эскроу ведётся на уровне БД (`escrow`), без on-chain блокировки/перевода средств; балансы кошельков не синхронизируются.
- Банковская карта не завершена.
- Валидация ввода в FSM минимальная: ошибки сумм показываются сообщением без отдельного состояния/шага.
- В seed-данных: у DAI нет курса, USDC привязан к фиду USDT/USD, у Arbitrum нет валют, все валюты добавлены в Ethereum.
- REST-создание объявления не заполняет `type` и `accountDetail`.
- Балансы не синхронизируются; приватные ключи хранятся в БД открыто; REST API и Swagger без авторизации.
- Цены пулов захардкожены для mainnet, параметр `from` не используется; `ARBITRUM_TRANSFER_ABI` ошибочно используется как URL ноды; планировщик создаёт временный кошелёк для чтения контрактов.
- Нет миграций, Docker и `.gitignore`; `musor/` — старый черновик FSM, не участвующий в сборке.

## Лицензия

Не указана.
