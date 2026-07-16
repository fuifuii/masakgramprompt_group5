document.addEventListener("DOMContentLoaded", fetchData);

function fetchData() {
    fetch("/api/dashboard/performance-matrix")
        .then(r => { if (!r.ok) throw new Error("Failed"); return r.json(); })
        .then(renderMatrix)
        .catch(() => {
            document.getElementById("matrix-body").innerHTML = '<tr><td colspan="10" class="text-center py-4 text-danger">Failed to load data</td></tr>';
        });
}

function renderMatrix(rows) {
    if (!rows || rows.length === 0) {
        document.getElementById("matrix-body").innerHTML = '<tr><td colspan="10" class="text-center py-4 text-muted">No data</td></tr>';
        return;
    }

    const models = [...new Set(rows.map(r => r.modelName))];
    const techniques = [...new Set(rows.map(r => r.techniqueName))];

    const headerRow = document.getElementById("matrix-header");
    headerRow.innerHTML = "<th class='ps-3'>Model</th>" + techniques.map(t => `<th class='text-center'>${t}</th>`).join("");

    const body = document.getElementById("matrix-body");
    body.innerHTML = "";

    models.forEach(m => {
        const tr = document.createElement("tr");
        tr.innerHTML = `<td class="fw-bold ps-3">${m}</td>`;
        techniques.forEach(t => {
            const r = rows.find(x => x.modelName === m && x.techniqueName === t);
            const rate = r ? r.jsonValidRate.toFixed(1) + "%" : "—";
            const count = r ? r.completedCount : 0;
            const best = r && r.jsonValidRate > 0;
            tr.innerHTML += `<td class="matrix-cell ${best && r.jsonValidRate >= 60 ? 'highlight-best' : ''}">
                <div class="value">${rate}</div>
                <div class="label">${count} runs</div>
            </td>`;
        });
        body.appendChild(tr);
    });

    const summaryBody = document.getElementById("summary-body");
    summaryBody.innerHTML = "";
    const modelTotals = {};
    rows.forEach(r => {
        if (!modelTotals[r.modelName]) modelTotals[r.modelName] = { total: 0, completed: 0, failed: 0, jsonValid: 0 };
        modelTotals[r.modelName].total += r.experimentCount;
        modelTotals[r.modelName].completed += r.completedCount;
        modelTotals[r.modelName].failed += r.failedCount;
        modelTotals[r.modelName].jsonValid += r.jsonValidCount;
    });
    Object.entries(modelTotals).forEach(([name, d]) => {
        const rate = d.completed > 0 ? (d.jsonValid / d.completed * 100).toFixed(1) : "0.0";
        summaryBody.insertAdjacentHTML("beforeend", `<tr>
            <td class="fw-bold">${name}</td>
            <td>${d.total}</td>
            <td>${d.completed}</td>
            <td>${d.failed}</td>
            <td>${d.jsonValid}</td>
            <td><span class="badge ${parseFloat(rate) >= 50 ? 'bg-success' : 'bg-warning text-dark'}">${rate}%</span></td>
        </tr>`);
    });
}
