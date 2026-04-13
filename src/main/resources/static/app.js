const decisionTypes = ["CAREER", "HEALTH", "SOCIAL", "FINANCE", "EDUCATION", "RELATIONSHIP", "OTHER"];
const moodTypes = ["HAPPY", "STRESSED", "NEUTRAL", "ANXIOUS", "CONFIDENT", "TIRED", "EXCITED"];

const state = {
    mode: "login",
    token: localStorage.getItem("decisionTrackerToken"),
    username: localStorage.getItem("decisionTrackerUsername"),
    decisions: []
};

const authForm = document.getElementById("auth-form");
const authSubtitle = document.getElementById("auth-subtitle");
const authToggle = document.getElementById("auth-toggle");
const authSubmit = document.getElementById("auth-submit");
const emailField = document.getElementById("email-field");
const appShell = document.getElementById("app-shell");
const heroPanel = document.querySelector(".hero-panel");
const currentUser = document.getElementById("current-user");
const welcomeTitle = document.getElementById("welcome-title");
const toast = document.getElementById("toast");

document.getElementById("decision-confidence").addEventListener("input", (event) => {
    document.getElementById("decision-confidence-value").textContent = event.target.value;
});

document.getElementById("outcome-satisfaction").addEventListener("input", (event) => {
    document.getElementById("outcome-satisfaction-value").textContent = event.target.value;
});

authToggle.addEventListener("click", toggleAuthMode);
authForm.addEventListener("submit", handleAuthSubmit);
document.getElementById("logout-button").addEventListener("click", logout);
document.getElementById("decision-form").addEventListener("submit", saveDecision);
document.getElementById("decision-reset").addEventListener("click", resetDecisionForm);
document.getElementById("outcome-form").addEventListener("submit", saveOutcome);
document.getElementById("refresh-dashboard").addEventListener("click", loadDashboard);

populateSelect("decision-type", decisionTypes);
populateSelect("decision-mood", moodTypes);
initialize();

function initialize() {
    syncAuthMode();
    if (state.token) {
        enterApp();
        loadDashboard();
    }
}

function populateSelect(elementId, values) {
    const select = document.getElementById(elementId);
    select.innerHTML = "";
    values.forEach((value) => {
        const option = document.createElement("option");
        option.value = value;
        option.textContent = humanize(value);
        select.appendChild(option);
    });
}

function toggleAuthMode() {
    state.mode = state.mode === "login" ? "register" : "login";
    syncAuthMode();
}

function syncAuthMode() {
    const isRegister = state.mode === "register";
    emailField.classList.toggle("hidden", !isRegister);
    authSubtitle.textContent = isRegister
        ? "Create your account to start logging decisions."
        : "Sign in to continue tracking your decisions.";
    authSubmit.textContent = isRegister ? "Create Account" : "Sign In";
    authToggle.textContent = isRegister ? "Already have an account? Sign In" : "Need an account? Register";
    document.getElementById("auth-email").required = isRegister;
}

async function handleAuthSubmit(event) {
    event.preventDefault();
    const payload = {
        username: document.getElementById("auth-username").value.trim(),
        password: document.getElementById("auth-password").value
    };

    const endpoint = state.mode === "register" ? "/api/auth/register" : "/api/auth/login";
    if (state.mode === "register") {
        payload.email = document.getElementById("auth-email").value.trim();
    }

    try {
        const response = await fetch(endpoint, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await parseResponse(response);
        state.token = data.token;
        state.username = data.username;
        localStorage.setItem("decisionTrackerToken", state.token);
        localStorage.setItem("decisionTrackerUsername", state.username);
        showToast(state.mode === "register" ? "Account created. You are now signed in." : "Signed in successfully.");
        enterApp();
        await loadDashboard();
    } catch (error) {
        showToast(error.message, true);
    }
}

function enterApp() {
    appShell.classList.remove("hidden");
    heroPanel.classList.add("hidden");
    currentUser.textContent = state.username || "Authenticated";
    welcomeTitle.textContent = `Welcome back, ${state.username || "there"}`;
}

function logout() {
    state.token = null;
    state.username = null;
    state.decisions = [];
    localStorage.removeItem("decisionTrackerToken");
    localStorage.removeItem("decisionTrackerUsername");
    appShell.classList.add("hidden");
    heroPanel.classList.remove("hidden");
    resetDecisionForm();
    document.getElementById("decision-list").innerHTML = "";
    document.getElementById("decision-type-breakdown").innerHTML = "";
    document.getElementById("mood-patterns").innerHTML = "";
    populateOutcomeChoices([]);
    showToast("You have been logged out.");
}

async function loadDashboard() {
    try {
        const [decisions, summary, patterns] = await Promise.all([
            api("/api/decisions"),
            api("/api/analytics/summary"),
            api("/api/analytics/patterns")
        ]);

        state.decisions = decisions;
        renderDecisions(decisions);
        populateOutcomeChoices(decisions);
        renderSummary(summary);
        renderPatterns(patterns);
    } catch (error) {
        showToast(error.message, true);
    }
}

async function saveDecision(event) {
    event.preventDefault();
    const decisionId = document.getElementById("decision-id").value;
    const payload = {
        title: document.getElementById("decision-title").value.trim(),
        description: document.getElementById("decision-description").value.trim(),
        decisionType: document.getElementById("decision-type").value,
        expectedOutcome: document.getElementById("decision-expected-outcome").value.trim(),
        confidenceScore: Number(document.getElementById("decision-confidence").value),
        mood: document.getElementById("decision-mood").value
    };

    try {
        await api(decisionId ? `/api/decisions/${decisionId}` : "/api/decisions", decisionId ? "PUT" : "POST", payload);
        showToast(decisionId ? "Decision updated." : "Decision created.");
        resetDecisionForm();
        await loadDashboard();
    } catch (error) {
        showToast(error.message, true);
    }
}

async function saveOutcome(event) {
    event.preventDefault();
    const payload = {
        decisionId: Number(document.getElementById("outcome-decision-id").value),
        actualOutcome: document.getElementById("outcome-actual").value.trim(),
        satisfactionScore: Number(document.getElementById("outcome-satisfaction").value),
        notes: document.getElementById("outcome-notes").value.trim()
    };

    try {
        await api("/api/outcomes", "POST", payload);
        document.getElementById("outcome-form").reset();
        document.getElementById("outcome-satisfaction").value = "60";
        document.getElementById("outcome-satisfaction-value").textContent = "60";
        showToast("Outcome captured.");
        await loadDashboard();
    } catch (error) {
        showToast(error.message, true);
    }
}

function renderDecisions(decisions) {
    const list = document.getElementById("decision-list");
    if (!decisions.length) {
        list.innerHTML = `<div class="analytics-card"><h4>No decisions yet</h4><p>Start by adding a decision in the form above.</p></div>`;
        return;
    }

    list.innerHTML = decisions.map((decision) => `
        <article class="decision-card">
            <div class="decision-card-header">
                <div>
                    <h4>${escapeHtml(decision.title)}</h4>
                    <div class="decision-date">${formatDate(decision.createdAt)}</div>
                </div>
                <div class="decision-actions">
                    <button class="button button-ghost" type="button" data-action="edit" data-id="${decision.id}">Edit</button>
                    <button class="button button-danger" type="button" data-action="delete" data-id="${decision.id}">Delete</button>
                </div>
            </div>
            <div class="badge-row">
                <span class="badge">${humanize(decision.decisionType)}</span>
                <span class="badge">${humanize(decision.mood)}</span>
                <span class="badge">Confidence ${decision.confidenceScore}</span>
            </div>
            <p>${escapeHtml(decision.description)}</p>
            <p><strong>Expected:</strong> ${escapeHtml(decision.expectedOutcome)}</p>
            ${decision.outcome ? `
                <div class="analytics-card">
                    <h4>Recorded Outcome</h4>
                    <p>${escapeHtml(decision.outcome.actualOutcome)}</p>
                    <div class="analytics-meta">Satisfaction ${decision.outcome.satisfactionScore} • ${formatDate(decision.outcome.createdAt)}</div>
                    ${decision.outcome.notes ? `<p><strong>Notes:</strong> ${escapeHtml(decision.outcome.notes)}</p>` : ""}
                </div>
            ` : `<div class="analytics-meta">No outcome recorded yet.</div>`}
        </article>
    `).join("");

    list.querySelectorAll("button[data-action]").forEach((button) => {
        button.addEventListener("click", async () => {
            const action = button.dataset.action;
            const id = Number(button.dataset.id);
            if (action === "edit") {
                hydrateDecisionForm(id);
            } else {
                await deleteDecision(id);
            }
        });
    });
}

function hydrateDecisionForm(id) {
    const decision = state.decisions.find((item) => item.id === id);
    if (!decision) {
        return;
    }

    document.getElementById("decision-id").value = decision.id;
    document.getElementById("decision-title").value = decision.title;
    document.getElementById("decision-description").value = decision.description;
    document.getElementById("decision-type").value = decision.decisionType;
    document.getElementById("decision-expected-outcome").value = decision.expectedOutcome;
    document.getElementById("decision-confidence").value = String(decision.confidenceScore);
    document.getElementById("decision-confidence-value").textContent = String(decision.confidenceScore);
    document.getElementById("decision-mood").value = decision.mood;
    document.getElementById("decision-form-title").textContent = `Editing: ${decision.title}`;
    window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetDecisionForm() {
    document.getElementById("decision-form").reset();
    document.getElementById("decision-id").value = "";
    document.getElementById("decision-confidence").value = "50";
    document.getElementById("decision-confidence-value").textContent = "50";
    document.getElementById("decision-form-title").textContent = "Create a new decision";
    document.getElementById("decision-type").value = decisionTypes[0];
    document.getElementById("decision-mood").value = moodTypes[0];
}

async function deleteDecision(id) {
    if (!window.confirm("Delete this decision?")) {
        return;
    }

    try {
        await api(`/api/decisions/${id}`, "DELETE");
        showToast("Decision deleted.");
        await loadDashboard();
    } catch (error) {
        showToast(error.message, true);
    }
}

function populateOutcomeChoices(decisions) {
    const select = document.getElementById("outcome-decision-id");
    select.innerHTML = "";
    const available = decisions.filter((decision) => !decision.outcome);

    if (!available.length) {
        const option = document.createElement("option");
        option.value = "";
        option.textContent = "No open decisions available";
        select.appendChild(option);
        select.disabled = true;
        return;
    }

    select.disabled = false;
    available.forEach((decision) => {
        const option = document.createElement("option");
        option.value = String(decision.id);
        option.textContent = `${decision.title} (${humanize(decision.decisionType)})`;
        select.appendChild(option);
    });
}

function renderSummary(summary) {
    document.getElementById("avg-satisfaction").textContent = summary.averageSatisfactionScore.toFixed(1);
    document.getElementById("success-rate").textContent = `${summary.successRate.toFixed(1)}%`;
    document.getElementById("confidence-correlation").textContent =
        summary.confidenceSatisfactionCorrelation === null ? "N/A" : summary.confidenceSatisfactionCorrelation.toFixed(2);

    const bestType = [...summary.decisionTypeBreakdown].sort((a, b) => b.averageSatisfaction - a.averageSatisfaction)[0];
    document.getElementById("insight-message").textContent = bestType
        ? `${humanize(bestType.decisionType)} decisions currently lead with an average satisfaction of ${bestType.averageSatisfaction.toFixed(1)}.`
        : "Add outcomes to unlock stronger behavioral signals.";

    renderAnalyticsList("decision-type-breakdown", summary.decisionTypeBreakdown, (item) => `
        <div class="analytics-card">
            <h4>${humanize(item.decisionType)}</h4>
            <p>Total decisions: ${item.totalCount}</p>
            <div class="analytics-meta">Avg satisfaction ${item.averageSatisfaction.toFixed(1)} • Success ${item.successRate.toFixed(1)}%</div>
        </div>
    `);
}

function renderPatterns(patterns) {
    renderAnalyticsList("mood-patterns", patterns.moodPatterns, (item) => `
        <div class="analytics-card">
            <h4>${humanize(item.mood)}</h4>
            <p>${item.totalDecisions} decisions logged in this mood.</p>
            <div class="analytics-meta">Confidence ${item.averageConfidence.toFixed(1)} • Satisfaction ${item.averageSatisfaction.toFixed(1)}</div>
        </div>
    `);
}

function renderAnalyticsList(elementId, items, template) {
    const container = document.getElementById(elementId);
    if (!items || !items.length) {
        container.innerHTML = `<div class="analytics-card"><h4>Not enough data yet</h4><p>Record more decisions and outcomes to populate this section.</p></div>`;
        return;
    }
    container.innerHTML = items.map(template).join("");
}

async function api(url, method = "GET", body) {
    const response = await fetch(url, {
        method,
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${state.token}`
        },
        body: body ? JSON.stringify(body) : undefined
    });
    return parseResponse(response);
}

async function parseResponse(response) {
    const rawText = await response.text();
    const data = rawText ? JSON.parse(rawText) : null;
    if (!response.ok) {
        const detail = data?.details?.length ? ` ${data.details.join(", ")}` : "";
        throw new Error((data?.message || "Request failed.") + detail);
    }
    return data;
}

function showToast(message, isError = false) {
    toast.textContent = message;
    toast.style.background = isError ? "rgba(179, 58, 58, 0.95)" : "rgba(29, 26, 23, 0.92)";
    toast.classList.remove("hidden");
    clearTimeout(showToast.timeoutId);
    showToast.timeoutId = setTimeout(() => toast.classList.add("hidden"), 3000);
}

function humanize(value) {
    return value.toLowerCase().split("_").map((part) => part.charAt(0).toUpperCase() + part.slice(1)).join(" ");
}

function formatDate(value) {
    return new Date(value).toLocaleString();
}

function escapeHtml(value) {
    return value
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#39;");
}
