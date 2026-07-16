let selectedModel = null;
let selectedTechs = new Set();
let pollTimer = null;
let batchPollTimer = null;
let filterModelName = "";
let filterTechniqueName = "";
let currentPage = 0;
let pageSize = 50;
let totalPages = 0;

const modelIcons = {
    1: "fa-robot",
    2: "fa-microchip",
    3: "fa-brain",
    4: "fa-gem",
    5: "fa-stethoscope"
};

document.addEventListener("DOMContentLoaded", async () => {
    try {
        const [models, techniques] = await Promise.all([
            fetch("/api/settings/models").then(r => r.json()),
            fetch("/api/settings/techniques").then(r => r.json())
        ]);
        renderModelCards(models);
        renderTechChips(techniques);
        populateFilterDropdowns(models, techniques);
        setupSelectorClickHandlers();
    } catch (e) {
        console.error("Failed to load models/techniques", e);
    }
    fetchExperiments();
    startBatchPolling();
});

function renderModelCards(models) {
    const container = document.getElementById("model-selector");
    container.innerHTML = "";
    models.forEach(m => {
        const icon = modelIcons[m.modelId] || "fa-microchip";
        container.insertAdjacentHTML("beforeend", `<div class="col-6"><div class="model-card" data-id="${m.modelId}"><i class="fa-solid ${icon} fs-4 d-block mb-1"></i><small>${m.modelName}</small><br><small class="text-muted">${m.modelTag}</small></div></div>`);
    });
}

function renderTechChips(techniques) {
    const container = document.getElementById("technique-selector");
    container.innerHTML = "";
    techniques.forEach(t => {
        container.insertAdjacentHTML("beforeend", `<span class="tech-chip" data-id="${t.techniqueId}">${t.techniqueName}</span>`);
    });
}

function setupSelectorClickHandlers() {
    document.querySelectorAll(".model-card").forEach(el => {
        el.addEventListener("click", () => {
            document.querySelectorAll(".model-card").forEach(c => c.classList.remove("selected"));
            el.classList.add("selected");
            selectedModel = parseInt(el.dataset.id);
        });
    });
    document.querySelectorAll(".tech-chip").forEach(el => {
        el.addEventListener("click", () => {
            const id = parseInt(el.dataset.id);
            if (selectedTechs.has(id)) {
                selectedTechs.delete(id);
                el.classList.remove("selected");
            } else {
                selectedTechs.add(id);
                el.classList.add("selected");
            }
        });
    });
}

function showToast(msg, isError) {
    const existing = document.querySelector(".toast-msg");
    if (existing) existing.remove();
    const div = document.createElement("div");
    div.className = "toast-msg position-fixed top-0 start-50 translate-middle-x mt-3 px-4 py-2 rounded shadow text-white fw-bold z-3";
    div.style.backgroundColor = isError ? "#dc3545" : "#198754";
    div.textContent = msg;
    document.body.appendChild(div);
    setTimeout(() => div.remove(), 3000);
}

function resetStale() {
    fetch("/api/experiments/reset-stale", { method: "POST" })
        .then(r => r.json())
        .then(d => {
            showToast("Reset " + d.reset + " stuck experiment(s)", d.reset > 0);
            if (d.reset > 0) loadTable();
        });
}

function runSelected() {
    if (!selectedModel) { alert("Please select a model."); return; }
    if (selectedTechs.size === 0) { alert("Please select at least one technique."); return; }

    const btn = document.getElementById("run-btn");
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Running...';

    const resume = document.getElementById("resume-check").checked;
    fetch("/api/experiments/run-selected", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ modelId: selectedModel, techniqueIds: [...selectedTechs], resume: resume })
    })
    .then(r => { if (!r.ok) throw new Error("Failed"); return r.json(); })
    .then(data => {
        document.getElementById("poll-status").classList.remove("d-none");
        document.getElementById("batch-control-card").classList.remove("d-none");
        startPolling();
    })
    .catch(err => alert("Failed to start: " + err.message))
    .finally(() => {
        btn.disabled = false;
        btn.innerHTML = '<i class="fa-solid fa-play me-2"></i>Run';
    });
}

function controlBatch(action) {
    fetch("/api/experiments/batch-control", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ action })
    })
    .catch(() => {});
}

function startBatchPolling() {
    if (batchPollTimer) clearInterval(batchPollTimer);
    batchPollTimer = setInterval(() => {
        fetch("/api/experiments/batch-state")
            .then(r => r.json())
            .then(data => {
                const state = data.state;
                const card = document.getElementById("batch-control-card");
                const stateBadge = document.getElementById("batch-state");
                const pauseBtn = document.getElementById("pause-btn");
                const continueBtn = document.getElementById("continue-btn");
                const stopBtn = document.getElementById("stop-btn");

                stateBadge.textContent = state;
                stateBadge.className = "badge bg-" + (
                    state === "RUNNING" ? "warning text-dark running-pulse" :
                    state === "PAUSED" ? "secondary" :
                    state === "STOPPED" ? "danger" : "secondary"
                );

                if (state === "IDLE") {
                    card.classList.add("d-none");
                } else {
                    card.classList.remove("d-none");
                    pauseBtn.disabled = state !== "RUNNING";
                    continueBtn.classList.toggle("d-none", state !== "PAUSED");
                    stopBtn.disabled = state === "STOPPED" || state === "IDLE";
                }
            })
            .catch(() => {});
    }, 2000);
}

function startPolling() {
    if (pollTimer) clearInterval(pollTimer);
    pollTimer = setInterval(() => {
        fetchExperiments(true);
    }, 3000);
}

function fetchExperiments(silent) {
    let isFiltered = filterModelName || filterTechniqueName;
    let url = isFiltered
        ? "/api/experiments/detail"
        : "/api/experiments/detail-paged?page=" + currentPage + "&size=" + pageSize;
    fetch(url)
        .then(r => r.json())
        .then(resp => {
            let data = isFiltered ? resp : (resp.content || []);
            totalPages = isFiltered ? 1 : (resp.totalPages || 0);
            if (isFiltered) {
                data = data.filter(e => (!filterModelName || e.modelName === filterModelName) && (!filterTechniqueName || e.techniqueName === filterTechniqueName));
            }
            renderTable(data);
            renderPagination();
            const hasLive = data.some(e => e.status === "running" || e.status === "pending");
            if (hasLive) {
                document.getElementById("poll-status").classList.remove("d-none");
                document.getElementById("poll-status").textContent = "● Live";
            } else {
                document.getElementById("poll-status").classList.add("d-none");
                if (pollTimer) { clearInterval(pollTimer); pollTimer = null; }
            }
        })
        .catch(() => {
            if (!silent) {
                document.getElementById("exp-list-body").innerHTML =
                    '<tr><td colspan="7" class="text-center py-4 text-danger">Failed to load</td></tr>';
            }
        });
}

function applyFilter() {
    filterModelName = document.getElementById("filter-model").value;
    filterTechniqueName = document.getElementById("filter-technique").value;
    currentPage = 0;
    fetchExperiments(false);
}

function clearFilter() {
    document.getElementById("filter-model").value = "";
    document.getElementById("filter-technique").value = "";
    filterModelName = "";
    filterTechniqueName = "";
    currentPage = 0;
    fetchExperiments(false);
}

function populateFilterDropdowns(models, techniques) {
    let modelSelect = document.getElementById("filter-model");
    let techSelect = document.getElementById("filter-technique");
    modelSelect.innerHTML = '<option value="">All Models</option>' + models.map(m => '<option value="' + m.modelName + '">' + m.modelName + '</option>').join("");
    techSelect.innerHTML = '<option value="">All Techniques</option>' + techniques.map(t => '<option value="' + t.techniqueName + '">' + t.techniqueName + '</option>').join("");
}

function goToPage(page) {
    if (page < 0 || page >= totalPages) return;
    currentPage = page;
    fetchExperiments(true);
}

function renderPagination() {
    let isFiltered = filterModelName || filterTechniqueName;
    if (isFiltered) {
        document.getElementById("page-info").textContent = "Filtered view";
        document.getElementById("page-first").disabled = true;
        document.getElementById("page-prev").disabled = true;
        document.getElementById("page-next").disabled = true;
        document.getElementById("page-last").disabled = true;
    } else {
        document.getElementById("page-info").textContent = "Page " + (totalPages > 0 ? (currentPage + 1) : 0) + " / " + totalPages;
        document.getElementById("page-first").disabled = currentPage <= 0;
        document.getElementById("page-prev").disabled = currentPage <= 0;
        document.getElementById("page-next").disabled = currentPage >= totalPages - 1;
        document.getElementById("page-last").disabled = currentPage >= totalPages - 1;
    }
}

function renderTable(data) {
    const tbody = document.getElementById("exp-list-body");
    tbody.innerHTML = "";
    if (!data || data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">No experiments yet.</td></tr>';
        return;
    }
    data.slice().reverse().forEach(e => {
        const isRunning = e.status === "running";
        const isPending = e.status === "pending";
        const statusBadge = isRunning ? "bg-warning text-dark running-pulse" :
                           isPending ? "bg-secondary" :
                           e.status === "completed" ? "bg-success" : "bg-danger";
        const statusIcon = isRunning ? '<span class="spinner-border spinner-border-sm me-1"></span>' :
                           isPending ? '<i class="fa-regular fa-clock me-1"></i>' :
                           e.status === "completed" ? '<i class="fa-regular fa-circle-check me-1"></i>' :
                           '<i class="fa-regular fa-circle-xmark me-1"></i>';
        const validBadge = e.jsonValid === true ? "bg-success" :
                          e.jsonValid === false ? "bg-danger" : "bg-secondary";
        tbody.insertAdjacentHTML("beforeend", `<tr>
            <td class="ps-4 fw-bold">#${e.experimentId}</td>
            <td>${e.modelName}</td>
            <td><span class="badge bg-light text-dark border">${e.techniqueName}</span></td>
            <td>Reel #${e.reelNo}</td>
            <td><span class="badge ${statusBadge} status-badge">${statusIcon}${e.status.toUpperCase()}</span></td>
            <td><span class="badge ${validBadge}">${e.jsonValid === true ? "Yes" : e.jsonValid === false ? "No" : "—"}</span></td>
            <td class="text-end pe-4">
                <button class="btn btn-sm btn-outline-info" onclick="showDetail(${e.experimentId})" ${e.status !== 'completed' ? 'disabled' : ''}>
                    <i class="fa-regular fa-eye"></i>
                </button>
            </td>
        </tr>`);
    });
}

function showDetail(id) {
    fetch("/api/experiments/" + id + "/detail")
        .then(r => { if (!r.ok) throw new Error("Not found"); return r.json(); })
        .then(d => {
            document.getElementById("modal-exp-id").textContent = "#" + id;
            const exp = d.experiment;
            const nr = d.nutritionResult;
            const ingredients = d.ingredients || [];
            const gtIngredients = d.groundTruthIngredients || [];
            const gtReel = d.groundTruthReel;
            let html = `
                <div class="row mb-3">
                    <div class="col-6"><strong>Model:</strong> ${exp.llmModel ? exp.llmModel.modelName : 'N/A'}</div>
                    <div class="col-6"><strong>Technique:</strong> ${exp.promptTechnique ? exp.promptTechnique.techniqueName : 'N/A'}</div>
                    <div class="col-6"><strong>Status:</strong> <span class="badge ${exp.status === 'completed' ? 'bg-success' : 'bg-danger'}">${exp.status}</span></div>
                    <div class="col-6"><strong>RAG:</strong> ${exp.ragEnabled ? 'Yes' : 'No'}</div>
                    ${exp.startedAt ? '<div class="col-6"><strong>Started:</strong> ' + new Date(exp.startedAt).toLocaleString() + '</div>' : ''}
                    ${exp.completedAt ? '<div class="col-6"><strong>Completed:</strong> ' + new Date(exp.completedAt).toLocaleString() + '</div>' : ''}
                </div>`;
            if (nr) {
                const nutrients = [
                    { label: 'Calories', per: nr.servingCalories, total: nr.totalCalories, unit: 'kcal' },
                    { label: 'Protein', per: nr.servingProteinG, total: nr.totalProteinG, unit: 'g' },
                    { label: 'Total Fat', per: nr.servingTotalFatG, total: nr.totalFatG, unit: 'g' },
                    { label: 'Saturated Fat', per: nr.servingSaturatedFatG, total: nr.totalSaturatedFatG, unit: 'g' },
                    { label: 'Cholesterol', per: nr.servingCholesterolMg, total: nr.totalCholesterolMg, unit: 'mg' },
                    { label: 'Sodium', per: nr.servingSodiumMg, total: nr.totalSodiumMg, unit: 'mg' },
                    { label: 'Carbohydrates', per: nr.servingCarbohydrateG, total: nr.totalCarbohydrateG, unit: 'g' },
                    { label: 'Dietary Fiber', per: nr.servingFiberG, total: nr.totalFiberG, unit: 'g' },
                    { label: 'Total Sugars', per: nr.servingSugarsG, total: nr.totalSugarsG, unit: 'g' },
                    { label: 'Vitamin D', per: nr.servingVitaminDMcg, total: nr.totalVitaminDMcg, unit: 'µg' },
                    { label: 'Calcium', per: nr.servingCalciumMg, total: nr.totalCalciumMg, unit: 'mg' },
                    { label: 'Iron', per: nr.servingIronMg, total: nr.totalIronMg, unit: 'mg' },
                    { label: 'Potassium', per: nr.servingPotassiumMg, total: nr.totalPotassiumMg, unit: 'mg' }
                ];
                html += `<hr><h6>Nutrition Facts</h6>
                    <div class="row small mb-3">
                        <div class="col-6"><strong>Recipe:</strong> ${nr.recipeName || 'N/A'}</div>
                        <div class="col-6"><strong>JSON Valid:</strong> <span class="badge ${nr.jsonValid ? 'bg-success' : 'bg-danger'}">${nr.jsonValid ? 'Yes' : 'No'}</span></div>
                        ${nr.servingsEstimated ? '<div class="col-6"><strong>Servings:</strong> ' + nr.servingsEstimated + '</div>' : ''}
                    </div>
                    <div class="table-responsive">
                        <table class="table table-sm small mb-0">
                            <thead class="table-light">
                                <tr><th>Nutrient</th><th class="text-end">Per Serving</th><th class="text-end">Total</th></tr>
                            </thead>
                            <tbody>`;
                nutrients.forEach(n => {
                    const perVal = n.per != null ? n.per + ' ' + n.unit : '—';
                    const totalVal = n.total != null ? n.total + ' ' + n.unit : '—';
                    html += `<tr><td>${n.label}</td><td class="text-end">${perVal}</td><td class="text-end">${totalVal}</td></tr>`;
                });
                html += `</tbody></table></div>`;
            }

            if (gtReel) {
                html += `<hr><h6>Ground Truth Comparison</h6>
                    <div class="row">
                        <div class="col-6">
                            <div class="card border-success mb-2">
                                <div class="card-header bg-success text-white py-1"><small class="fw-bold">Ground Truth Ingredients (${gtIngredients.length})</small></div>
                                <div class="card-body p-1" style="max-height:250px;overflow-y:auto">
                                    <table class="table table-sm small mb-0">
                                        <thead><tr><th>Name</th><th>Qty</th><th>Lang</th></tr></thead>
                                        <tbody>`;
                gtIngredients.forEach(gti => {
                    html += `<tr><td>${gti.nameOriginal || ''} ${gti.nameEn ? '(' + gti.nameEn + ')' : ''}</td>
                        <td>${gti.quantityValueCulinary || ''} ${gti.quantityUnitCulinary || ''}</td>
                        <td>${gti.languageMentioned || '—'}</td></tr>`;
                });
                html += `</tbody></table>
                                </div>
                            </div>
                        </div>
                        <div class="col-6">
                            <div class="card border-info mb-2">
                                <div class="card-header bg-info text-white py-1"><small class="fw-bold">Predicted Ingredients (${ingredients.length})</small></div>
                                <div class="card-body p-1" style="max-height:250px;overflow-y:auto">
                                    <table class="table table-sm small mb-0">
                                        <thead><tr><th>Name</th><th>Qty</th><th>Lang</th><th>Hall</th></tr></thead>
                                        <tbody>`;
                ingredients.forEach(ir => {
                    const cls = ir.hallucinationFlag === true ? "hall-yes" :
                               ir.hallucinationFlag === false ? "hall-no" : "hall-null";
                    const lbl = ir.hallucinationFlag === true ? "Yes" :
                               ir.hallucinationFlag === false ? "No" : "—";
                    html += `<tr><td>${ir.nameEn || ir.nameOriginal || ''}</td>
                        <td>${ir.quantityValue || ''} ${ir.unitEn || ''}</td>
                        <td>${ir.languageMentioned || '—'}</td>
                        <td><span class="hall-flag ${cls}"></span> ${lbl}</td></tr>`;
                });
                html += `</tbody></table>
                                </div>
                            </div>
                        </div>
                    </div>`;
            } else if (ingredients.length > 0) {
                html += `<hr><h6>Ingredients <span class="text-muted small">(${ingredients.length})</span></h6>
                    <div style="max-height:300px;overflow-y:auto">
                    <table class="table table-sm small mb-0">
                        <thead><tr><th>Name</th><th>Qty</th><th>Unit</th><th>Lang</th><th>Hall</th></tr></thead>
                        <tbody>`;
                ingredients.forEach(ir => {
                    const cls = ir.hallucinationFlag === true ? "hall-yes" :
                               ir.hallucinationFlag === false ? "hall-no" : "hall-null";
                    const lbl = ir.hallucinationFlag === true ? "Yes" :
                               ir.hallucinationFlag === false ? "No" : "—";
                    html += `<tr><td>${ir.nameEn || ir.nameOriginal || ''}</td>
                        <td>${ir.quantityValue || ''}</td>
                        <td>${ir.unitEn || ''}</td>
                        <td>${ir.languageMentioned || '—'}</td>
                        <td><span class="hall-flag ${cls}"></span> ${lbl}</td></tr>`;
                });
                html += `</tbody></table></div>`;
            } else {
                html += '<p class="text-muted small mt-2">No ingredients extracted.</p>';
            }
            document.getElementById("detail-content").innerHTML = html;
            new bootstrap.Modal(document.getElementById("detailModal")).show();
        })
        .catch(() => alert("Failed to load experiment details."));
}
