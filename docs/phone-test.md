# Private phone test

The milestone is a classmate opening Campus Loop on a phone, posting a test listing, and seeing it after a manual refresh.

## Verified locally on 2026-12-05

- Chrome reproduced the original issue: the page on port `18080` fetched listings from `localhost:8080`. The packaged frontend now uses its own origin for both GET and POST and declares a mobile viewport.
- `mvn -o -B -ntp -f backend/pom.xml verify` built the WAR. The schema in `backend/sql/listings.sql` applied twice to a fresh MySQL 8.4 database.
- `tests/phone_smoke.py` passed in Chrome emulating a Pixel 7, with Tomcat 10.1 and a disposable MySQL database on loopback. It clicked **Post Listing**, checked for `201`, and found exactly one matching listing after a manual refresh.

## Physical phone test passed on 2026-12-05

The phone opened `http://100.70.69.156:18080/campus-loop/market/index.html` over Wi-Fi while the PC served it over Ethernet. Tomcat logged `201 Created` for the POST and `200 OK` for the listings request after reload. The tester confirmed the listing was visible after refresh. A direct MySQL query returned one row for `Phone test` with price `100.00` and condition `Good`.

The iPad also opened the site, saw `Phone test`, posted `iPad Test`, and showed both listings after refresh. Tomcat logged the iPad's POST and refresh, and a direct MySQL query confirmed both rows in the original container.

The instance is running with access restricted to this PC, the tested phone's IP, `100.70.82.130`, and the iPad at `100.65.165.141`. MySQL stays on loopback. Restarting Tomcat alone preserves the database. The fixture's `stop` mode removes the disposable database and its test data.

## Repeat or resume

1. Bind Tomcat's HTTP connector to the PC's LAN IPv4 address on port `18080` and restrict access to the approved IPs with Tomcat's `RemoteCIDRValve`. If the generated fixture still exists, use `powershell.exe -NoProfile -ExecutionPolicy Bypass -File backend/target/phone-fixture.ps1 full -BindAddress <pc-ip> -PhoneAddress <phone-ip> -AdditionalAddress "100.70.82.130,100.65.165.141"`. If Windows Firewall blocks a device, an administrator can allow TCP `18080` from that device's address on that interface.
2. Provision a test database and apply `backend/sql/listings.sql` to it. Configure the Tomcat process with `CAMPUS_LOOP_DB_URL`, `CAMPUS_LOOP_DB_USER`, and `CAMPUS_LOOP_DB_PASSWORD`. The URL defaults to `jdbc:mysql://127.0.0.1:3307/university_project` if unset. The runtime account needs `SELECT` and `INSERT` on `listings`.
3. Build with `mvn -f backend/pom.xml verify` and use the generated `backend/target/campus-loop.war` in Tomcat 10.1. Open `http://<host-address>:<http-port>/campus-loop/market/index.html` on the phone. The packaged page and API run on the same origin.
4. Have the classmate post a uniquely named test listing, manually refresh, and confirm the title, price, and condition still appear.

To rerun the automated check against an isolated instance, install Playwright in a Python test environment and run `python tests/phone_smoke.py <full-page-url>`. It uses installed Chrome by default and creates one test listing. Use `--channel msedge` for installed Edge.
