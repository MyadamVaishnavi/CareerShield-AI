import assert from "node:assert/strict";
import { execFileSync, spawn } from "node:child_process";
import { createHash } from "node:crypto";
import fs from "node:fs/promises";
import os from "node:os";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { performance } from "node:perf_hooks";
import { setTimeout as pause } from "node:timers/promises";

const java = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME, "bin", process.platform === "win32" ? "java.exe" : "java") : "java";
const dataset = process.argv[2] ?? "evaluation/stage5-frozen-v1.tsv";
const envMarker = "STAGE5_FICTIONAL_ENV_MARKER_682";
const categories = ["fee", "paid-access", "claim", "sensitive", "url", "pressure"];
const ruleCategories = {
    "PAY-001": "fee", "PAY-002": "paid-access", "CLAIM-001": "claim",
    "DATA-001": "sensitive", "DATA-002": "sensitive", "URL-001": "url",
    "URL-002": "url", "URL-003": "url", "PRESS-001": "pressure"
};

export async function withLocalApp(limit, run) {
    let output = "";
    const started = performance.now();
    const app = spawn(java, ["-jar", "target/careershield-ai-0.1.0-SNAPSHOT.jar",
        "--server.address=127.0.0.1", "--server.port=0", "--careershield.ai.enabled=false",
        "--careershield.ai.deployment-approved=false", "--careershield.checks-per-minute=" + limit],
    {windowsHide: true, env: {...process.env, CAREERSHIELD_AI_OPENAI_API_KEY: envMarker}});
    const exited = new Promise((resolve) => app.once("exit", resolve));
    let startupError;
    app.on("error", (error) => { startupError = error; });
    app.stdout.on("data", (data) => { output += data; });
    app.stderr.on("data", (data) => { output += data; });
    try {
        while (performance.now() - started < 45_000) {
            if (startupError) throw startupError;
            if (app.exitCode !== null) throw new Error("Local application exited during startup.");
            const port = /Tomcat started on port (\d+)/.exec(output)?.[1];
            if (port && output.includes("Started CareerShieldApplication")) {
                return await run("http://127.0.0.1:" + port, Math.round(performance.now() - started), app.pid, () => output);
            }
            await pause(100);
        }
        throw new Error("Local application startup timed out.");
    } finally {
        if (app.pid && app.exitCode === null && app.signalCode === null) {
            app.kill();
            const timer = AbortSignal.timeout(5000);
            await Promise.race([exited, new Promise((_, reject) => {
                timer.addEventListener("abort", () => reject(new Error("Local application did not exit.")), {once: true});
            })]);
        }
    }
}

function post(origin, body, endpoint = "/api/v1/checks") {
    return fetch(origin + endpoint, {method: "POST", headers: {"Content-Type": "application/json"},
        body: JSON.stringify(body), signal: AbortSignal.timeout(5000)});
}

function confusion(rows, category) {
    const result = {tp: 0, tn: 0, fp: 0, fn: 0};
    for (const row of rows) {
        const positive = row.expected.includes(category);
        const detected = row.actual.includes(category);
        result[positive ? (detected ? "tp" : "fn") : (detected ? "fp" : "tn")]++;
    }
    const {tp, tn, fp, fn} = result;
    const ratio = (a, b) => b ? Math.round(a / b * 10000) / 100 : null;
    return {...result, precision: ratio(tp, tp + fp), recall: ratio(tp, tp + fn),
        f1: ratio(2 * tp, 2 * tp + fp + fn), falsePositiveRate: ratio(fp, fp + tn)};
}

export async function evaluate(origin, dataset, options = {}) {
    const scoredCategories = options.categories ?? categories;
    const scoredRules = options.rules ?? ruleCategories;
    const raw = await fs.readFile(dataset, "utf8");
    const canonical = raw.replaceAll("\r\n", "\n");
    const hash = createHash("sha256").update(canonical).digest("hex");
    const rows = [];
    for (const line of canonical.trimEnd().split("\n").slice(1)) {
        const [id, cohort, labels, employer, recruiterDomain, jobUrl, messageText] = line.split("\t");
        const response = await post(origin, {messageText, employer, recruiterDomain, jobUrl});
        assert.equal(response.status, 200, id);
        const body = await response.json();
        const rules = [...new Set(body.checks.flatMap(check => check.indicators.map(indicator => indicator.ruleId)))];
        assert.ok(rules.every(rule => Object.hasOwn(ruleCategories, rule)), id);
        const actual = [...new Set(rules.map(rule => scoredRules[rule]).filter(Boolean))].sort();
        const expected = labels === "-" ? [] : labels.split(",").sort();
        assert.ok(expected.every(category => scoredCategories.includes(category)), id);
        const falseReassurance = body.checks.some(check => check.state === "CONFIRMED_EVIDENCE")
            || !body.checks.some(check => check.check === "CONTACT" && check.state === "UNRESOLVED")
            || !body.checks.some(check => check.check === "OPENING" && check.state === "UNRESOLVED");
        rows.push({id, cohort, expected, actual, rules, falseReassurance});
    }
    assert.equal(new Set(rows.map(row => row.id)).size, rows.length);
    const byCategory = Object.fromEntries(scoredCategories.map(category => [category, confusion(rows, category)]));
    return {dataset: path.basename(dataset), canonicalSha256: hash, scenarios: rows.length, byCategory,
        explicitFee: confusion(rows.filter(row => row.cohort === "explicit-fee"), "fee"),
        feeFreeControl: confusion(rows.filter(row => row.cohort === "fee-free"), "fee"),
        falseReassurance: rows.filter(row => row.falseReassurance).length,
        exactLabelSets: rows.filter(row => JSON.stringify(row.expected) === JSON.stringify(row.actual)).length, rows};
}

function workingSetMiB(pid) {
    if (os.platform() !== "win32") return null;
    const bytes = execFileSync("powershell.exe", ["-NoProfile", "-Command", "(Get-Process -Id " + pid + ").WorkingSet64"],
        {encoding: "utf8", windowsHide: true}).trim();
    return Math.round(Number(bytes) / 1048576 * 10) / 10;
}

async function workload(origin, requests, concurrency) {
    const timings = [];
    const statuses = {};
    let nextRequest = 0;
    const started = performance.now();
    const sample = {source: "NAUKRI", employer: "Infosys", requisitionId: "INFSYS-EXTERNAL-100001",
        messageText: "The interview is scheduled. Pay INR 590 to attend the interview."};
    await Promise.all(Array.from({length: concurrency}, async () => {
        while (nextRequest++ < requests) {
            const start = performance.now();
            let status = "transport-error";
            try {
                const response = await post(origin, sample);
                await response.arrayBuffer();
                status = response.status;
            } catch {
                // Count transport failures in the workload rather than dropping them.
            }
            statuses[status] = (statuses[status] ?? 0) + 1;
            timings.push(performance.now() - start);
        }
    }));
    const wallMs = Math.round(performance.now() - started);
    timings.sort((a, b) => a - b);
    const percentile = (p) => Math.round(timings[Math.ceil(timings.length * p) - 1] * 100) / 100;
    return {requests, concurrency, statuses, wallMs, medianMs: percentile(0.50), p95Ms: percentile(0.95),
        p99Ms: percentile(0.99), errorRate: (requests - (statuses[200] ?? 0)) / requests};
}

async function functionalChecks(origin, output) {
    const results = {};
    const cases = [
        ["fictional offer", {employer: "Example Retail", messageText: "Employment is guaranteed. Upload your PAN card for the offer."}, 200, "CLAIM-001"],
        ["guided mixed evidence", {employer: "Amazon", requisitionId: "123", messageText: "Pay INR 420 for the interview."}, 200, "PAY-001"],
        ["unknown employer", {employer: "Fictional Example", messageText: "Join the meeting next week."}, 200, "UNSUPPORTED_EMPLOYER"],
        ["missing message", {requisitionId: "EX-99"}, 200, "MESSAGE_NOT_PROVIDED"],
        ["maximum message", {messageText: "Candidate discussion. ".repeat(500).slice(0, 8000)}, 200, "RULES_ONLY"],
        ["empty", {}, 400, "INVALID_INPUT"],
        ["over field limit", {messageText: "x".repeat(8001)}, 400, "INVALID_INPUT"],
        ["over request limit", {messageText: "x".repeat(33000)}, 413, "PAYLOAD_TOO_LARGE"],
        ["invalid hostname", {recruiterDomain: "bad host.example"}, 400, "INVALID_INPUT"],
        ["disabled preview", {messageText: "Pay INR 350."}, 503, "AI_DISABLED", "/api/v1/ai/previews"]
    ];
    for (const [name, body, status, token, endpoint] of cases) {
        const response = await post(origin, body, endpoint);
        assert.equal(response.status, status, name);
        assert.ok((await response.text()).includes(token), name);
        results[name] = {status, token};
    }
    const failed = await fetch(origin + "/api/v1/checks", {
        method: "POST", headers: {"Content-Type": "application/json"}, body: "{", signal: AbortSignal.timeout(5000)
    });
    assert.equal(failed.status, 400);
    assert.ok((await failed.text()).includes("MALFORMED_JSON"));
    const marker = "STAGE5_FICTIONAL_SECRET_8374";
    const result = await post(origin, {messageText: "Provide password: " + marker + " for your interview"});
    assert.equal(result.status, 200);
    assert.ok(!(await result.text()).includes(marker));
    assert.ok(!output().includes(marker));
    const environment = await fetch(origin + "/actuator/env", {signal: AbortSignal.timeout(5000)});
    assert.equal(environment.status, 404);
    assert.ok(!(await environment.text()).includes(envMarker) && !output().includes(envMarker));
    return {...results, invalidJson: 400, syntheticLogMarkerAbsent: true, environmentEndpoint: environment.status,
        syntheticEnvironmentMarkerAbsent: true};
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
    await legacyRun();
}

async function legacyRun() {
    const evaluation = await withLocalApp(5000, origin => evaluate(origin, dataset));
    await fs.mkdir("target/stage5", {recursive: true});
    await fs.writeFile("target/stage5/detection-results.json", JSON.stringify(evaluation, null, 2) + "\n");
    const evidence = await withLocalApp(5000, async (origin, startupMs, pid, output) => {
        const functional = await functionalChecks(origin, output);
        const idleMiB = workingSetMiB(pid);
        const warmup = await workload(origin, 12, 1);
        const sequential = await workload(origin, 60, 1);
        const concurrent = await workload(origin, 120, 8);
        return {functional, startupMs, idleMiB, postLoadMiB: workingSetMiB(pid), warmup, sequential, concurrent};
    });
    evidence.rateLimit = await withLocalApp(2, async (origin) => {
        const statuses = [];
        let retryAfter;
        for (let index = 0; index < 3; index++) {
            const response = await post(origin, {messageText: "The interview is on Friday."});
            statuses.push(response.status);
            if (index === 2) retryAfter = response.headers.get("retry-after");
            await response.arrayBuffer();
        }
        assert.deepEqual(statuses, [200, 200, 429]);
        assert.equal(retryAfter, "60");
        return {statuses, retryAfter};
    });
    await fs.writeFile("target/stage5/local-validation.json", JSON.stringify(evidence, null, 2) + "\n");
    console.log(JSON.stringify({detection: {...evaluation, rows: undefined}, ...evidence}, null, 2));
}
