-- Creating keyspace for Dnipro cascade hydroelectric power stations
CREATE KEYSPACE IF NOT EXISTS dniprohes WITH REPLICATION = {'class' : 'SimpleStrategy', 'replication_factor' : 1};

USE dniprohes;

-- Table of operational parameters of aggregates
CREATE TABLE IF NOT EXISTS aggregates_operational (
    station_id text,
    date date,
    aggregate_id int,
    timestamp bigint,
    water_level float,
    flow_rate float,
    pressure float,
    power float,
    PRIMARY KEY ((station_id, date), aggregate_id, timestamp)
) WITH CLUSTERING ORDER BY (aggregate_id ASC, timestamp ASC);

-- Table of reservoir data
CREATE TABLE IF NOT EXISTS reservoir_data (
    reservoir_id text,
    date date,
    timestamp bigint,
    level float,
    inflow float,
    water_temp float,
    PRIMARY KEY ((reservoir_id, date), timestamp)
) WITH CLUSTERING ORDER BY (timestamp ASC);

-- Table of daily station reports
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

-- Table of archive analytical indicators - Option 1: Primary key by station
CREATE TABLE IF NOT EXISTS archive_by_station (
    station_id text,
    year int,
    season text,
    total_production float,
    avg_power float,
    efficiency float,
    PRIMARY KEY (station_id, year, season)
) WITH CLUSTERING ORDER BY (year DESC, season ASC);

-- Table of archive analytical indicators - Option 2: Primary key by season/year
CREATE TABLE IF NOT EXISTS archive_by_season (
    year int,
    season text,
    station_id text,
    total_production float,
    avg_power float,
    efficiency float,
    PRIMARY KEY ((year, season), station_id)
);