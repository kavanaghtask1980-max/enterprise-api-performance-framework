# Enterprise REST Assured API, Contract & JMeter Performance Framework

[![Java API & JMeter Performance CI](https://github.com/kavanaghtask1980-max/enterprise-api-performance-framework/actions/workflows/api-perf-pipeline.yml/badge.svg)](https://github.com/kavanaghtask1980-max/enterprise-api-performance-framework/actions/workflows/api-perf-pipeline.yml)

A production-grade **Java 21 + REST Assured 5.5 + Jackson + TestNG + Apache JMeter 5** test automation and performance engineering framework targeting containerized REST microservices.


## Live Hosted CI Reports (Auto-Published via GitHub Pages)
* **[Live Reports Portal (ExtentReports + JMeter HTML Dashboard)](https://kavanaghtask1980-max.github.io/enterprise-api-performance-framework/)**

---

## Architectural Highlights

* **SDK-Style Domain Resource Clients (BaseApiClient, AuthClient, BookingClient):** Encapsulates reusable RequestSpecification builders, cookie session injection, and domain endpoints so tests read like clean business workflows without scattered URLs or header boilerplate.
* **Immutable Java 21 Record POJOs (AuthRequest, AuthResponse, Booking, BookingDates, BookingResponse):** Type-safe Jackson request/response serialization and deserialization with zero getter/setter clutter.
* **Strict JSON Schema Contract Enforcement (json-schema-validator):** Validates field presence, data types, regex date formats (YYYY-MM-DD), and additionalProperties: false across /auth and /booking endpoints.
* **100% Self-Contained & Collision-Proof Execution:** Provisions unique dynamic payloads (ThreadLocalRandom) and executes guaranteed finally cleanup (safeCleanupBooking) across Smoke, full CRUD (POST -> GET -> PUT -> PATCH -> DELETE), Auth/Security (403 unauthenticated/forged token checks), and Negative/UTF-8/Emoji suites.
* **Automated Non-GUI Apache JMeter 5 Performance Gate (.jmx + CI/CD):** Parameterized JMeter load plan (CSV Data Set Config, JSON Extractor token & ID correlation, <1000ms Duration Assertion) executed in Non-GUI CLI mode (jmeter -n -t ... -e -o html-dashboard) inside GitHub Actionsfailing the pipeline automatically on any HTTP error or SLA breach and publishing the interactive JMeter HTML Dashboard.


## Live Hosted CI Reports (Auto-Published via GitHub Pages)
* **[Live Reports Portal (ExtentReports + JMeter HTML Dashboard)](https://kavanaghtask1980-max.github.io/enterprise-api-performance-framework/)**

---

## Execution Profiles

| Profile / Command | Scope |
| :--- | :--- |
| mvn clean test | Full REST Assured API, Contract, Security & Negative Pyramid |
| mvn test -Psmoke | Healthcheck (/ping) & Auth token lifecycle |
| mvn test -Pcrud | End-to-end POST -> GET -> PUT -> PATCH -> DELETE & query filters |
| mvn test -Pcontract | JSON Schema contract enforcement |
| mvn test -Psecurity | Unauthenticated & forged-token 403 Forbidden boundary checks |
| jmeter -n -t performance/booking_load_test.jmx -l results.jtl -e -o report/ | Non-GUI CLI load generation + HTML Dashboard |