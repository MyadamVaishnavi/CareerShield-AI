import fs from "node:fs";
import path from "node:path";
import os from "node:os";
import { execFileSync, spawn } from "node:child_process";
import assert from "node:assert/strict";
import { setTimeout as pause } from "node:timers/promises";

const root = process.cwd();
const proof = path.join(root, "target", "browser-evidence");
fs.mkdirSync(proof, { recursive: true });
const java = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME, "bin", "java.exe") : "java";
const edgePath = process.env.CAREERSHIELD_EDGE_PATH ?? "C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe";
const app = spawn(java, ["-jar", "target/careershield-ai-0.1.0-SNAPSHOT.jar", "--server.address=127.0.0.1",
    "--server.port=0", "--careershield.checks-per-minute=40"], { windowsHide: true });
let appLog = "";
app.stdout.on("data", data => appLog += data);
app.stderr.on("data", data => appLog += data);
let edge;
let profile;
let browserIdentity;
let startupError;
app.on("error", error => { startupError = error; });
let socket;
let stage = "application readiness";
try {
    async function until(action, label) {
        for (let attempt = 0; attempt < 160; attempt++) {
            if (startupError) throw startupError;
            if (app.exitCode !== null) throw new Error("Application exited before the browser check completed.");
            const result = await action();
            if (result) return result;
            await pause(200);
        }
        throw new Error("Timed out: " + label);
    }
    const port = await until(() => appLog.match(/Tomcat started on port (\d+)/)?.[1], "Spring Boot startup");
    const origin = "http://127.0.0.1:" + port;
    await until(async () => {
        try {
            const response = await fetch(origin + "/healthz", { signal: AbortSignal.timeout(1500) });
            return response.ok && await response.text() === "ok";
        } catch {
            return false;
        }
    }, "application HTTP readiness");
    stage = "Edge startup and DevTools connection";
    profile = fs.mkdtempSync(path.join(fs.realpathSync(os.tmpdir()), "careershield-edge-"));
    edge = spawn(edgePath, ["--headless=new", "--disable-gpu", "--disable-background-networking", "--no-first-run",
        "--remote-debugging-port=0", "--user-data-dir=" + profile, "about:blank"], { windowsHide: true, stdio: "ignore" });
    edge.on("error", error => { startupError = error; });
    browserIdentity = await until(() => {
        return readBrowserIdentity(profile);
    }, "Edge DevTools");
    const pages = await (await fetch(browserIdentity.origin + "/json/list", { signal: AbortSignal.timeout(3000) })).json();
    socket = await openSocket(pages.find(tab => tab.type === "page").webSocketDebuggerUrl);
    const pending = new Map(), pageRequests = [], submittedForms = [];
    let id = 0;
    socket.addEventListener("message", ({ data }) => {
        const message = JSON.parse(data);
        if (message.method === "Network.requestWillBeSent") {
            const request = message.params.request;
            pageRequests.push(request.url);
            if (request.method === "POST" && request.url === origin + "/checks") submittedForms.push(request);
        }
        const request = pending.get(message.id);
        if (request) {
            pending.delete(message.id);
            if (message.error) request.reject(new Error(JSON.stringify(message.error)));
            else request.resolve(message.result);
        }
    });
    function send(method, params) {
        return new Promise((resolve, reject) => {
            const commandId = ++id;
            const timer = setTimeout(() => {
                pending.delete(commandId);
                reject(new Error("DevTools command timed out: " + method));
            }, 15000);
            pending.set(commandId, {
                resolve(value) { clearTimeout(timer); resolve(value); },
                reject(error) { clearTimeout(timer); reject(error); }
            });
            socket.send(JSON.stringify({ id: commandId, method, params }));
        });
    }
    async function evalPage(expression) {
        const answer = await send("Runtime.evaluate", { expression, returnByValue: true });
        if (answer.exceptionDetails) throw new Error(JSON.stringify(answer.exceptionDetails));
        return answer.result.value;
    }
    async function screenshot(name, fullPage) {
        await evalPage("window.scrollTo(0, 0)");
        const viewport = await send("Page.getLayoutMetrics");
        const clip = fullPage ? { x: 0, y: 0, width: viewport.cssContentSize.width, height: viewport.cssContentSize.height, scale: 1 } : undefined;
        const shot = await send("Page.captureScreenshot", { format: "png", captureBeyondViewport: fullPage, clip });
        fs.writeFileSync(path.join(proof, name), Buffer.from(shot.data, "base64"));
    }
    stage = "DevTools page, fictional scenarios, and browser assertions";
    await send("Page.enable");
    await send("Network.enable");
    async function setViewport(width, height, mobile) {
        await send("Emulation.setDeviceMetricsOverride", { width, height, deviceScaleFactor: 1, mobile });
    }
    async function simulate(name, source, finding) {
        await send("Page.navigate", { url: origin + "/" });
        await until(() => evalPage("document.readyState === 'complete' && !!document.querySelector('[data-demo=" + name + "]') && !document.querySelector('#report')"), "landing for " + name);
        await evalPage("document.querySelector('[data-demo=" + name + "]').click()");
        assert.equal(await evalPage("document.querySelector('#source').value"), source);
        assert.ok(await evalPage("document.querySelector('#messageText').value.length > 0"));
        await evalPage("document.querySelector('button[type=submit]').click()");
        await until(() => evalPage("document.readyState === 'complete' && !!document.querySelector('#report')"), "report for " + name);
        const report = await evalPage("document.querySelector('#report').innerText");
        assert.ok(report.includes("Unresolved information") && report.includes("Confirmed evidence"));
        if (finding) assert.ok(report.includes(finding), report);
        else assert.ok(report.includes("No suspicious indicators"), report);
        console.log(name + ": " + (finding ?? "no rule indicator") + ", opening and recruiter unresolved");
    }
    await setViewport(1280, 900, false);
    const expectedRules = {fee:"PAY-001", "paid-access":"PAY-002", pressure:"PRESS-001", url:"URL-003",
        credentials:"DATA-001", personal:"DATA-002", claim:"CLAIM-001"};
    const cases = fs.readFileSync("src/test/resources/manual-uat-02.tsv","utf8").trimEnd().split(/\r?\n/).slice(1);

    for (const row of cases) {
        const [id, labels, source, employer, jobUrl, messageText] = row.split("\t");
        const fields = {source, employer, jobUrl, messageText};
        const expected = labels ? labels.split(",").map(label => expectedRules[label]).sort() : [];
        const result = await fetch(origin + "/api/v1/checks", {method:"POST", headers:{"Content-Type":"application/json"},
            body:JSON.stringify(fields), signal: AbortSignal.timeout(5000)});
        assert.equal(result.status,200);
        const report = await result.json();
        const findings = report.checks.flatMap(check => check.indicators.map(f => ({
            id: f.ruleId, severity: f.severity, explanation: f.explanation,
            evidence: [...new Set(f.evidence.map(e => e.text))], action: f.nextAction
        })));
        assert.ok(report.checks.filter(check => ["OPENING","CONTACT"].includes(check.check)).every(check => check.state === "UNRESOLVED"));
        await send("Page.navigate",{url:origin+"/"});
        await until(()=>evalPage("document.readyState==='complete' && !!document.querySelector('#messageText') && !document.querySelector('#report')"),"UAT landing");
        await evalPage(`(() => {
            for(const [id,value] of Object.entries(${JSON.stringify(fields)})) document.getElementById(id).value=value;
            document.querySelector('button[type=submit]').click();
        })()`);
        await until(()=>evalPage("document.readyState==='complete' && !!document.querySelector('#report')"),"UAT report");
        const posted = new URLSearchParams(submittedForms.at(-1).postData);
        for (const [name, value] of Object.entries(fields)) assert.equal(posted.get(name), value, name);
        const browser = await evalPage(`Array.from(document.querySelectorAll('#report .finding'), card => {
            const id = card.querySelector('.rule-code').textContent;
            return {
                id,
                severity: card.querySelector('.severity').textContent,
                explanation: card.querySelector('h3').textContent,
                evidence: [...card.querySelectorAll('a[href^="#evidence-"]')].map(link =>
                    document.querySelector(link.hash + ' blockquote').textContent),
                action: document.querySelector('#action-' + id + ' span:last-child').textContent
            };
        })`);
        const byId = (a, b) => a.id.localeCompare(b.id);
        assert.deepEqual([...browser].sort(byId), [...findings].sort(byId), id);
        assert.deepEqual(browser.map(f => f.id).sort(), expected, id);
        const severity = { HIGH: 0, MEDIUM: 1, LOW: 2 };
        assert.deepEqual(browser.map(f => severity[f.severity]), browser.map(f => severity[f.severity]).sort(), id);
        for (const level of ["HIGH", "MEDIUM"]) {
            const count = await evalPage(`Number(document.querySelector('.severity-counts .${level.toLowerCase()} span').textContent)`);
            assert.equal(count, findings.filter(f => f.severity === level).length, id);
        }
        const reportText = await evalPage("document.querySelector('#report').innerText");
        for (const check of report.checks.filter(c => c.state === "UNRESOLVED")) assert.ok(reportText.includes(check.message));
        assert.equal(reportText.includes("No suspicious indicators were detected"), id === "010", id);
        if (id === "008") {
            assert.equal(await evalPage("document.querySelectorAll('.evidence-library blockquote').length"), 1);
            await evalPage(`(() => {
                document.querySelector('.evidence-library').open = false;
                document.querySelector('.finding-links a[href^="#evidence-"]').click();
            })()`);
            assert.equal(await evalPage("document.querySelector('.evidence-library').open"), true);
        }
        await screenshot("manual-uat-02-" + id + ".png",true);
        console.log(id + " exact submitted fields, REST/browser evidence, actions and severity matched: " + expected);
    }
    await setViewport(1920, 1080, false);
    await simulate("package", "LINKEDIN", "PAY-002");
    await screenshot("ui-desktop.png", true);
    await simulate("interview", "EMAIL", null);
    await simulate("ambiguous", "WHATSAPP", null);
    await setViewport(360, 800, true);
    await simulate("fee", "NAUKRI", "PAY-001");
    const size = await evalPage("({width: document.documentElement.clientWidth, scroll: document.documentElement.scrollWidth})");
    assert.deepEqual(size, { width: 360, scroll: 360 });
    await screenshot("ui-mobile.png", true);
    await setViewport(1280, 900, false);
    const exact = fs.readFileSync("src/test/resources/manual-uat-01.txt", "utf8").trimEnd();
    const noIndicators = "No suspicious indicators were detected by the supported rules.";
    const notAssessed = "No recruitment message was assessed. Paste the recruitment message to check for suspicious indicators.";
    const manualCases = [
        { fields: { messageText: exact, employer: "Accenture" }, proof: "manual-uat-01-indicators.png", risk: true },
        { fields: { messageText: exact }, risk: true },
        { fields: { employer: "Accenture" }, proof: "manual-uat-01-not-assessed.png" },
        { fields: { jobUrl: "https://example.org/careers" } },
        { fields: { requisitionId: "EX-123" } },
        { fields: { employer: "Accenture", messageText: "  \t  " } },
        { fields: { messageText: "There is no fee for this interview." }, assessed: true, proof: "manual-uat-01-no-indicators.png" },
        { fields: { messageText: "Please submit your application by Friday at 5 PM." }, assessed: true }
    ];
    for (const {fields, proof, risk, assessed} of manualCases) {
        await send("Page.navigate", { url: origin + "/" });
        await until(() => evalPage("document.readyState === 'complete' && !!document.querySelector('#messageText') && !document.querySelector('#report')"), "manual case landing");
        await evalPage(`(() => {
            const fields = ${JSON.stringify({source: "NAUKRI", ...fields})};
            for (const [id, value] of Object.entries(fields)) document.getElementById(id).value = value;
            document.querySelector('button[type=submit]').click();
        })()`);
        await until(() => evalPage("document.readyState === 'complete' && !!document.querySelector('#report')"), "manual case report");
        const report = await evalPage("document.querySelector('#report').innerText");
        assert.ok(report.includes("Recruiter authorization has not been corroborated"), report);
        assert.equal(report.includes(noIndicators), Boolean(assessed), report);
        assert.equal(report.includes(notAssessed), !assessed && !risk, report);
        if (risk) {
            for (const expected of ["PAY-001", "DATA-002", "PRESS-001", "Aadhaar", "bank account details",
                fields.employer ? "CareerShield has not confirmed this opening" : "The opening has not been checked"]) {
                assert.ok(report.includes(expected), report);
            }
            assert.ok(await evalPage(`Array.from(document.querySelectorAll(".finding"))
                .filter(item => item.innerText.includes("PRESS-001"))
                .flatMap(item => [...item.querySelectorAll('a[href^="#evidence-"]')])
                .some(link => document.querySelector(link.hash).innerText.includes("today"))`));
        }
        if (proof) await screenshot(proof, true);
    }
    console.log("Manual UAT: exact message with and without employer, metadata-only controls, fee-free interview and ordinary deadline passed.");
    assert.ok(pageRequests.every(url => url.startsWith(origin + "/") || url === "about:blank" || url.startsWith("data:image/")), pageRequests.join("\n"));
    const widths = [360, 390, 768, 1024, 1280, 1440, 1920];
    async function assertLayout(width) {
        await setViewport(width, 900, width < 621);
        const metrics = await evalPage(`({
            width: document.documentElement.clientWidth, scroll: document.documentElement.scrollWidth,
            clipped: [...document.querySelectorAll('.panel, .finding, blockquote')]
                .filter(node => node.scrollWidth > node.clientWidth + 1).length
        })`);
        assert.equal(metrics.width, metrics.scroll, width.toString());
        assert.equal(metrics.clipped, 0, width.toString());
    }
    for (const width of widths) {
        await assertLayout(width);
        if (width === 768) await screenshot("ui-tablet.png", true);
    }
    await send("Page.navigate", { url: origin + "/" });
    await until(() => evalPage("document.readyState === 'complete' && !!document.querySelector('#messageText') && !document.querySelector('#report')"), "accessibility check page");
    assert.equal(await evalPage("Array.from(document.querySelectorAll('input, textarea, select')).every(field => field.labels.length > 0)"), true);
    for (const width of widths) {
        await assertLayout(width);
        if ([360, 768, 1280].includes(width)) await screenshot("landing-" + width + ".png", true);
    }
    await setViewport(1280, 900, false);
    console.log("Landing and reports fit at " + widths.join(", ") + " px without horizontal overflow or clipped panels.");
    for (const selector of [".skip-link", ".brand", 'nav a[href="#check-heading"]', 'nav a[href="#fictional-examples"]', "#source"]) {
        await send("Input.dispatchKeyEvent", {type: "keyDown", key: "Tab", code: "Tab", windowsVirtualKeyCode: 9});
        await send("Input.dispatchKeyEvent", {type: "keyUp", key: "Tab", code: "Tab", windowsVirtualKeyCode: 9});
        assert.equal(await evalPage(`document.activeElement.matches(${JSON.stringify(selector + ":focus-visible")})`), true, selector);
    }
    assert.equal(await evalPage("document.querySelectorAll('h1').length"), 1);
    await send("Emulation.setEmulatedMedia", {features:[{name:"prefers-reduced-motion", value:"reduce"}]});
    assert.equal(await evalPage("getComputedStyle(document.querySelector('.check-button')).transitionDuration"), "0s");
    await send("Emulation.setEmulatedMedia", {features:[]});
    const colors = await evalPage(
        "['.intro p', '.check-button', '.masthead-link'].map(selector => {" +
        " const item = document.querySelector(selector); const foreground = getComputedStyle(item).color;" +
        " for (let node = item; node; node = node.parentElement) {" +
        "   const background = getComputedStyle(node).backgroundColor;" +
        "   if (!background.endsWith(', 0)')) return [foreground, background];" +
        " } return [foreground, 'rgb(255, 255, 255)'];" +
        "})");
    function luminance(color) {
        const channels = color.match(/\d+(?:\.\d+)?/g).slice(0, 3).map(value => Number(value) / 255)
            .map(value => value <= 0.04045 ? value / 12.92 : ((value + 0.055) / 1.055) ** 2.4);
        return channels[0] * 0.2126 + channels[1] * 0.7152 + channels[2] * 0.0722;
    }
    const contrast = colors.map(([foreground, background]) => {
        const first = luminance(foreground), second = luminance(background);
        return (Math.max(first, second) + 0.05) / (Math.min(first, second) + 0.05);
    });
    assert.ok(contrast.every(ratio => ratio >= 4.5), contrast);
    await evalPage("document.querySelector('button[type=submit]').click()");
    await until(() => evalPage("document.readyState === 'complete' && !!document.querySelector('[role=alert]')"), "blank-form validation");
    assert.ok((await evalPage("document.querySelector('[role=alert]').textContent")).includes("Enter a recruitment message"));
    assert.equal(await evalPage("document.querySelector('#ai-send') === null"), true);
    console.log("Form labels and keyboard focus checked. Contrast ratios (intro, submit, header link): " +
        contrast.map(ratio => ratio.toFixed(2)).join(", ") + ". Empty form displays an error.");
    const marker = "FICTIONAL_BROWSER_LOG_PROBE";
    const reply = await fetch(origin + "/api/v1/checks", { method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ messageText: "Share your password: " + marker + " for the interview." }) });
    assert.equal(reply.status, 200);
    assert.ok(!(await reply.text()).includes(marker));
    assert.ok(!appLog.includes(marker));
    console.log("Headless Edge: 360 px viewport, no horizontal overflow. Page requests stayed local.");
    console.log("Real HTTP JSON check: 200; fictional sensitive marker absent from response and captured application output.");
    console.log("Saved target/browser-evidence/ui-desktop.png and ui-mobile.png");
} catch (error) {
    console.error("Browser smoke stopped during " + stage + ".");
    throw error;
} finally {
    socket?.close();
    try {
        // Edge can relaunch under a new PID. Close the instance identified by this run's profile.
        const identity = browserIdentity ?? (profile && readBrowserIdentity(profile));
        if (identity) {
            try {
                await closeBrowser(identity);
            } catch (error) {
                console.warn("Graceful DevTools shutdown failed: " + error.message);
            }
        } else if (edge?.pid && edge.exitCode === null && edge.signalCode === null) {
            edge.kill();
        }
    } finally {
        if (app.pid && app.exitCode === null && app.signalCode === null) app.kill();
        if (profile) {
            await removeProfile(profile);
            console.log("Removed the temporary Edge profile.");
        }
    }
}

function readBrowserIdentity(profileDirectory) {
    const file = path.join(profileDirectory, "DevToolsActivePort");
    if (!fs.existsSync(file)) return null;
    const [port, browserPath] = fs.readFileSync(file, "utf8").trim().split(/\r?\n/);
    if (!/^\d{1,5}$/.test(port) || !/^\/devtools\/browser\/[\w-]+$/.test(browserPath)) return null;
    return { origin: "http://127.0.0.1:" + port, socketUrl: "ws://127.0.0.1:" + port + browserPath };
}

async function closeBrowser(identity) {
    let version;
    try {
        const response = await fetch(identity.origin + "/json/version", { signal: AbortSignal.timeout(2000) });
        version = await response.json();
    } catch {
        return; // The owned browser may have exited before cleanup.
    }
    if (version.webSocketDebuggerUrl !== identity.socketUrl) {
        throw new Error("DevTools no longer identifies the temporary test browser.");
    }
    const browser = await openSocket(identity.socketUrl);
    try {
        const closed = new Promise((resolve, reject) => {
            const timer = setTimeout(() => reject(new Error("Test browser did not close in time.")), 5000);
            browser.addEventListener("close", () => { clearTimeout(timer); resolve(); }, { once: true });
        });
        browser.send(JSON.stringify({ id: 1, method: "Browser.close" }));
        await closed;
    } finally {
        browser.close();
    }
}

async function openSocket(url) {
    const connection = new WebSocket(url);
    try {
        await new Promise((resolve, reject) => {
            const timer = setTimeout(() => reject(new Error("Timed out connecting to the test browser.")), 3000);
            connection.addEventListener("open", () => { clearTimeout(timer); resolve(); }, { once: true });
            connection.addEventListener("error", () => { clearTimeout(timer); reject(new Error("Could not reach the test browser.")); }, { once: true });
        });
        return connection;
    } catch (error) {
        connection.close();
        throw error;
    }
}

async function removeProfile(profileDirectory) {
    const temp = fs.realpathSync(os.tmpdir());
    const resolved = fs.realpathSync(profileDirectory);
    if (path.dirname(resolved) !== temp || !path.basename(resolved).startsWith("careershield-edge-")
            || fs.lstatSync(profileDirectory).isSymbolicLink()) {
        throw new Error("Refusing to remove a directory outside the owned Edge test profile.");
    }
    try {
        await fs.promises.rm(resolved, { recursive: true, force: true });
    } catch (error) {
        if (process.platform !== "win32" || !["EBUSY", "EPERM", "ENOTEMPTY"].includes(error.code)) throw error;
        const cleanup = execFileSync("pwsh", [
            "-NoProfile", "-NonInteractive", "-File", "scripts/close-test-edge.ps1", "-Profile", profileDirectory
        ], { timeout: 15000, windowsHide: true, encoding: "utf8" });
        console.log(cleanup.trim());
        await fs.promises.rm(resolved, { recursive: true, force: true, maxRetries: 6, retryDelay: 250 });
    }
    if (fs.existsSync(resolved)) throw new Error("The temporary Edge profile was not removed.");
}
