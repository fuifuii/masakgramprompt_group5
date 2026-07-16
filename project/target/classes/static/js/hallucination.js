let modelChart = null;
let byModelData = [];
let byReelData = [];
let modelSortDir = -1;
let reelSortDir = -1;

document.addEventListener("DOMContentLoaded", fetchData);

function fetchData() {
    fetch("/api/hallucination/report")
        .then(r => { if (!r.ok) throw new Error("Failed"); return r.json(); })
        .then(renderReport)
        .catch(() => {
            document.querySelectorAll("[id^=kpi-]").forEach(el => el.textContent = "ERR");
        });
}

function renderReport(r) {
    document.getElementById("kpi-total").textContent = r.totalModelIngredients.toLocaleString();
    document.getElementById("kpi-hall").textContent = r.hallucinated.toLocaleString();
    document.getElementById("kpi-correct").textContent = r.correct.toLocaleString();
    document.getElementById("kpi-unchecked").textContent = r.unchecked.toLocaleString();

    byModelData = (r.byModel || []).sort((a, b) => b.hallucinationRate - a.hallucinationRate);
    byReelData = (r.byReel || []).sort((a, b) => b.hallucinationRate - a.hallucinationRate);

    document.getElementById("summary-row").innerHTML = buildSummaryRow(r);

    renderByCombination(r.byCombination || []);
    renderByModel();
    renderByReel();
    renderModelChart(byModelData);
}

function buildSummaryRow(r) {
    const checked = r.hallucinated + r.correct;
    const unchecked = r.unchecked;
    const overallRate = checked > 0 ? (r.hallucinated / checked * 100).toFixed(1) : "0.0";
    const worstModel = byModelData.length > 0 ? byModelData.reduce((a, b) => a.hallucinationRate > b.hallucinationRate ? a : b) : null;
    const bestModel = byModelData.length > 0 ? byModelData.reduce((a, b) => a.hallucinationRate < b.hallucinationRate ? a : b) : null;

    let worstReel = byReelData.length > 0 ? byReelData.reduce((a, b) => a.hallucinationRate > b.hallucinationRate ? a : b) : null;
    let reelsWithData = byReelData.filter(r => r.hallucinationRate > 0);
    let bestReel = reelsWithData.length > 0 ? reelsWithData.reduce((a, b) => a.hallucinationRate < b.hallucinationRate ? a : b) : null;

    return `<div class="col-12">
        <div class="card summary-card p-3">
            <div class="row g-2 align-items-center">
                <div class="col-auto">
                    <span class="stat-label">Overall Hallucination Rate</span>
                    <div class="stat-value">${overallRate}%</div>
                </div>
                <div class="col">
                    <div class="hall-bar bg-light" style="height:12px;border-radius:6px;max-width:300px">
                        <div class="segment bg-danger" style="width:${Math.min(parseFloat(overallRate), 100)}%"></div>
                        <div class="segment bg-success" style="width:${Math.max(100 - Math.min(parseFloat(overallRate), 100), 0)}%"></div>
                    </div>
                    <div class="d-flex gap-3 mt-1 small">
                        <span><span class="text-danger fw-bold">${r.hallucinated.toLocaleString()}</span> hallucinated</span>
                        <span><span class="text-success fw-bold">${r.correct.toLocaleString()}</span> correct</span>
                        ${unchecked > 0 ? `<span><span class="text-white-50">${unchecked.toLocaleString()} unchecked</span></span>` : ''}
                    </div>
                </div>
                <div class="col-auto d-flex gap-4">
                    ${worstModel ? `<div><span class="stat-label">Worst Model</span><div><span class="badge bg-danger">${worstModel.modelName}</span> <span class="text-white-50 small">${worstModel.hallucinationRate.toFixed(1)}%</span></div></div>` : ''}
                    ${bestModel ? `<div><span class="stat-label">Best Model</span><div><span class="badge bg-success">${bestModel.modelName}</span> <span class="text-white-50 small">${bestModel.hallucinationRate.toFixed(1)}%</span></div></div>` : ''}
                    ${worstReel ? `<div><span class="stat-label">Worst Reel</span><div><span class="badge bg-danger">#${worstReel.reelNo}</span> <span class="text-white-50 small">${worstReel.hallucinationRate.toFixed(1)}%</span></div></div>` : ''}
                </div>
            </div>
        </div>
    </div>`;
}

function renderByCombination(data) {
    document.getElementById("combo-count").textContent = data.length + " combinations";
    const body = document.getElementById("combo-breakdown-body");
    body.innerHTML = "";
    if (!data || data.length === 0) {
        body.innerHTML = '<tr><td colspan="5" class="text-center py-4 text-muted">No data</td></tr>';
        return;
    }
    data.sort((a, b) => b.hallucinationRate - a.hallucinationRate);
    data.forEach(c => {
        const rate = c.hallucinationRate;
        const badgeClass = rate > 10 ? "bg-danger" : rate > 5 ? "bg-warning text-dark" : "bg-success";
        body.insertAdjacentHTML("beforeend", `<tr>
            <td class="fw-bold small">${c.modelName} <span class="text-muted fw-normal">—</span> ${c.techniqueName}</td>
            <td class="text-center">${c.totalRuns}</td>
            <td class="text-center text-success">${c.successful}</td>
            <td class="text-center ${c.failed > 0 ? 'text-danger fw-bold' : ''}">${c.failed}</td>
            <td class="text-end"><span class="badge ${badgeClass}">${rate.toFixed(1)}%</span></td>
        </tr>`);
    });
}

function renderModelChart(data) {
    const ctx = document.getElementById("model-chart").getContext("2d");
    if (modelChart) modelChart.destroy();

    const labels = data.map(m => m.modelName.replace(/ \d+B.*/, "").replace(/^.*\//, ""));
    const rates = data.map(m => +m.hallucinationRate.toFixed(1));

    modelChart = new Chart(ctx, {
        type: "bar",
        data: {
            labels,
            datasets: [{
                label: "Hallucination Rate (%)",
                data: rates,
                backgroundColor: rates.map(r => r > 10 ? "#e74c3c" : r > 5 ? "#f39c12" : "#2ecc71"),
                borderRadius: 4,
                barThickness: 28
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        afterLabel: ctx => {
                            const m = data[ctx.dataIndex];
                            return `Checked: ${m.totalIngredients}\nHallucinated: ${m.hallucinated}\nCorrect: ${m.correct}`;
                        }
                    }
                }
            },
            scales: {
                y: { beginAtZero: true, max: 100, ticks: { callback: v => v + "%" } },
                x: { ticks: { maxRotation: 0, font: { size: 10 } } }
            }
        }
    });
}

function renderByModel() {
    document.getElementById("model-summary").textContent = byModelData.length + " models";

    const body = document.getElementById("by-model-body");
    body.innerHTML = "";
    byModelData.forEach(m => {
        const rate = m.hallucinationRate;
        const checked = m.hallucinated + m.correct;
        const barClass = rate > 10 ? "bg-danger" : rate > 5 ? "bg-warning" : "bg-success";
        const badgeClass = rate > 10 ? "bg-danger" : rate > 5 ? "bg-warning text-dark" : "bg-success";
        body.insertAdjacentHTML("beforeend", `<tr>
            <td class="fw-bold small">${m.modelName}</td>
            <td class="text-center small">${checked.toLocaleString()}</td>
            <td class="text-center small">${m.hallucinated.toLocaleString()}</td>
            <td class="text-end">
                <span class="badge ${badgeClass} me-2" style="min-width:52px">${rate.toFixed(1)}%</span>
            </td>
        </tr>`);
    });
}

function renderByReel() {
    document.getElementById("reel-summary").textContent = byReelData.length + " reels";

    const body = document.getElementById("by-reel-body");
    body.innerHTML = "";
    byReelData.forEach(rl => {
        const rate = rl.hallucinationRate;
        const checked = rl.hallucinated + rl.correct;
        const barClass = rate > 10 ? "bg-danger" : rate > 5 ? "bg-warning" : "bg-success";
        const badgeClass = rate > 10 ? "bg-danger" : rate > 5 ? "bg-warning text-dark" : "bg-success";
        const barWidth = Math.min(rate, 100);
        body.insertAdjacentHTML("beforeend", `<tr>
            <td class="fw-bold">#${rl.reelNo}</td>
            <td class="small text-muted text-truncate" style="max-width:200px" title="${(rl.reelDescription || '').replace(/"/g,'&quot;')}">${rl.reelDescription || '<span class="text-secondary">—</span>'}</td>
            <td class="text-center small">${checked.toLocaleString()}</td>
            <td class="text-center small">${rl.hallucinated.toLocaleString()}</td>
            <td>
                <div class="d-flex align-items-center gap-2">
                    <div class="reel-progress flex-grow-1 bg-light">
                        <div class="${barClass}" style="width:${barWidth}%;height:6px;border-radius:3px"></div>
                    </div>
                    <span class="badge ${badgeClass} small" style="min-width:48px">${rate.toFixed(1)}%</span>
                </div>
            </td>
        </tr>`);
    });
}

function sortByModel() {
    modelSortDir *= -1;
    byModelData.sort((a, b) => modelSortDir * (a.hallucinationRate - b.hallucinationRate));
    renderByModel();
    renderModelChart(byModelData);
    const th = document.querySelector("#by-model-body").closest("table").querySelector("th.sortable");
    if (th) th.innerHTML = "Hall. Rate <i class=\"fa-solid fa-arrow-" + (modelSortDir > 0 ? "up" : "down") + "-wide-short\"></i>";
}

function sortByReel() {
    reelSortDir *= -1;
    byReelData.sort((a, b) => reelSortDir * (a.hallucinationRate - b.hallucinationRate));
    renderByReel();
    const th = document.querySelector("#by-reel-body").closest("table").querySelector("th.sortable");
    if (th) th.innerHTML = "Hallucination Rate <i class=\"fa-solid fa-arrow-" + (reelSortDir > 0 ? "up" : "down") + "-wide-short\"></i>";
}
