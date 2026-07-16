let statusChartInstance = null;
let hallChartInstance = null;
let dashboardPollTimer = null;

document.addEventListener("DOMContentLoaded", () => {
    fetchData();
    if (dashboardPollTimer) clearInterval(dashboardPollTimer);
    dashboardPollTimer = setInterval(fetchData, 5000);
});

function detectHallucinations() {
    const btn = document.querySelector(".btn-outline-danger");
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Detecting...';
    fetch("/api/hallucination/detect", { method: "POST" })
        .then(r => r.json())
        .then(result => {
            alert("Detection complete!\n\nProcessed: " + result.processed + "\nHallucinated: " + result.hallucinated + "\nCorrect: " + result.correct);
            fetchData();
        })
        .catch(() => alert("Detection failed — is the backend running?"))
        .finally(() => {
            btn.disabled = false;
            btn.innerHTML = '<i class="fa-solid fa-bolt me-2"></i>Detect Hallucinations';
    });
}

function populateComboSummary(rows) {
    const tbody = document.getElementById("combo-summary-body");
    const countEl = document.getElementById("combo-count");
    tbody.innerHTML = "";
    if (!rows || rows.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center py-4 text-muted">No data</td></tr>';
        countEl.textContent = "0";
        return;
    }
    countEl.textContent = rows.length + " combinations";
    rows.forEach(r => {
        const total = r.experimentCount;
        const completed = r.completedCount;
        const failed = r.failedCount;
        const pending = total - completed - failed;
        let statusLabel, statusClass;
        if (completed === total) {
            statusLabel = "Completed";
            statusClass = "bg-success";
        } else if (failed > 0 || pending > 0) {
            statusLabel = completed > 0 ? "Running" : "Pending";
            statusClass = completed > 0 ? "bg-warning text-dark" : "bg-secondary";
        } else {
            statusLabel = "Pending";
            statusClass = "bg-secondary";
        }
        const validRate = r.jsonValidRate != null ? r.jsonValidRate.toFixed(1) + "%" : "—";
        tbody.insertAdjacentHTML("beforeend", `<tr>
            <td class="fw-bold">${r.modelName}</td>
            <td><span class="badge bg-light text-dark border">${r.techniqueName}</span></td>
            <td><span class="badge ${statusClass}">${statusLabel}</span></td>
            <td class="text-center">${completed} / ${total}</td>
            <td class="text-center"><span class="badge ${parseFloat(validRate) >= 50 ? 'bg-success' : 'bg-warning text-dark'}">${validRate}</span></td>
        </tr>`);
    });
}

function fetchData() {
    fetch("/api/dashboard/summary")
        .then(r => { if (!r.ok) throw new Error("Backend unavailable"); return r.json(); })
        .then(updateDashboard)
        .catch(() => {
            document.querySelectorAll("[id^=kpi-]").forEach(el => el.textContent = "ERR");
        });

    fetch("/api/experiments/detail")
        .then(r => r.json())
        .then(populateRecent)
        .catch(() => {});

    fetch("/api/dashboard/performance-matrix")
        .then(r => r.json())
        .then(populateComboSummary)
        .catch(() => {});
}

function updateDashboard(d) {
    document.getElementById("kpi-reels").textContent = d.totalReels;
    document.getElementById("kpi-experiments").textContent = d.totalExperiments;
    document.getElementById("kpi-completion").textContent = d.completionRate + "%";
    document.getElementById("kpi-jsonrate").textContent = d.jsonValidRate + "%";
    document.getElementById("kpi-gtingredients").textContent = d.totalGroundTruthIngredients;
    document.getElementById("kpi-modelingredients").textContent = d.totalModelIngredients;

    const totalChecked = d.hallucinatedCount + d.correctCount;
    const hallRate = totalChecked > 0 ? (d.hallucinatedCount / totalChecked * 100).toFixed(1) : "—";
    const accuracy = totalChecked > 0 ? (d.correctCount / totalChecked * 100).toFixed(1) : "—";
    document.getElementById("kpi-accuracy").textContent = accuracy !== "—" ? accuracy + "%" : "—";
    document.getElementById("kpi-hallrate").textContent = hallRate !== "—" ? hallRate + "%" : "—";

    if (statusChartInstance) statusChartInstance.destroy();
    statusChartInstance = new Chart(document.getElementById("statusChart"), {
        type: "bar",
        data: {
            labels: ["Completed", "Failed", "Running"],
            datasets: [{
                label: "Count",
                data: [d.completed, d.failed, d.running],
                backgroundColor: ["#2ecc71", "#e74c3c", "#f39c12"],
                borderRadius: 4
            }]
        },
        options: { responsive: true, scales: { y: { beginAtZero: true } } }
    });

    if (hallChartInstance) hallChartInstance.destroy();
    hallChartInstance = new Chart(document.getElementById("hallucinationChart"), {
        type: "doughnut",
        data: {
            labels: ["Hallucinated", "Correct", "Unchecked"],
            datasets: [{
                data: [d.hallucinatedCount, d.correctCount, d.uncheckedCount],
                backgroundColor: ["#e74c3c", "#2ecc71", "#95a5a6"]
            }]
        },
        options: { responsive: true, cutout: "70%" }
    });
}

function populateRecent(exps) {
    const tbody = document.getElementById("recent-table-body");
    tbody.innerHTML = "";
    const recent = exps.slice(0, 20);
    if (recent.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center py-4 text-muted">No data</td></tr>';
        return;
    }
    recent.forEach(e => {
        const statusBadge = e.status === "completed" ? "bg-success" : e.status === "failed" ? "bg-danger" : "bg-warning text-dark";
        const validBadge = e.jsonValid === true ? "bg-success" : e.jsonValid === false ? "bg-danger" : "bg-secondary";
        tbody.insertAdjacentHTML("beforeend", `<tr>
            <td class="ps-4 fw-bold">#${e.experimentId}</td>
            <td>${e.modelName}</td>
            <td><span class="badge bg-light text-dark border">${e.techniqueName}</span></td>
            <td>Reel #${e.reelNo}</td>
            <td><span class="badge ${statusBadge}">${e.status.toUpperCase()}</span></td>
            <td><span class="badge ${validBadge}">${e.jsonValid === true ? "Yes" : e.jsonValid === false ? "No" : "N/A"}</span></td>
        </tr>`);
    });
}
