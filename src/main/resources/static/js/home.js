"use strict";

const fictionalSamples = {
    package: {
        source: "LINKEDIN",
        employer: "Example Systems",
        message: "We posted a software developer opening for candidates with two years of experience. Join our WhatsApp channel. Purchase our premium package to access job openings at other companies."
    },
    fee: {
        source: "NAUKRI",
        employer: "Example Digital",
        requisition: "EX-204",
        message: "You have been shortlisted. Pay INR 899 to attend the interview. This is the required interview platform fee."
    },
    interview: {
        source: "EMAIL",
        employer: "Example Studio",
        domain: "example.org",
        url: "https://video.example.net/meeting",
        message: "Your interview will take place on a third-party video platform. There is no interview fee. Please reply by Friday to confirm your interview slot."
    },
    ambiguous: {
        source: "WHATSAPP",
        message: "We saw your profile and may have a role that fits. Please let us know if you are open to a conversation."
    }
};

document.querySelectorAll("[data-demo]").forEach((button) => {
    button.addEventListener("click", () => {
        const sample = fictionalSamples[button.dataset.demo];
        document.getElementById("source").value = sample.source;
        document.getElementById("messageText").value = sample.message;
        document.getElementById("messageText").dispatchEvent(new Event("input"));
        document.getElementById("employer").value = sample.employer ?? "";
        document.getElementById("recruiterDomain").value = sample.domain ?? "";
        document.getElementById("jobUrl").value = sample.url ?? "";
        document.getElementById("requisitionId").value = sample.requisition ?? "";
        document.getElementById("demo-announcement").textContent = "Fictional example loaded. Select Check evidence to see the report.";
        document.getElementById("messageText").focus();
    });
});

const messageField = document.getElementById("messageText");
const count = document.getElementById("message-limit");
const formatter = new Intl.NumberFormat("en");
function updateCount() {
    count.textContent = formatter.format(messageField.value.length) + " / " +
        formatter.format(messageField.maxLength) + " characters";
}
messageField.addEventListener("input", updateCount);
updateCount();

const checkForm = document.getElementById("check-form");
const submit = checkForm.querySelector("button[type=submit]");
const submitLabel = submit.querySelector(".button-label");
const submitStatus = document.getElementById("check-status");
const defaultLabel = submitLabel.textContent;
checkForm.addEventListener("submit", () => {
    submit.disabled = true;
    checkForm.setAttribute("aria-busy", "true");
    submitLabel.textContent = "Checking message…";
    submitStatus.textContent = "Checking recruitment information.";
});
window.addEventListener("pageshow", () => {
    submit.disabled = false;
    checkForm.removeAttribute("aria-busy");
    submitLabel.textContent = defaultLabel;
    submitStatus.textContent = "";
});

const evidenceLibrary = document.querySelector(".evidence-library");
document.querySelectorAll('.finding-links a[href^="#evidence-"]').forEach(link => {
    link.addEventListener("click", () => { evidenceLibrary.open = true; });
});

const error = document.getElementById("form-error");
if (error) {
    const field = document.getElementById(error.dataset.field);
    if (field) {
        field.setAttribute("aria-invalid", "true");
        const description = [field.getAttribute("aria-describedby"), error.id].filter(Boolean).join(" ");
        field.setAttribute("aria-describedby", description);
    }
    error.focus();
} else {
    document.getElementById("report")?.focus();
}
