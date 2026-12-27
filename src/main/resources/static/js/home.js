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

document.getElementById("report")?.focus();
