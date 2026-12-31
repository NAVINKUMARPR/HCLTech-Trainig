# Production Monitoring Checklist — Assignment 9

A practical production monitoring checklist covering **Availability**, **Latency**, **Errors**, **Resource Use**, and **Log Hygiene & Security**, aligned with the Four Golden Signals and Spring Boot Actuator / Micrometer metrics.

---

## 1. Key Metrics & Alert Thresholds (Reference Table)

| Pillar | Metric / Signal | Actuator / Micrometer Source | Suggested Warning | Suggested Critical (Page) |
| :--- | :--- | :--- | :--- | :--- |
| **Availability** | Liveness & readiness probes | `/actuator/health/liveness`, `/actuator/health/readiness` | 1 failed check | 3 consecutive failures or `DOWN` > 1 min |
| **Availability** | Synthetic API uptime check | External probe on `/actuator/health` & core `GET` endpoint | < 99.9% (5m window) | < 99.5% (5m window) |
| **Latency** | HTTP request latency (p95 / p99) | `http.server.requests` (percentiles / histogram) | p95 > 400 ms | p99 > 1000 ms for 5 min |
| **Latency** | Downstream dependency call time | Custom `Timer` / WebClient metrics | p95 > 500 ms | Timeouts > 1% of calls |
| **Errors** | HTTP 5xx server error rate | `http.server.requests{status="5xx"}` | > 0.5% for 5 min | > 2% for 3 min |
| **Errors** | HTTP 4xx client / auth failure spike | `http.server.requests{status="4xx"}` | > 5% (investigate client/attacks) | Sudden 5x spike on `/api/auth/token` |
| **Resource Use** | JVM Heap usage | `jvm.memory.used{area="heap"}` / `jvm.memory.max` | > 75% sustained 10 min | > 90% or `OutOfMemoryError` |
| **Resource Use** | GC pause duration | `jvm.gc.pause` | p99 > 200 ms | > 500 ms or GC overhead > 5% CPU |
| **Resource Use** | CPU utilization | `process.cpu.usage`, `system.cpu.usage` | > 70% for 10 min | > 90% for 5 min |
| **Resource Use** | Disk space free | `disk.free` / `disk.total` | < 20% free | < 10% free |
| **Resource Use** | Tomcat threads & DB pool | `tomcat.threads.busy`, `hikaricp.connections.active` | > 75% pool/threads | > 95% or pending requests rising |

---

## 2. Availability Checklist
- [ ] Configure Kubernetes/load-balancer **liveness** (`/actuator/health/liveness`) and **readiness** (`/actuator/health/readiness`) probes.
- [ ] Add custom `HealthIndicator` checks for critical dependencies (database, cache, message broker, external APIs).
- [ ] Keep `/actuator/health` details restricted (`management.endpoint.health.show-details=when_authorized`) so internal topology isn't public.
- [ ] Run external synthetic uptime checks from at least two regions against critical user journeys.
- [ ] Define SLOs (e.g., 99.9% monthly uptime) and verify alert routing (Slack/email for warning, PagerDuty/on-call for critical).
- [ ] Test graceful shutdown and rolling restarts without dropping in-flight requests.

---

## 3. Latency Checklist
- [ ] Enable Micrometer histogram/percentiles (`p50`, `p95`, `p99`) on `http.server.requests` — never monitor averages alone.
- [ ] Track latency **per route and HTTP method** so a slow endpoint isn't hidden by fast health checks.
- [ ] Set explicit connection and read timeouts on all outbound HTTP/DB calls so slow dependencies fail fast.
- [ ] Instrument slow database queries and external API calls with correlation IDs and `durationMs`.
- [ ] Watch for tail-latency regressions right after every deployment (compare canary vs baseline).

---

## 4. Errors Checklist
- [ ] Monitor **5xx rate** separately from **4xx rate** (4xx signals client/validation issues or probing; 5xx signals service bugs or outages).
- [ ] Alert on repeated `ERROR` logs and uncaught exceptions (`SocketTimeoutException`, `DataAccessException`, etc.).
- [ ] Track elevated `WARN` spikes on validation failures (`400`), missing resources (`404`), duplicate conflicts (`409`), and failed logins (`401`).
- [ ] Ensure every error log and API error JSON response includes the **`correlationId`** (`X-Correlation-Id`) so support/engineers can trace a single request across logs and services.
- [ ] Verify internal stack traces are logged server-side (`ERROR`) and **never** returned in HTTP error payloads (`server.error.include-stacktrace=never`).

---

## 5. Resource Use Checklist
- [ ] Monitor JVM heap usage, non-heap/metaspace, GC pause time, and GC frequency.
- [ ] Monitor process/container CPU usage and throttling metrics.
- [ ] Monitor Tomcat worker thread saturation (`busy` vs `max`) and request queue depth.
- [ ] Monitor database connection pool utilization, wait time, and connection leaks (when a DB is attached).
- [ ] Monitor disk usage on nodes writing rolling logs, and configure `maxFileSize`, `maxHistory`, and `totalSizeCap` in Logback to avoid filling disk.
- [ ] Right-size container memory/CPU limits and test OOM/restart alerts.

---

## 6. Log Hygiene, Security & Operations Checklist
- [x] Use SLF4J API (`LoggerFactory.getLogger(...)`) — no `System.out.println` or `printStackTrace()`.
- [x] Choose meaningful log levels: `INFO` (startup, successful business events, request completion), `DEBUG` (detailed diagnostics, off in prod), `WARN` (validation errors, 4xx, bad correlation IDs, auth failures), `ERROR` (service failures/5xx with stack trace).
- [x] Include MDC `correlationId` on every log line and always `MDC.remove("correlationId")` in a `finally` block.
- [x] Validate incoming `X-Correlation-Id` against a strict allowlist regex to prevent CRLF / log forging.
- [x] Remove or redact passwords, bearer tokens, JWTs, API keys, and unnecessary PII (emails/phones masked).
- [x] Override `toString()` on request DTOs containing credentials or PII so accidental logging cannot leak secrets.
- [x] Restrict Actuator exposure to safe endpoints only (`health`, `info`, `metrics`); never expose `env`, `heapdump`, `configprops`, `beans`, or `shutdown` publicly.
- [ ] In production, ship structured JSON logs (e.g., Logstash encoder) to centralized storage (ELK / Loki / CloudWatch / Datadog) with RBAC and encryption at rest.
- [ ] Enforce log retention policies compliant with privacy/regulatory requirements (e.g., 30–90 days hot, archived if required).
- [ ] Protect Actuator endpoints behind internal network/mTLS/auth in production.
