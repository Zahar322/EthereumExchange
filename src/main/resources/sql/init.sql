CREATE TABLE IF NOT EXISTS users(
    id serial not null,
    telegram_id bigint,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS accounts(
    id serial not null,
    user_id bigint,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS crypto_networks(
    id serial not null,
    name varchar(64),
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS crypto_currencies(
    id serial not null,
    address varchar(64),
    symbol varchar(64),
    decimals int,
    crypto_network_id bigint,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS crypto_currency_accounts(
    id serial not null,
    private_key varchar(64),
    password varchar(64),
    address varchar(64),
    crypto_network_id bigint,
    account_id bigint,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS crypto_currency_rates(
    id serial not null,
    crypto_currency_id bigint,
    address varchar(64),
    currency_from varchar(64),
    currency_to varchar(64),
    rate double precision,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS crypto_balance(
    id serial not null,
    crypto_currency_id bigint not null,
    crypto_account_id bigint not null,
    balance bigint not null,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS account_details(
    id serial not null,
    bank_name varchar(255),
    account_id bigint,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS credit_cards(
    id serial not null,
    card_number varchar(255),
    card_holder varchar(255),
    primary key(id)
);

CREATE TABLE IF NOT EXISTS bank_accounts(
    id serial not null,
    account varchar(255),
    primary key(id)
);

CREATE TABLE IF NOT EXISTS offers(
    id serial not null,
    account_details_id bigint not null,
    account_id bigint not null,
    crypto_currency_id bigint not null,
    type varchar(255),
    price double precision,
    min_limit double precision,
    max_limit double precision,
    status varchar(255) not null default 'ACTIVE',
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS deals(
    id serial not null,
    offer_id bigint not null,
    buyer_account_id bigint not null,
    seller_account_id bigint not null,
    crypto_currency_id bigint not null,
    price double precision,
    crypto_amount double precision,
    fiat_amount double precision,
    status varchar(255) not null,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

CREATE TABLE IF NOT EXISTS escrow(
    id serial not null,
    deal_id bigint not null,
    crypto_currency_id bigint not null,
    amount double precision,
    status varchar(255) not null,
    created_at timestamp not null default CURRENT_TIMESTAMP,
    updated_at timestamp,
    primary key(id)
);

alter table crypto_currency_accounts add constraint fk_crypto_currency_accounts_crypto_network_id foreign key (crypto_network_id) references crypto_networks(id);
alter table crypto_currency_accounts add constraint fk_crypto_currency_accounts_account_id foreign key (account_id) references accounts(id);
alter table crypto_balance add constraint fk_crypto_balance_crypto_currency_id foreign key (crypto_currency_id) references crypto_currencies(id);
alter table crypto_balance add constraint fk_crypto_balance_crypto_account_id foreign key (crypto_account_id) references crypto_currency_accounts(id);
alter table crypto_currency_rates add constraint fk_crypto_currency_rates_crypto_currency_id foreign key (crypto_currency_id) references crypto_currencies(id);
alter table crypto_currencies add constraint fk_crypto_currencies_crypto_network_id foreign key (crypto_network_id) references crypto_networks(id);
alter table accounts add constraint fk_accounts_user_id foreign key (user_id) references users(id);
alter table credit_cards add constraint fk_credit_cards_id foreign key (id) references account_details(id);
alter table bank_accounts add constraint fk_bank_accounts_id foreign key (id) references account_details(id);
alter table account_details add constraint fk_account_details_account_id foreign key (account_id) references accounts(id);
alter table offers add constraint fk_offers_account_id foreign key (account_id) references accounts(id);
alter table offers add constraint fk_offers_crypto_currency_id foreign key (crypto_currency_id) references crypto_currencies(id);
alter table offers add constraint fk_offers_account_details_id foreign key (account_details_id) references account_details(id);
alter table deals add constraint fk_deals_offer_id foreign key (offer_id) references offers(id);
alter table deals add constraint fk_deals_buyer_account_id foreign key (buyer_account_id) references accounts(id);
alter table deals add constraint fk_deals_seller_account_id foreign key (seller_account_id) references accounts(id);
alter table deals add constraint fk_deals_crypto_currency_id foreign key (crypto_currency_id) references crypto_currencies(id);
alter table escrow add constraint fk_escrow_deal_id foreign key (deal_id) references deals(id);
alter table escrow add constraint fk_escrow_crypto_currency_id foreign key (crypto_currency_id) references crypto_currencies(id);

create index if not exists idx_accounts_user_id on accounts (user_id);
create index if not exists idx_crypto_currency_accounts_account_id on crypto_currency_accounts (account_id);
create index if not exists idx_crypto_balance_crypto_account_id on crypto_balance (crypto_account_id);
create index if not exists idx_account_details_account_id on account_details (account_id);
create index if not exists idx_offers_account_id on offers (account_id);
create index if not exists idx_deals_buyer_account_id on deals (buyer_account_id);
create index if not exists idx_deals_seller_account_id on deals (seller_account_id);
create index if not exists idx_deals_offer_id on deals (offer_id);
create index if not exists idx_escrow_deal_id on escrow (deal_id);

insert into crypto_networks(name) values('ethereum');
insert into crypto_networks(name) values('arbitrum');

insert into crypto_currencies(address, symbol, decimals, crypto_network_id) values('0xC02aaA39b223FE8D0A0e5C4F27eAD9083C756Cc2', 'WETH', 18, 1);
insert into crypto_currencies(address, symbol, decimals, crypto_network_id) values('0xA0b86991c6218b36c1d19D4a2e9Eb0cE3606eB48', 'USDC', 6, 1);
insert into crypto_currencies(address, symbol, decimals, crypto_network_id) values('0x6B175474E89094C44Da98b954EedeAC495271d0F', 'DAI', 18, 1);
insert into crypto_currencies(address, symbol, decimals, crypto_network_id) values('0x514910771AF9Ca656af840dff83E8264EcF986CA', 'LINK', 18, 1);
insert into crypto_currencies(address, symbol, decimals, crypto_network_id) values('0x1f9840a85d5aF5bf1D1762F925BDADdC4201F984', 'UNI', 18, 1);

insert into crypto_currency_rates(crypto_currency_id, address, currency_from, currency_to) values (1, '0x5f4eC3Df9cbd43714FE2740f5E3616155c5b8419', 'ETH', 'USD');
insert into crypto_currency_rates(crypto_currency_id, address, currency_from, currency_to) values (2, '0x3E7d1eAB13ad0104d2750B8863b489D65364e32D', 'USDT', 'USD');
insert into crypto_currency_rates(crypto_currency_id, address, currency_from, currency_to) values (4, '0x2c1d072e956AFFC0D435Cb7AC38EF18d24d9127c', 'LINK', 'USD');
insert into crypto_currency_rates(crypto_currency_id, address, currency_from, currency_to) values (5, '0x553303d460EE0afB37EdFf9bE42922D8FF63220e', 'UNI', 'USD');