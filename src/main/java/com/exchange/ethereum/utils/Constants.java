package com.exchange.ethereum.utils;

import com.exchange.ethereum.domain.model.statemachine.event.EventType;

import java.util.Map;

import static com.exchange.ethereum.domain.model.statemachine.event.EventType.BALANCE;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.BUY_EXCHANGE;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.OFFERS_LIST;
import static com.exchange.ethereum.domain.model.statemachine.event.EventType.SELL_EXCHANGE;

public class Constants {

    public static final String ETHEREUM_NETWORK = "ethereum";
    public static final String TRANSFER_ABI = "0xddf252ad1be2c89b69c2b068fc378daa952ba7f163c4a11628f55a4df523b3ef";
    public static final String ETH_USD_PRICE_FEED = "0x5f4eC3Df9cbd43714FE2740f5E3616155c5b8419";
    public static final String USDT_USD_PRICE_FEED = "0x3E7d1eAB13ad0104d2750B8863b489D65364e32D";
    public static final String LINK_USD_PRICE_FEED = "0x2c1d072e956AFFC0D435Cb7AC38EF18d24d9127c";
    public static final String UNI_USD_PRICE_FEED = "0x553303d460EE0afB37EdFf9bE42922D8FF63220e";

    public static final class TelegramButtons {

        public static final String EXCHANGE_BUTTON = "\uD83D\uDD04 Обмен";
        public static final String BUY_BUTTON = "Купить";
        public static final String SELL_BUTTON = "Продать";
        public static final String MY_OFFERS_BUTTON = "Мои объявления";
        public static final String REPORT_BUTTON = "Отчет";

        public static final Map<EventType, String> EXCHANGE_BUTTONS = Map.of(BUY_EXCHANGE, BUY_BUTTON, SELL_EXCHANGE, SELL_BUTTON);
        public static final Map<EventType, String> COMMON_BUTTONS = Map.of(OFFERS_LIST, MY_OFFERS_BUTTON, BALANCE, REPORT_BUTTON);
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
        public static final String NO_OFFERS_MESSAGE = "Нет объявлений";
    }
}
