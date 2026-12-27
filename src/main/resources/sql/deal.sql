-- Идемпотентная миграция для уже созданной БД: покупка, сделки, эскроу, отмена объявлений.
alter table offers add column if not exists status varchar(255) not null default 'ACTIVE';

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

do $$
begin
    if not exists (select 1 from pg_constraint where conname = 'fk_offers_account_details_id') then
        alter table offers add constraint fk_offers_account_details_id foreign key (account_details_id) references account_details(id);
    end if;
    if not exists (select 1 from pg_constraint where conname = 'fk_deals_offer_id') then
        alter table deals add constraint fk_deals_offer_id foreign key (offer_id) references offers(id);
    end if;
    if not exists (select 1 from pg_constraint where conname = 'fk_deals_buyer_account_id') then
        alter table deals add constraint fk_deals_buyer_account_id foreign key (buyer_account_id) references accounts(id);
    end if;
    if not exists (select 1 from pg_constraint where conname = 'fk_deals_seller_account_id') then
        alter table deals add constraint fk_deals_seller_account_id foreign key (seller_account_id) references accounts(id);
    end if;
    if not exists (select 1 from pg_constraint where conname = 'fk_deals_crypto_currency_id') then
        alter table deals add constraint fk_deals_crypto_currency_id foreign key (crypto_currency_id) references crypto_currencies(id);
    end if;
    if not exists (select 1 from pg_constraint where conname = 'fk_escrow_deal_id') then
        alter table escrow add constraint fk_escrow_deal_id foreign key (deal_id) references deals(id);
    end if;
    if not exists (select 1 from pg_constraint where conname = 'fk_escrow_crypto_currency_id') then
        alter table escrow add constraint fk_escrow_crypto_currency_id foreign key (crypto_currency_id) references crypto_currencies(id);
    end if;
end $$;

create index if not exists idx_offers_status on offers (status);
create index if not exists idx_deals_buyer_account_id on deals (buyer_account_id);
create index if not exists idx_deals_seller_account_id on deals (seller_account_id);
create index if not exists idx_deals_offer_id on deals (offer_id);
create index if not exists idx_escrow_deal_id on escrow (deal_id);
