# Employee service

## Docker container

To run this application you need docker installed with a Linux shared kernel (WSL works).

You must setup the following environment variables:

- JDBC_URL: a full url to the database (mysql) to connect to, must include the database name.
- DB_USERNAME: the username of the user to authenticate into the database.
- DB_PASSWORD: The password of the user to authenticate into the database.

You take a look at the [compose](docker-compose.yaml) file for reference.

## Open API spec

Specification available in [api-docs](/api-docs.yaml)

## Tests and coverage

Run `mvn test` to execute the tests and generate the JaCoCo report at
`target/site/jacoco/index.html`. Run `mvn verify` to additionally enforce at
least 80% line and branch coverage across the application.

The tests use isolated mocks and an in-memory H2 database; they do not require
MySQL or a running server. H2 exercises the repository queries but is not a
replacement for testing against MySQL itself.
