# Dnipro HES Cassandra Application

## Database Setup with Docker

This project uses Apache Cassandra as its database, containerized with Docker for easy setup and deployment.

### Prerequisites

- Docker and Docker Compose installed on your system
- JDK 21 for running the Kotlin application

### Starting Cassandra

To start the Cassandra database, run the following command from the project root directory:

```bash
docker-compose up -d
```

This will:
1. Start a Cassandra 4.1.3 container with the proper configuration
2. Initialize the database with the schema defined in `src/main/resources/schema.cql`
3. Expose port 9042 for CQL connections

### Verifying the Setup

You can verify that Cassandra is running and initialized with:

```bash
docker-compose ps
```

To check that the schema was properly loaded:

```bash
docker exec cassandra-dniprohes cqlsh -e "DESCRIBE KEYSPACES"
docker exec cassandra-dniprohes cqlsh -e "USE dniprohes; DESCRIBE TABLES"
```

### Connecting from Your Application

The application is already configured to connect to Cassandra at `localhost:9042` using the datacenter `datacenter1` and keyspace `dniprohes` as defined in `CassandraConnection.kt`.

### Stopping Cassandra

To stop the containers:

```bash
docker-compose down
```

To stop the containers and remove all data (for a clean start):

```bash
docker-compose down -v
```

## Troubleshooting

If you encounter connection issues from your application:

1. Check that the Cassandra container is running: `docker-compose ps`
2. Verify that port 9042 is exposed: `docker-compose port cassandra 9042`
3. Ensure the schema was initialized: `docker exec cassandra-dniprohes cqlsh -e "USE dniprohes; DESCRIBE TABLES"`
4. Check the container logs for errors: `docker-compose logs cassandra`