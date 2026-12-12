# Test release and recovery

Build on a clean checkout with `mvn -B verify`. Record the Java and Maven versions, revision, test totals and the covered core classes (Reservations and TimeRules). The HTTP adapter and browser UI are validated by workflow and manual tests outside the core coverage denominator.

Use a successful reviewed main revision to create an annotated `v0.1.0` tag for the integrated baseline and `v1.0.0` for the submission candidate. A tag triggers the Test deployment workflow. Its required CI job must succeed before Docker packaging and test environment smoke verification. The runner deploys the tagged image temporarily. Download the image archive or run the documented local build for a longer demonstration.

## Recovery drill

1. Keep the v0.1.0 and v1.0.0 image tags available locally. For each, download its release workflow artifact and run `docker load -i reservation-image.tar`.
2. Create a dedicated volume with `docker volume create reservation-recovery`. Run the final image using the commands below. Seed one active and one cancelled booking. Record their IDs and states from the administrator view or API.
3. Stop and remove the container with `docker rm -f reservation-recovery`. Keep the volume and start the previous image with the same mount, then run health and compare the two records.
4. Repeat with the final image to restore the demonstration. Both stock images use the same TSV format. If a later change alters the row format, take a snapshot before migration and test recovery on a copy before reusing the volume.

```bash
docker run -d --name reservation-recovery -p 127.0.0.1:8080:8080 \
  --mount source=reservation-recovery,target=/data reservation:v1.0.0
curl -fsS http://localhost:8080/health
docker logs reservation-recovery
```

Substitute `reservation:v0.1.0` for the rollback step. Use a free port and the matching localhost URL. Record the tag, health output, before and after data state, CI logs and any deviations in the evidence log.

## Repeatable checks

- NFR-01: `for i in {1..20}; do mvn -q -Dtest=BookingTest#simultaneousRequestsProduceExactlyOneBooking test || break; done`. Record the exit code of every execution and count 20 successful runs.
- NFR-02: use the recovery drill on the same demo volume.
- NFR-03: time two peer users on the three-task workflow and record observable errors and whether help was needed.
- NFR-04: start a local release with up to 100 rows and note the exact row count and machine details. In the command below ignore the five warm-ups. Record maximum seconds. Every measured value should be no greater than 0.250.

```bash
URL='http://127.0.0.1:8080/api/availability?resource=S1&start=2030-01-10T10:00&end=2030-01-10T11:00'
for i in {1..35}; do
  curl -fsS -o /dev/null -w '%{time_total}\n' -u student1:demo "$URL" || break
done | tee times.txt
tail -n +6 times.txt | sort -n | tail -1
```

Verify exactly 35 timing rows. Classroom Basic credentials are public synthetic selectors and must remain confined to local or isolated environments.

## Controlled diagnostic exercises

Use an isolated branch whose failing revision is never merged. Record exact revision, test, expected wrong behavior, actual failure, corrective revision and final green run. Three useful exercises are changing `start.isBefore(item.end())` to `!start.isAfter(item.end())` in Reservations (adjacent booking becomes occupied), removing the administrator guard in `all` (student sees others' bookings), and pointing the data directory to a regular file (writes fail without publishing a booking). Use actual defects when available. For sensitivity evidence, run the adjacency test before the mutation, after it and again after restoring the original. Make the restore as a new commit if you push the mutation, and label intentional runs accordingly.
