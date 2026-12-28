# CareerShield AI deployment guide

## Local release

Requires Java 17. Build with the Maven Wrapper and an accessible Maven repository, or use the verified executable JAR and its checksum from the release notes. Node 22+ and Edge are required only for the browser test.

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify
java -jar target/careershield-ai-0.1.0-SNAPSHOT.jar --spring.profiles.active=prod
```

Check `http://127.0.0.1:8080/` and `http://127.0.0.1:8080/healthz`. Health returns HTTP 200 and the literal `ok` when the MVC process is serving. It has no upstream dependencies and exposes no configuration. Press Ctrl+C for local shutdown. A deployment supervisor should send SIGTERM and allow at least 25 seconds before forced termination.

| Environment variable | Default with prod | Purpose |
| --- | --- | --- |
| SPRING_PROFILES_ACTIVE | Set to prod explicitly for JAR execution | Selects production configuration. Set by the Dockerfile. |
| PORT | 8080 | Listen port. |
| CAREERSHIELD_BIND_ADDRESS | 127.0.0.1 | Set to 0.0.0.0 inside a container with managed ingress. |
| CAREERSHIELD_CHECKS_PER_MINUTE | 10 | Per socket peer and per process. |
| JAVA_TOOL_OPTIONS | Unset | Optional operator JVM tuning. |

The profile configures graceful shutdown, secure cookies, generic errors, no access logs and no request-detail logging. The release uses guided employer evidence and disables hosted AI. Environment variables with the existing product flags are unnecessary. Keep operator configuration private and avoid environment dumps.

## Container preparation

```sh
docker build --tag careershield-ai:0.1.0-stage7 .
docker run --name careershield-local --rm --stop-timeout 30 --memory 512m -p 127.0.0.1:8080:8080 careershield-ai:0.1.0-stage7
```

Use a second terminal for the health check, fictional REST check and `docker stats --no-stream careershield-local`. Then run `docker stop --time 30 careershield-local`. The build verifies Maven tests and copies the executable JAR to a Java 17 JRE image based on Docker Official Eclipse Temurin. Runtime uses UID 10001, a 50% heap target, exec-form Java startup, and a loopback health probe. Base tags receive updates. Before publishing, record the resolved image digest, scan the built image, and measure memory at the chosen host ceiling. [Official image tags](https://hub.docker.com/_/eclipse-temurin/tags?name=17)

## Hosting assessment

These published limits are reference points. Confirm account eligibility, resource caps and logging controls in the selected plan before public use.

| Platform | Demonstration cost and resources | Runtime and constraints |
| --- | --- | --- |
| Render Free | $0/month, 512 MB and less than 1 CPU, 750 shared free instance hours/month. | Dockerfile deploy, managed TLS and onrender.com URL, environment variables in dashboard. Sleeps after 15 idle minutes, approximately one minute to wake. Review quotas and enforce available spending controls. Paid compute starts at $7/month. [Free limits](https://render.com/docs/free) · [Pricing](https://render.com/pricing) · [Docker](https://render.com/docs/docker) · [Logging](https://render.com/docs/logging) |
| Railway Free | $0/month with $5/month in metered container resource usage. Budget combines CPU, RAM and egress. | Docker deploy, generated HTTPS domain, service variables. Sleeps after approximately 5–10 idle minutes, no always-on service on Free. Documented limits are 0.5 GB RAM and 1 vCPU for one replica. [Public networking](https://docs.railway.com/networking/public-networking) Hobby starts at $5/month with $5 included. [Free plan](https://docs.railway.com/pricing/free-plan) · [Plan limits](https://docs.railway.com/pricing/plans) |
| Koyeb Free | $0 for one eligible service, 512 MB and 0.1 vCPU, 2 GB ephemeral SSD. | Docker or Java build, HTTPS app URL, service environment variables. Sleeps after one idle hour. Free locations are Frankfurt and Washington, D.C. Check card verification requirements and app log retention. [Instances](https://www.koyeb.com/docs/reference/instances) · [Billing](https://www.koyeb.com/docs/faqs/pricing) · [TLS](https://www.koyeb.com/docs/reference/edge-network) |

Recommend Render Free for a short, pre-warmed judging demo within its included allowances. Keep the verified local JAR available for offline judging and cold-start delays. A real-user launch needs separate operational verification and approval. No hosting account or resource is required for the local release. Docker was not installed in the verification environment. The container instructions are prepared and still require a build, run and shutdown check.

Render documents dashboard log collection and plan-dependent HTTP request logs. Railway captures deployment stdout and stderr as well as edge request metadata, with three days visible on Free. Koyeb combines application instance logs in a service stream. Review retention, location, access, and payload handling for the chosen account before real user use. [Render privacy](https://render.com/privacy) · [Railway logs](https://docs.railway.com/observability/logs) · [Koyeb logs](https://www.koyeb.com/docs/build-and-deploy/troubleshooting-tips)

## Public exposure checklist

- Enforce HTTPS with redirects at the edge and verify cookie attributes over HTTPS. Keep the origin reachable only through ingress where the host permits it.
- The app ignores forwarding headers and limits traffic by socket peer. A shared proxy may pool visitors into one app bucket. Before public launch, verify provider IP handling and spoof protection, measure legitimate concurrent use, and enforce per-visitor limits at a trusted ingress that overwrites forwarding headers. Leave forwarding disabled until the trust boundary is demonstrated.
- Limit request bodies at the ingress to 32 KiB. Preserve CSP and no-store headers. Avoid payload, query string, cookie and credential capture in proxy logs, tracing, crash dumps or telemetry. Use fictional markers to check host logs and verify retention and access controls.
- Keep the baseline independent of remote integrations. Reviewed source links are for manual navigation. User-submitted URLs cannot select outbound destinations. Recheck that the public health endpoint returns only `ok` and management endpoints are absent.
- Keep the default settings and test with fictional data through the actual ingress before inviting users. Review JVM and container advisories, confirm privacy obligations and retention, and exercise restart and rollback. Docker and hosted verification require the corresponding environments.

## Troubleshooting and rollback

Port in use: set PORT to an unused port and update the health URL. Health fails: confirm listener address and port, startup logs, and JVM memory at the host limit. Slow first response: check provider sleep state. HTTP 429 for multiple visitors: check shared peer rate limits and ingress policy. For rollback, stop routing to the new build, restore the prior known-good artifact or recorded image digest and its configuration, and recheck health and one fictional report before restoring traffic. No database migration is involved.
