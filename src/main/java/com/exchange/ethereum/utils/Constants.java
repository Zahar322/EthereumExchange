package com.exchange.ethereum.utils;

public class Constants {

    public static final String ETHEREUM_NETWORK = "ethereum";
    public static final String TRANSFER_ABI = "0xddf252ad1be2c89b69c2b068fc378daa952ba7f163c4a11628f55a4df523b3ef";
    public static final String ETH_USD_PRICE_FEED = "0x5f4eC3Df9cbd43714FE2740f5E3616155c5b8419";
    public static final String USDT_USD_PRICE_FEED = "0x3E7d1eAB13ad0104d2750B8863b489D65364e32D";
    public static final String LINK_USD_PRICE_FEED = "0x2c1d072e956AFFC0D435Cb7AC38EF18d24d9127c";
    public static final String UNI_USD_PRICE_FEED = "0x553303d460EE0afB37EdFf9bE42922D8FF63220e";

    public static final class TelegramButtons {

        public static final String EXCHANGE_BUTTON = "\uD83D\uDD04 Обмен";
    }

    public static final class TelegramMessages {

        public static final String EXCHANGE_GREETINGS_MESSAGE = "\uD83D\uDD04 Обмен\n" +
                "\n" +
                "Я гарантирую безопасность сделки, удерживая криптовалюту продавца до момента оплаты покупателем.\n" +
                "\n" +
                "Если хочешь создать свое объявление, нажми [Мои объявления].";
    }
}
