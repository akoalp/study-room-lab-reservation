# Study Room and Laboratory Reservation

Students can check availability, book a space, view their own records and cancel. Administrators can inspect all reservations and cancel on a student's behalf. The application uses synthetic identities and a local single-process dataset.

## Start locally

Use Java 21 and Maven 3.9.

```bash
mvn -B verify
java -jar target/reservation.jar
```

Open http://localhost:8080. Choose **Student 1**, select **Study Room 1** and try 10:00–11:00 on any demo date. Switch to **Student 2** and try the same interval, then try 11:00–12:00. Choose **Administrator** to inspect both bookings and cancel one. The same identity selection is intentionally available to all classroom demo participants. Use loopback or an isolated test environment. The demo has no production authentication, TLS or privacy guarantees. Dates use campus wall time and may be historical for repeatable testing.

## Docker and CI

```bash
docker build -t campus-reservation:local .
docker volume create campus-reservation-data
docker run -d --name campus-reservation -p 127.0.0.1:8080:8080 \
  --mount source=campus-reservation-data,target=/data campus-reservation:local
curl -fsS http://localhost:8080/health
```

Keep the volume for restarts. Run one server instance per data file. Use a local filesystem supporting atomic replacements. Maven writes XML test reports under `target/surefire-reports` and the JaCoCo report under `target/site/jacoco`. CI checks branches and PRs. Tags beginning with `v` test and deploy a container to a temporary GitHub runner, check health and publish a revision-labeled image archive.

## Data and constraints

The default file is `data/reservations.tsv`. Set `RESERVATION_FILE` and `PORT` to override the defaults. Product rules and limitations are in [the SRS](docs/SRS.md). See [the flow policy](docs/BOARD.md) and [operations notes](docs/OPERATIONS.md).
