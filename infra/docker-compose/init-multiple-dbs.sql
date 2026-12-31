-- Database per service (CLAUDE.md): account-service, order-service, ledger-service and
-- portfolio-service each get their own login role and database, matching the credentials in
-- their application.yml. matching-engine and market-data-service have no database.
CREATE USER account WITH PASSWORD 'account';
CREATE DATABASE account OWNER account;

CREATE USER "order" WITH PASSWORD 'order';
CREATE DATABASE "order" OWNER "order";

CREATE USER ledger WITH PASSWORD 'ledger';
CREATE DATABASE ledger OWNER ledger;

CREATE USER portfolio WITH PASSWORD 'portfolio';
CREATE DATABASE portfolio OWNER portfolio;
