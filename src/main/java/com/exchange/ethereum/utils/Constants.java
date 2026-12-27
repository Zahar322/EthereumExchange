package com.exchange.ethereum.utils;

import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.result.ResultType;

import java.math.BigDecimal;
import java.util.Map;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.ADD_ACCOUNT_DETAILS;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.BUY;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.OFFERS_LIST;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.REPORT;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.SELL;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.START_CREATE_ACCOUNT_DETAILS;
import static com.exchange.ethereum.domain.model.statemachine.result.ResultType.CREATE_OFFER;

public class Constants {

    public static final String ETHEREUM_NETWORK = "ethereum";
    public static final String TRANSFER_ABI = "0xddf252ad1be2c89b69c2b068fc378daa952ba7f163c4a11628f55a4df523b3ef";
    public static final String ETH_USD_PRICE_FEED = "0x5f4eC3Df9cbd43714FE2740f5E3616155c5b8419";
    public static final String USDT_USD_PRICE_FEED = "0x3E7d1eAB13ad0104d2750B8863b489D65364e32D";
    public static final String LINK_USD_PRICE_FEED = "0x2c1d072e956AFFC0D435Cb7AC38EF18d24d9127c";
    public static final String UNI_USD_PRICE_FEED = "0x553303d460EE0afB37EdFf9bE42922D8FF63220e";
    public static final Map<EventType, ResultType> EVENT_TO_RESULT = Map.of(EventType.START_EXCHANGE,
            ResultType.START_EXCHANGE,
            EventType.CREATE_OFFER,
            CREATE_OFFER,
            ADD_ACCOUNT_DETAILS,
            START_CREATE_ACCOUNT_DETAILS,
            EventType.REPORT,
            ResultType.REPORT);
    public static final BigDecimal HUNDRED = new BigDecimal("100");

    public static final class TelegramButtons {

        public static final String EXCHANGE_BUTTON = "\uD83D\uDD04 Обмен";
        public static final String BUY_BUTTON = "Купить";
        public static final String SELL_BUTTON = "Продать";
        public static final String MY_OFFERS_BUTTON = "Мои объявления";
        public static final String REPORT_BUTTON = "Отчет";

        public static final Map<EventType, String> EXCHANGE_BUTTONS = Map.of(BUY, BUY_BUTTON, SELL, SELL_BUTTON);
        public static final Map<EventType, String> COMMON_BUTTONS = Map.of(OFFERS_LIST, MY_OFFERS_BUTTON, REPORT, REPORT_BUTTON);
        public static final Map<EventType, String> BACK_TO_EXCHANGE_BUTTONS = Map.of(EventType.START_EXCHANGE, EXCHANGE_BUTTON);
    }

    public static final class TelegramMessages {

        public static final String EXCHANGE_GREETINGS_MESSAGE = "\uD83D\uDD04 Обмен\n" +
                "\n" +
                "Я гарантирую безопасность сделки, удерживая криптовалюту продавца до момента оплаты покупателем.\n" +
                "\n" +
                "Если хочешь создать свое объявление, нажми [Мои объявления].";
        public static final String EXCHANGE_SELL_MESSAGE = "\uD83D\uDD04 Объвления. Продажа\n" +
                "Что ты хочешь продать?";
        public static final String EXCHANGE_SELL_NETWORK_MESSAGE = "\uD83D\uDD04 Объвления. Продажа\n" +
                "Выбери сеть в которой хочешь продать";
        public static final String CREATE_OFFER_SELL_MESSAGE = "\uD83D\uDD04 Новое объвление. Продажа\n" +
                "Что ты хочешь продать?";
        public static final String CREATE_OFFER_SELL_NETWORK_MESSAGE = "\uD83D\uDD04 Новое объвление. Продажа\n" +
                "Выбери сеть в которой хочешь продать";
        public static final String NO_OFFERS_MESSAGE = "Нет объявлений";
        public static final String CREATE_OFFER_MESSAGE = "Разместить объявление";
        public static final String START_OFFER_MESSAGE = "Нет объявлений \n " +
                "Что ты хочешь сделать ?";
        public static final String CREATE_OFFER_ACCOUNT_DETAILS = "\uD83D\uDD04 Новое объвление. Продажа\n" +
                "Объявления: %s \n \n" +
                "Список способов оплаты. Выбери наиболее подходящий вариант вариант \n" +
                "";
        public static final String CREATE_ACCOUNT_DETAILS_MESSAGE = "\uD83D\uDCB0 Добавить способ оплаты.";
        public static final String CHOOSE_ACCOUNT_DETAILS_TYPE_MESSAGE = "\uD83D\uDCB0 Выберите тип способа оплаты.";
        public static final String CREDIT_CARD_MESSAGE = "\uD83D\uDCB3 Банковская карта";
        public static final String BANK_ACCOUNT_MESSAGE = "\uD83C\uDFE6 Счет";
        public static final String ENTER_CREDIT_CARD_NUMBER_MESSAGE = "\uD83D\uDCB3 Введите номер карты";
        public static final String ENTER_BANK_ACCOUNT_MESSAGE =  "\uD83C\uDFE6 Введите номер счета";
        public static final String ENTER_BANK_NAME_MESSAGE = "\uD83C\uDFE6 Введите название банка";
        public static final String PREVIEW_BANK_ACCOUNT_MESSAGE = "\uD83C\uDFE6 Детали по банковскому счету. \n" +
                "Номер счета: %s \n" +
                "Название банка: %s \n";
        public static final String PREVIEW_CREDIT_CARD_MESSAGE = "\uD83D\uDCB3 Детали по банковской карте. \n" +
                "Номер карты: %s \n" +
                "Держатель карты: %s \n" +
                "Название банка: %s \n";
        public static final String CONFIRM_MESSAGE = "Подтвердить";
        public static final String CANCEL_MESSAGE = "Отменить";
        public static final String RETURN_MESSAGE = "Вернуться к %s";
        public static final String OFFER_RETURN_MESSAGE = "размещению объявления";
        public static final String CREATE_CREDIT_CARD_SUCCESS_MESSAGE = "\uD83D\uDCB3 Банковская карта. \n" +
                "Номер карты: %s \n" +
                "Держатель карты: %s \n" +
                "Название банка: %s \n" +
                "Успешно добавлена";
        public static final String CREATE_BANK_ACCOUNT_SUCCESS_MESSAGE = "\uD83C\uDFE6 Банковский счет. \n" +
                "Номер счета: %s \n" +
                "Название банка: %s \n" +
                "Успешно добавлен";

        public static final String CREATE_OFFER_SETUP_PRICE_MESSAGE = "\uD83D\uDCB0 Укажи цену %s в $. \n" +
                "В виде фиксированного числа например 123.45 \n" +
                "или процента от биржевого курса +7%%, -5.3%% \n" +
                "или разницы от биржевого курса +100, -500 \n" +
                "текущий курс %s составляет - %s$. \n" +
                "Текущий курс не является фиксированной величиной и может меняться. \n" +
                "";

        public static final String CREATE_OFFER_SETUP_PRICE_LIMIT_MESSAGE = "\uD83D\uDCB0 Цена твоего объявления %s/USD составит %s$. \n" +
                "Укажи минимальную и максимальную сумму продажи в формате 1-1000 \n";

        public static final String CREATE_OFFER_PREVIEW_MESSAGE = "\uD83D\uDCB0 Продажа %s за USD. \n" +
                "Цена: %s$. \n" +
                "Способ оплаты: %s. \n" +
                "Мин и макс сумма сделки от %s до %s$. \n";

        public static final String CREATE_OFFER_SUCCESS_MESSAGE = "Объявление успешно создано. \n" +
                "Продажа %s за USD. \n" +
                "Цена: %s$. \n" +
                "Способ оплаты: %s. \n" +
                "Мин и макс сумма сделки от %s до %s$. \n";

        public static final String BUY_CHOOSE_NETWORK_MESSAGE = "🔄 Покупка\nВыбери сеть, в которой хочешь купить криптовалюту";
        public static final String BUY_CHOOSE_CURRENCY_MESSAGE = "🔄 Покупка\nВыбери валюту для покупки";
        public static final String BUY_OFFERS_MESSAGE = "🔄 Покупка. Доступные объявления";
        public static final String NO_BUY_OFFERS_MESSAGE = "Нет активных объявлений для покупки";
        public static final String BUY_OFFER_SELECTED_MESSAGE = "🔄 Покупка %s\nЦена: %s$ за 1 %s\nЛимиты сделки: от %s$ до %s$\nСпособ оплаты: %s\n\nВведи сумму сделки в USD, например 100";
        public static final String DEAL_PREVIEW_MESSAGE = "🧾 Предпросмотр сделки\n\nПокупка %s\nКоличество: %s %s\nЦена: %s$ за 1 %s\nСумма сделки: %s$\nСпособ оплаты: %s\nЭскроу удержит криптовалюту продавца до подтверждения оплаты.\n\nПодтвердить сделку?";
        public static final String DEAL_CREATED_MESSAGE = "✅ Сделка #%d создана\n\nПокупка %s за %s$\nКоличество: %s %s\nЦена: %s$ за 1 %s\nСпособ оплаты: %s\nСтатус: %s\nЭскроу: %s (удерживается %s %s)\n\n%s";
        public static final String DEAL_CANCELLED_MESSAGE = "❌ Сделка #%d отменена, средства возвращены из эскроу.\nСтатус: %s\nЭскроу: %s";
        public static final String DEAL_PAID_MESSAGE = "💰 Покупатель отметил оплату по сделке #%d.\nСтатус: %s\nЭскроу: %s";
        public static final String DEAL_COMPLETED_MESSAGE = "✅ Сделка #%d завершена. Эскроу выплачен продавцу.\nСтатус: %s\nЭскроу: %s";
        public static final String DEAL_INFO_MESSAGE = "🧾 Сделка #%d\n\nКуплено: %s %s\nСумма: %s$\nЦена: %s$ за 1 %s\nСпособ оплаты: %s\nСтатус: %s\nЭскроу: %s\nТвоя роль: %s";
        public static final String DEAL_BUYER_HINT = "Отметь оплату, когда переведёшь деньги продавцу.";
        public static final String DEAL_SELLER_HINT = "Ожидай оплаты от покупателя.";
        public static final String DEAL_WAIT_SELLER_HINT = "Ожидай подтверждения оплаты продавцом.";
        public static final String DEAL_SELLER_RELEASE_HINT = "После получения денег подтверди получение оплаты, чтобы выпустить эскроу.";
        public static final String DEAL_FINISHED_HINT = "Сделка завершена.";
        public static final String OFFER_CANCELLED_SUCCESS_MESSAGE = "❌ Объявление #%d отменено";
        public static final String OFFER_CANCEL_BUTTON = "Отменить #%s";
        public static final String OFFER_DRAFT_CANCELLED_MESSAGE = "Создание объявления отменено";
        public static final String DEAL_DRAFT_CANCELLED_MESSAGE = "Сделка отменена";
        public static final String INVALID_AMOUNT_MESSAGE = "Некорректная сумма: %s\nВведи сумму ещё раз в формате 100 или 100.50";
        public static final String OFFER_CANCELED_LABEL = "отменено";
    }
}
