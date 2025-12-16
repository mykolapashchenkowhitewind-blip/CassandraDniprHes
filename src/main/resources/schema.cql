-- u0421u0442u0432u043eu0440u0435u043du043du044f keyspace u0434u043bu044f u0433u0456u0434u0440u043eu0435u043bu0435u043au0442u0440u043eu0441u0442u0430u043du0446u0456u0439 u0414u043du0456u043fu0440u043eu0432u0441u044cu043au043eu0433u043e u043au0430u0441u043au0430u0434u0443
CREATE KEYSPACE IF NOT EXISTS dniprohes WITH REPLICATION = {'class' : 'SimpleStrategy', 'replication_factor' : 1};

USE dniprohes;

-- u0422u0430u0431u043bu0438u0446u044f u043eu043fu0435u0440u0430u0442u0438u0432u043du0438u0445 u043fu0430u0440u0430u043cu0435u0442u0440u0456u0432 u0430u0433u0440u0435u0433u0430u0442u0456u0432
CREATE TABLE IF NOT EXISTS aggregates_operational (
    station_id text,
    date date,
    aggregate_id int,
    timestamp timestamp,
    water_level float,
    flow_rate float,
    pressure float,
    power float,
    PRIMARY KEY ((station_id, date), aggregate_id, timestamp)
) WITH CLUSTERING ORDER BY (aggregate_id ASC, timestamp ASC);

-- u0422u0430u0431u043bu0438u0446u044f u0434u0430u043du0438u0445 u0432u043eu0434u043eu0441u0445u043eu0432u0438u0449
CREATE TABLE IF NOT EXISTS reservoir_data (
    reservoir_id text,
    date date,
    timestamp timestamp,
    level float,
    inflow float,
    water_temp float,
    PRIMARY KEY ((reservoir_id, date), timestamp)
) WITH CLUSTERING ORDER BY (timestamp ASC);

-- u0422u0430u0431u043bu0438u0446u044f u0434u0435u043du043du0438u0445 u0437u0432u0435u0434u0435u043du044c u043fu043e u0441u0442u0430u043du0446u0456u044fu0445
CREATE TABLE IF NOT EXISTS daily_station_reports (
    station_id text,
    date date,
    avg_power float,
    total_production float,
    max_power float,
    min_power float,
    max_water_level float,
    min_water_level float,
    PRIMARY KEY (station_id, date)
) WITH CLUSTERING ORDER BY (date DESC);

-- u0422u0430u0431u043bu0438u0446u044f u0430u0440u0445u0456u0432u043du0438u0445 u0430u043du0430u043bu0456u0442u0438u0447u043du0438u0445 u043fu043eu043au0430u0437u043du0438u043au0456u0432 - u0412u0430u0440u0456u0430u043du0442 1: u041fu0435u0440u0432u0438u043du043du0438u0439 u043au043bu044eu0447 u0437u0430 u0441u0442u0430u043du0446u0456u0454u044e
CREATE TABLE IF NOT EXISTS archive_by_station (
    station_id text,
    year int,
    season text,
    total_production float,
    avg_power float,
    efficiency float,
    PRIMARY KEY (station_id, year, season)
) WITH CLUSTERING ORDER BY (year DESC, season ASC);

-- u0422u0430u0431u043bu0438u0446u044f u0430u0440u0445u0456u0432u043du0438u0445 u0430u043du0430u043bu0456u0442u0438u0447u043du0438u0445 u043fu043eu043au0430u0437u043du0438u043au0456u0432 - u0412u0430u0440u0456u0430u043du0442 2: u041fu0435u0440u0432u0438u043du043du0438u0439 u043au043bu044eu0447 u0437u0430 u0441u0435u0437u043eu043du043eu043c/u0440u043eu043au043eu043c
CREATE TABLE IF NOT EXISTS archive_by_season (
    year int,
    season text,
    station_id text,
    total_production float,
    avg_power float,
    efficiency float,
    PRIMARY KEY ((year, season), station_id)
);