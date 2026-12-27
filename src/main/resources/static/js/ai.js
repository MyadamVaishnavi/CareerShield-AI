"use strict";

const aiPanel = document.getElementById("ai-workflow");
const messageField = document.getElementById("messageText");
const consentPanel = document.getElementById("ai-consent-panel");
const consentChoice = document.getElementById("ai-consent");
const sendButton = document.getElementById("ai-send");
const exactText = document.getElementById("ai-excerpt");
const recipient = document.getElementById("ai-recipient");
const statusText = document.getElementById("ai-status");
const findingsList = document.getElementById("ai-findings");
let preview = null;
let revision = 0;

function clearPreview() {
    revision++;
    preview = null;
    consentChoice.checked = false;
    sendButton.disabled = true;
    consentPanel.hidden = true;
    exactText.textContent = "";
    recipient.textContent = "";
    findingsList.replaceChildren();
    statusText.textContent = "";
}

async function callAi(url, body, csrf) {
    const headers = {"Content-Type": "application/json"};
    if (csrf) headers["X-CareerShield-CSRF"] = csrf;
    const response = await fetch(url, {method: "POST", credentials: "same-origin", headers, body: JSON.stringify(body)});
    const data = await response.json();
    if (!response.ok) throw new Error(data.detail || "The AI workflow is temporarily unavailable.");
    return data;
}

messageField.addEventListener("input", clearPreview);
document.getElementById("ai-cancel").addEventListener("click", clearPreview);
consentChoice.addEventListener("change", () => {
    sendButton.disabled = !preview || !consentChoice.checked;
});

document.getElementById("ai-preview").addEventListener("click", async () => {
    clearPreview();
    const generation = revision;
    statusText.textContent = "Preparing the local preview.";
    try {
        const result = await callAi(aiPanel.dataset.previewUrl, {messageText: messageField.value});
        if (generation !== revision) return;
        preview = result;
        exactText.textContent = result.modelPayload.excerpt;
        recipient.textContent = result.recipient + " retention information: " + result.retentionNotice;
        consentPanel.hidden = false;
        statusText.textContent = "Nothing has been sent. Review the preview before consenting.";
    } catch (error) {
        if (generation === revision) statusText.textContent = error.message;
    }
});

sendButton.addEventListener("click", async () => {
    if (!preview || !consentChoice.checked) return;
    const approved = preview;
    clearPreview();
    const generation = revision;
    statusText.textContent = "Requesting supplemental excerpts.";
    try {
        const result = await callAi(aiPanel.dataset.extractUrl, {
            previewId: approved.previewId, consent: true, modelPayload: approved.modelPayload
        }, approved.csrfToken);
        if (generation !== revision) return;
        statusText.textContent = result.message;
        result.supplementalFindings.forEach((claim) => {
            const item = document.createElement("li");
            item.textContent = claim.kind.toLowerCase().replaceAll("_", " ") + ": " + claim.quote;
            findingsList.append(item);
        });
    } catch (error) {
        if (generation === revision) statusText.textContent = error.message;
    }
});
