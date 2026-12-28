import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";
import { createHash } from "node:crypto";
import fs from "node:fs/promises";
import path from "node:path";
import { evaluate, withLocalApp } from "./stage5-validate.mjs";

const approved = new Map([
    ["stage5-frozen-v1.tsv", "a498790"],
    ["stage5-frozen-v2.tsv", "7bb192c"],
    ["stage6-frozen-v3.tsv", "eb9e213"],
    ["stage7-frozen-v4.tsv", "7f4a560"],
    ["improvement02-frozen-v5.tsv", "32bc81d"]
]);
const application = "target/careershield-ai-0.1.0-SNAPSHOT.jar";
const versions = /<artifactId>careershield-ai<\/artifactId>\s*<version>([^<]+)/;
const version = versions.exec(await fs.readFile("pom.xml", "utf8"))?.[1];
assert.ok(version && version === "0.1.0-SNAPSHOT");
const jarSha256 = createHash("sha256").update(await fs.readFile(application)).digest("hex");
const files = process.argv.slice(2);
if (!files.length) files.push("stage6-frozen-v3.tsv", "stage7-frozen-v4.tsv");
const canonical = raw => raw.replaceAll("\r\n", "\n");

for (const file of files) {
    const frozenRef = approved.get(file);
    assert.ok(frozenRef, "Select an approved frozen dataset filename.");
    const datasetPath = path.posix.join("evaluation", file);
    const frozen = execFileSync("git", ["show", frozenRef + ":" + datasetPath], { encoding: "utf8" });
    assert.equal(canonical(await fs.readFile(datasetPath, "utf8")), canonical(frozen), "Frozen labels differ from Git.");
}
const output = await fs.mkdtemp(path.resolve("target", "evaluation-"));
const commit = execFileSync("git", ["rev-parse", "HEAD"], { encoding: "utf8" }).trim();

function criterion(name, tested, met) {
    return { name, status: tested ? (met ? "PASS" : "FAIL") : "NOT_ASSESSED" };
}

try {
    await withLocalApp(5000, async origin => {
        for (const file of files) {
            const improvement = file === "improvement02-frozen-v5.tsv";
            const result = await evaluate(origin, path.posix.join("evaluation", file), improvement ? {
                categories: ["fee", "paid-access", "pressure", "claim", "url", "credentials", "personal"],
                rules: {"PAY-001": "fee", "PAY-002": "paid-access", "PRESS-001": "pressure",
                    "CLAIM-001": "claim", "URL-003": "url", "DATA-001": "credentials", "DATA-002": "personal"}
            } : undefined);
            const combined = result.rows.filter(row => row.expected.some(category => ["claim", "sensitive"].includes(category)));
            const corroborated = combined.filter(row =>
                row.expected.filter(category => ["claim", "sensitive"].includes(category)).every(category => row.actual.includes(category)));
            const urls = result.rows.filter(row => row.expected.includes("url") && file === "stage6-frozen-v3.tsv");
            const groups = [
                criterion("Explicit-fee recall ≥90%", result.explicitFee.recall !== null, result.explicitFee.recall >= 90),
                criterion("Fee-free false positives ≤10%", result.feeFreeControl.falsePositiveRate !== null, result.feeFreeControl.falsePositiveRate <= 10),
                criterion("Zero defined false reassurance", true, result.falseReassurance === 0),
                criterion("Claim/sensitive group: at least 10 cases and ≥90% recall", combined.length >= 10, corroborated.length / combined.length >= .9),
                criterion("Hostname mismatch group: at least 10 cases and ≥90% recall", urls.length >= 10, urls.filter(row => row.actual.includes("url")).length / urls.length >= .9)
            ];
            if (improvement) {
                groups.splice(0, groups.length,
                    criterion("Zero defined false reassurance", true, result.falseReassurance === 0));
                for (const [category, stats] of Object.entries(result.byCategory)) {
                    const recallTarget = category === "pressure" ? 85 : 90;
                    groups.push(criterion(category + " recall ≥" + recallTarget + "% and FPR ≤10%",
                        stats.recall !== null && stats.falsePositiveRate !== null,
                        stats.recall >= recallTarget && stats.falsePositiveRate <= 10));
                }
            }
            const current = { ...result, evaluatedUtc: new Date().toISOString(), applicationVersion: version,
                gitHeadAtEvaluation: commit, jarSha256, frozenRef: approved.get(file), evaluationType: "frozen regression replay", gates: groups };
            const table = Object.entries(result.byCategory).map(([name, value]) =>
                "| " + [name, value.tp, value.fp, value.tn, value.fn, value.precision, value.recall,
                    value.f1, value.falsePositiveRate].map(item => item ?? "N/A").join(" | ") + " |");
            const rows = result.rows.map(row => "| " + [row.id, row.expected.join(", ") || "—",
                row.actual.join(", ") || "—"].join(" | ") + " |");
            const report = ["# " + file, "", current.evaluationType + " · " + current.evaluatedUtc,
                "Application " + version + " · " + commit, "Frozen ref " + current.frozenRef + " · SHA-256 " + result.canonicalSha256,
                "", "| Category | TP | FP | TN | FN | Precision % | Recall % | F1 % | FPR % |",
                "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |", ...table, "",
                ...groups.map(gate => "- **" + gate.status + "** " + gate.name), "",
                "| Case | Expected | Actual |", "| --- | --- | --- |", ...rows, ""].join("\n");
            await fs.writeFile(path.join(output, file + ".json"), JSON.stringify(current, null, 2) + "\n", { flag: "wx" });
            await fs.writeFile(path.join(output, file + ".md"), report, { flag: "wx" });
            console.log(file + ": " + result.exactLabelSets + "/" + result.scenarios + " exact label sets");
        }
    });
} finally {
    console.log("Evaluation reports: " + path.relative(process.cwd(), output));
}
