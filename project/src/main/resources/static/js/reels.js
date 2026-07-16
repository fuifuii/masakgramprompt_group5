function showToast(msg, isError) {
    const toastEl = document.getElementById("live-toast");
    const msgEl = document.getElementById("toast-msg");
    const header = toastEl.querySelector(".toast-header strong");
    if (isError) {
        header.className = "me-auto text-danger";
        header.innerHTML = '<i class="fa-solid fa-xmark me-1"></i>Failed';
    } else {
        header.className = "me-auto text-success";
        header.innerHTML = '<i class="fa-solid fa-check-circle me-1"></i>Downloaded';
    }
    msgEl.textContent = msg;
    const toast = new bootstrap.Toast(toastEl);
    toast.show();
}

function downloadCsv(layer) {
    const btn = event ? event.target.closest("button") : null;
    if (btn) { btn.disabled = true; btn.innerHTML = '<span class="spinner-border spinner-border-sm"></span>'; }

    fetch("/api/export/" + layer)
        .then(r => {
            if (!r.ok) throw new Error("Failed to generate CSV");
            return r.blob();
        })
        .then(blob => {
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement("a");
            a.href = url;
            a.download = layer + ".csv";
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            window.URL.revokeObjectURL(url);
            showToast(layer + ".csv downloaded successfully.");
        })
        .catch(() => {
            showToast("Failed to download " + layer + ".csv", true);
        })
        .finally(() => {
            if (btn) { btn.disabled = false; btn.innerHTML = '<i class="fa-solid fa-download"></i>'; }
        });
}