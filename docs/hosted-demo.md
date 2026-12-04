# Hosted demo handoff

The demo uses one Tomcat app and one MySQL database. The application runs on the same origin as the listing API. Compose keeps MySQL data in the `demo-mysql` named volume and binds the HTTP port to loopback.

On 2026-12-05, the Docker build passed Maven verification and the mobile Chrome smoke test. The listing was still present after replacing both containers with the same named volume. The rehearsal used its own Compose project and preserved the LAN test database.

## Run locally

1. Copy `.env.example` to `.env` and set two distinct strong passwords. Keep `.env` private. `CAMPUS_LOOP_HTTP_PORT` defaults to `18081`.
2. From the repository root run `docker compose up --build -d --wait`.
3. Open `http://127.0.0.1:18081/campus-loop/market/index.html`. Post a test listing and refresh. The existing Chrome smoke test can also be run with `python tests/phone_smoke.py <full-page-url>` after installing Playwright in a test environment.
4. Run `docker compose down` to stop the demo and retain listings. Use the same Compose project name when bringing it back up so it reuses the volume.

MySQL applies `backend/sql/listings.sql` when it initializes an empty volume. Changing `.env` after initialization does not rotate existing database accounts. Keep the `demo-mysql` volume to preserve listings and back up the database before a host move.

## Put it on a host

Run the same stack on a Docker host. Put an HTTPS reverse proxy with private access control in front of the loopback app port. Preserve `/campus-loop/` in proxied requests and keep MySQL off the public network. Restrict the whole app, including `/campus-loop/api/`, before sharing the link. The app itself has no login yet.

Deployment needs a host, an HTTPS hostname or hosted endpoint, and approval to deploy. The existing LAN test uses a separate database and remains independent of this stack.
