package com.exchange.ethereum.config;

import com.exchange.ethereum.domain.model.statemachine.event.EventType;
import com.exchange.ethereum.domain.model.statemachine.UserState;
import com.exchange.ethereum.listener.spring.ExchangeStateMachineListenerAdapter;
import com.exchange.ethereum.statemachine.factory.ActionFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;
import org.springframework.statemachine.service.DefaultStateMachineService;
import org.springframework.statemachine.service.StateMachineService;

import static com.exchange.ethereum.domain.model.statemachine.UserState.ADD_BANK_NAME;
import static com.exchange.ethereum.domain.model.statemachine.UserState.BUY;
import static com.exchange.ethereum.domain.model.statemachine.UserState.BUY_OFFERS;
import static com.exchange.ethereum.domain.model.statemachine.UserState.CONFIRM_OFFER;
import static com.exchange.ethereum.domain.model.statemachine.UserState.CREATE_ACCOUNT_DETAILS;
import static com.exchange.ethereum.domain.model.statemachine.UserState.CREATE_BANK_ACCOUNT;
import static com.exchange.ethereum.domain.model.statemachine.UserState.CREATE_CREDIT_CARD;
import static com.exchange.ethereum.domain.model.statemachine.UserState.CREATE_OFFER;
import static com.exchange.ethereum.domain.model.statemachine.UserState.DEAL_CONFIRM;
import static com.exchange.ethereum.domain.model.statemachine.UserState.IDLE;
import static com.exchange.ethereum.domain.model.statemachine.UserState.OFFER_AMOUNT;
import static com.exchange.ethereum.domain.model.statemachine.UserState.PREVIEW_ACCOUNT_DETAILS;
import static com.exchange.ethereum.domain.model.statemachine.UserState.SELL;
import static com.exchange.ethereum.domain.model.statemachine.UserState.SETUP_OFFER_LIMIT;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.BUY_CHOOSE_CURRENCY_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.BUY_CHOOSE_NETWORK_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.BUY_OFFER_SELECTED_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.BUY_OFFERS_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CHOOSE_ACCOUNT_DETAILS_TYPE_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_ACCOUNT_DETAILS;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_SELL_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.CREATE_OFFER_SELL_NETWORK_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.DEAL_DRAFT_CANCELLED_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.ENTER_BANK_ACCOUNT_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.ENTER_CREDIT_CARD_NUMBER_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.EXCHANGE_GREETINGS_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.EXCHANGE_SELL_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.EXCHANGE_SELL_NETWORK_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.NO_OFFERS_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.OFFER_DRAFT_CANCELLED_MESSAGE;
import static com.exchange.ethereum.utils.Constants.TelegramMessages.START_OFFER_MESSAGE;

@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableStateMachineFactory(contextEvents = false)
public class ExchangeStateMachineConfig extends StateMachineConfigurerAdapter<UserState, EventType> {

    public static final String USER = "user";
    public static final String EVENT_KEY = "event";
    public static final String HAS_ERROR_KEY = "hasError";
    public static final String ERROR_KEY = "error";
    public static final String RESULT = "result";
    public static final String SESSION = "session";
    public static final String ACCOUNT_DETAILS = "accountDetails";

    private final ActionFactory actionFactory;
    private final StateMachineRuntimePersister<UserState, EventType, String> stateMachineRuntimePersister;

    @Bean
    public StateMachineService<UserState, EventType> stateMachineService(StateMachineFactory<UserState, EventType> stateMachineFactory) {
        return new DefaultStateMachineService<>(stateMachineFactory, stateMachineRuntimePersister);
    }

    @Override
    public void configure(StateMachineConfigurationConfigurer<UserState, EventType> config) throws Exception {
        config.withConfiguration().listener(new ExchangeStateMachineListenerAdapter())
                .and().withPersistence().runtimePersister(stateMachineRuntimePersister);
    }

    @Override
    public void configure(StateMachineStateConfigurer<UserState, EventType> states) throws Exception {
        states.withStates()
                .initial(UserState.INIT)
                .state(UserState.INIT)
                .state(UserState.IDLE)
                .state(UserState.WORKING)
                .state(UserState.EXCHANGE)
                .state(BUY)
                .state(BUY_OFFERS)
                .state(OFFER_AMOUNT)
                .state(DEAL_CONFIRM)
                .state(SELL)
                .state(CREATE_OFFER)
                .state(CREATE_ACCOUNT_DETAILS)
                .state(CREATE_CREDIT_CARD)
                .state(CREATE_BANK_ACCOUNT)
                .state(ADD_BANK_NAME)
                .state(PREVIEW_ACCOUNT_DETAILS)
                .state(CONFIRM_OFFER)
                .state(SETUP_OFFER_LIMIT)
                .choice(UserState.FINISHED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<UserState, EventType> transitions) throws Exception {
        transitions.withExternal()
                .source(IDLE).event(EventType.INIT).target(UserState.INIT)
                .action(actionFactory.init())
                .and()
                .withExternal()
                .source(UserState.INIT).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())
                .and()
                .withExternal()
                .source(IDLE).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())

                .and()
                .withExternal()
                .source(IDLE).event(EventType.START_EXCHANGE).target(UserState.EXCHANGE)
                .action(actionFactory.message(EXCHANGE_GREETINGS_MESSAGE))

                .and()
                .withExternal()
                .source(UserState.EXCHANGE).event(EventType.START_EXCHANGE).target(UserState.EXCHANGE)
                .action(actionFactory.message(EXCHANGE_GREETINGS_MESSAGE))

                .and()
                .withExternal()
                .source(UserState.EXCHANGE).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())

                // EXCHANGE -> SELL branch
                .and()
                .withExternal()
                .source(UserState.EXCHANGE).event(EventType.SELL).target(SELL)
                .action(actionFactory.cryptoNetwork(EXCHANGE_SELL_NETWORK_MESSAGE))

                .and()
                .withExternal()
                .source(SELL).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())

                .and()
                .withExternal()
                .source(SELL).event(EventType.START_EXCHANGE).target(UserState.EXCHANGE)
                .action(actionFactory.message(EXCHANGE_GREETINGS_MESSAGE))

                .and()
                .withInternal()
                .source(SELL).event(EventType.NETWORK)
                .action(actionFactory.cryptoCurrency(EXCHANGE_SELL_MESSAGE))

                .and()
                .withExternal()
                .source(SELL).event(EventType.CRYPTO_CURRENCY).target(CREATE_OFFER)
                .action(actionFactory.accountDetails(CREATE_OFFER_ACCOUNT_DETAILS))

                // EXCHANGE -> BUY branch
                .and()
                .withExternal()
                .source(UserState.EXCHANGE).event(EventType.BUY).target(BUY)
                .action(actionFactory.cryptoNetwork(BUY_CHOOSE_NETWORK_MESSAGE))

                .and()
                .withExternal()
                .source(BUY).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())

                .and()
                .withExternal()
                .source(BUY).event(EventType.START_EXCHANGE).target(UserState.EXCHANGE)
                .action(actionFactory.message(EXCHANGE_GREETINGS_MESSAGE))

                .and()
                .withInternal()
                .source(BUY).event(EventType.NETWORK)
                .action(actionFactory.cryptoCurrency(BUY_CHOOSE_CURRENCY_MESSAGE))

                .and()
                .withExternal()
                .source(BUY).event(EventType.CRYPTO_CURRENCY).target(BUY_OFFERS)
                .action(actionFactory.buyOffers(BUY_OFFERS_MESSAGE))

                .and()
                .withExternal()
                .source(BUY_OFFERS).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())

                .and()
                .withExternal()
                .source(BUY_OFFERS).event(EventType.START_EXCHANGE).target(UserState.EXCHANGE)
                .action(actionFactory.message(EXCHANGE_GREETINGS_MESSAGE))

                .and()
                .withExternal()
                .source(BUY_OFFERS).event(EventType.BUY_OFFER).target(OFFER_AMOUNT)
                .action(actionFactory.selectBuyOffer(BUY_OFFER_SELECTED_MESSAGE))

                .and()
                .withExternal()
                .source(OFFER_AMOUNT).event(EventType.INPUT).target(DEAL_CONFIRM)
                .action(actionFactory.prepareDealPreview())

                .and()
                .withExternal()
                .source(OFFER_AMOUNT).event(EventType.START_EXCHANGE).target(UserState.EXCHANGE)
                .action(actionFactory.message(EXCHANGE_GREETINGS_MESSAGE))

                .and()
                .withExternal()
                .source(OFFER_AMOUNT).event(EventType.CANCEL_OFFER).target(IDLE)
                .action(actionFactory.message(DEAL_DRAFT_CANCELLED_MESSAGE))

                .and()
                .withExternal()
                .source(DEAL_CONFIRM).event(EventType.INPUT).target(DEAL_CONFIRM)
                .action(actionFactory.prepareDealPreview())

                .and()
                .withExternal()
                .source(DEAL_CONFIRM).event(EventType.START_EXCHANGE).target(UserState.EXCHANGE)
                .action(actionFactory.message(EXCHANGE_GREETINGS_MESSAGE))

                .and()
                .withExternal()
                .source(DEAL_CONFIRM).event(EventType.CONFIRM_DEAL).target(IDLE)
                .action(actionFactory.createDeal())

                .and()
                .withExternal()
                .source(DEAL_CONFIRM).event(EventType.CANCEL_OFFER).target(IDLE)
                .action(actionFactory.message(DEAL_DRAFT_CANCELLED_MESSAGE))

                // My offers / report
                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.OFFERS_LIST)
                .action(actionFactory.offer(NO_OFFERS_MESSAGE))

                .and()
                .withInternal()
                .source(IDLE).event(EventType.OFFERS_LIST)
                .action(actionFactory.offer(NO_OFFERS_MESSAGE))

                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.REPORT)
                .action(actionFactory.report())

                .and()
                .withInternal()
                .source(IDLE).event(EventType.REPORT)
                .action(actionFactory.report())

                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.CANCEL_OFFER)
                .action(actionFactory.cancelOffer())

                .and()
                .withInternal()
                .source(IDLE).event(EventType.CANCEL_OFFER)
                .action(actionFactory.cancelOffer())

                // Deal callbacks
                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.OPEN_DEAL)
                .action(actionFactory.openDeal())
                .and()
                .withInternal()
                .source(IDLE).event(EventType.OPEN_DEAL)
                .action(actionFactory.openDeal())

                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.BUYER_PAID)
                .action(actionFactory.buyerPaid())
                .and()
                .withInternal()
                .source(IDLE).event(EventType.BUYER_PAID)
                .action(actionFactory.buyerPaid())

                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.SELLER_RELEASE)
                .action(actionFactory.sellerRelease())
                .and()
                .withInternal()
                .source(IDLE).event(EventType.SELLER_RELEASE)
                .action(actionFactory.sellerRelease())

                .and()
                .withInternal()
                .source(UserState.EXCHANGE).event(EventType.CANCEL_DEAL)
                .action(actionFactory.cancelDeal())
                .and()
                .withInternal()
                .source(IDLE).event(EventType.CANCEL_DEAL)
                .action(actionFactory.cancelDeal())

                .and()
                .withExternal()
                .source(UserState.EXCHANGE).event(EventType.CREATE_OFFER).target(CREATE_OFFER)
                .action(actionFactory.message(START_OFFER_MESSAGE))

                .and()
                .withExternal()
                .source(IDLE).event(EventType.CREATE_OFFER).target(CREATE_OFFER)
                .action(actionFactory.message(START_OFFER_MESSAGE))

                .and()
                .withInternal()
                .source(CREATE_OFFER).event(EventType.SELL)
                .action(actionFactory.cryptoNetwork(CREATE_OFFER_SELL_NETWORK_MESSAGE))

                .and()
                .withInternal()
                .source(CREATE_OFFER).event(EventType.NETWORK)
                .action(actionFactory.cryptoCurrency(CREATE_OFFER_SELL_MESSAGE))

                .and()
                .withExternal()
                .source(CREATE_OFFER).event(EventType.CRYPTO_CURRENCY).target(CREATE_OFFER)
                .action(actionFactory.accountDetails(CREATE_OFFER_ACCOUNT_DETAILS))

                .and()
                .withExternal()
                .source(CREATE_OFFER).event(EventType.ADD_ACCOUNT_DETAILS).target(CREATE_ACCOUNT_DETAILS)
                .action(actionFactory.message(CHOOSE_ACCOUNT_DETAILS_TYPE_MESSAGE))

                .and()
                .withExternal()
                .source(CREATE_ACCOUNT_DETAILS).event(EventType.ADD_CREDIT_CARD).target(CREATE_CREDIT_CARD)
                .action(actionFactory.selectAccountDetails(ENTER_CREDIT_CARD_NUMBER_MESSAGE))

                .and()
                .withExternal()
                .source(CREATE_ACCOUNT_DETAILS).event(EventType.ADD_BANK_ACCOUNT).target(CREATE_BANK_ACCOUNT)
                .action(actionFactory.selectAccountDetails(ENTER_BANK_ACCOUNT_MESSAGE))

                .and()
                .withExternal()
                .source(CREATE_BANK_ACCOUNT).event(EventType.INPUT).target(ADD_BANK_NAME)
                .action(actionFactory.addBankAccount())

                .and()
                .withExternal()
                .source(ADD_BANK_NAME).event(EventType.INPUT).target(PREVIEW_ACCOUNT_DETAILS)
                .action(actionFactory.previewAccountDetails())

                .and()
                .withInternal()
                .source(PREVIEW_ACCOUNT_DETAILS).event(EventType.CONFIRM_CREATE_ACCOUNT_DETAILS)
                .action(actionFactory.createAccountDetailsAction())

                .and()
                .withExternal()
                .source(CREATE_OFFER).event(EventType.ACCOUNT_DETAILS).target(CREATE_OFFER)
                .action(actionFactory.selectOfferAccountDetails())

                .and()
                .withExternal()
                .source(CREATE_OFFER).event(EventType.INPUT).target(SETUP_OFFER_LIMIT)
                .action(actionFactory.setupOfferPriceAction())

                .and()
                .withExternal()
                .source(SETUP_OFFER_LIMIT).event(EventType.INPUT).target(CONFIRM_OFFER)
                .action(actionFactory.setupOfferPriceLimit())

                .and()
                .withExternal()
                .source(CONFIRM_OFFER).event(EventType.CONFIRM_OFFER).target(IDLE)
                .action(actionFactory.createOffer())

                .and()
                .withExternal()
                .source(CONFIRM_OFFER).event(EventType.CANCEL_OFFER).target(IDLE)
                .action(actionFactory.message(OFFER_DRAFT_CANCELLED_MESSAGE))

                .and()
                .withExternal()
                .source(CONFIRM_OFFER).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())

                .and()
                .withExternal()
                .source(PREVIEW_ACCOUNT_DETAILS).event(EventType.RETURN_SELL_OFFER).target(CREATE_OFFER)
                .action(actionFactory.accountDetails(CREATE_OFFER_ACCOUNT_DETAILS))

                .and()
                .withExternal()
                .source(CREATE_ACCOUNT_DETAILS).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())

                .and()
                .withExternal()
                .source(PREVIEW_ACCOUNT_DETAILS).event(EventType.INPUT).target(IDLE)
                .action(actionFactory.idle())

                .and()
                .withExternal()
                .source(IDLE).event(EventType.BUY_OFFER).target(UserState.WORKING)
                .and()
                .withExternal()
                .source(UserState.WORKING).event(EventType.FINISHED).target(UserState.FINISHED)
                .and()
                .withChoice()
                .source(UserState.FINISHED)
                .last(IDLE);
    }
}
