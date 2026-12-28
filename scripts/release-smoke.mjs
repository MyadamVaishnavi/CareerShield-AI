import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import { mkdtemp, rm } from "node:fs/promises";
import os from "node:os";
import path from "node:path";
import { setTimeout as pause } from "node:timers/promises";

const jar = path.resolve(process.argv[2] ?? "target/careershield-ai-0.1.0-SNAPSHOT.jar");
const java = process.env.JAVA_HOME
    ? path.join(process.env.JAVA_HOME, "bin", process.platform === "win32" ? "java.exe" : "java")
    : "java";
const workDir = await mkdtemp(path.join(os.tmpdir(), "careershield-release-"));
const env = {
    ...process.env, PORT: "0", SPRING_PROFILES_ACTIVE: "prod",
    CAREERSHIELD_BIND_ADDRESS: "127.0.0.1", CAREERSHIELD_AI_ENABLED: "true",
    CAREERSHIELD_AI_DEPLOYMENT_APPROVED: "true", CAREERSHIELD_CHECKS_PER_MINUTE: "2"
};
const app = spawn(java, ["-jar", jar], { cwd: workDir, env, windowsHide: true });
const closed = new Promise(resolve => app.once("close", resolve));
let logs = "";
let startupError;
app.on("error", error => { startupError = error; });
app.stdout.on("data", data => { logs += data; });
app.stderr.on("data", data => { logs += data; });
const marker = "FICTIONAL_STAGE7_LOG_MARKER_721";

try {
    let origin;
    for (let attempt = 0; attempt < 225 && !origin; attempt++) {
        if (startupError) throw startupError;
        assert.equal(app.exitCode, null, "Application exited during startup.");
        const port = /Tomcat started on port (\d+)/.exec(logs)?.[1];
        if (port && logs.includes("Started CareerShieldApplication")) origin = "http://127.0.0.1:" + port;
        else await pause(200);
    }
    assert.ok(origin, "Production application startup timed out.");
    const get = endpoint => fetch(origin + endpoint, { signal: AbortSignal.timeout(5000) });
    const post = (endpoint, body, forwardedFor) => fetch(origin + endpoint, {
        method: "POST",
        headers: { "Content-Type": "application/json", "X-Forwarded-For": forwardedFor },
        body: JSON.stringify(body),
        signal: AbortSignal.timeout(5000)
    });
    const health = await get("/healthz");
    assert.equal(health.status, 200);
    assert.equal(await health.text(), "ok");
    assert.equal(health.headers.get("cache-control"), "no-store");
    const home = await get("/");
    assert.equal(home.status, 200);
    assert.ok(home.headers.get("content-security-policy")?.includes("frame-ancestors 'none'"));
    assert.match(await home.text(), /CareerShield AI/);
    assert.equal((await get("/actuator/env")).status, 404);
    const form = {
        messageText: marker + ". You must pay the interview fee before the interview.",
        employer: "Accenture", jobUrl: "https://fictional-recruitment.invalid/role"
    };
    const report = await post("/api/v1/checks", form, "192.0.2.11");
    assert.equal(report.status, 200);
    assert.equal(report.headers.get("cache-control"), "no-store");
    const result = await report.json();
    assert.ok(result.checks.some(check => check.indicators.some(item => item.ruleId === "PAY-001")));
    assert.ok(result.checks.some(check => check.check === "CONTACT" && check.state === "UNRESOLVED"));
    assert.ok(result.checks.some(check => check.check === "OPENING" && check.state === "UNRESOLVED"));
    const ai = await post("/api/v1/ai/previews", { messageText: marker }, "192.0.2.12");
    assert.equal(ai.status, 503);
    assert.match(await ai.text(), /AI_DISABLED/);
    const limited = await post("/api/v1/checks", form, "192.0.2.13");
    assert.equal(limited.status, 429);
    assert.equal(limited.headers.get("retry-after"), "60");
    assert.ok(!logs.includes(marker), "Fictional input appeared in application logs.");
    console.log("Production JAR smoke passed from a separate working directory. Health, landing, REST, privacy headers, disabled AI, unresolved evidence, and forwarded-header rate limit verified.");
} finally {
    if (app.pid && app.exitCode === null) app.kill();
    await closed;
    await rm(workDir, { recursive: true, force: true });
}
