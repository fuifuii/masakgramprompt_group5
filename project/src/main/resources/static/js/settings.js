document.addEventListener("DOMContentLoaded", () => {
    const saveBtn = document.getElementById('saveConfigBtn');
    const urlInput = document.getElementById('ollamaHostUrl');

    loadConfiguration(urlInput);

    if (saveBtn) {
        saveBtn.addEventListener('click', () => {
            const newUrl = urlInput.value.trim();
            if (newUrl === "") {
                alert("Please enter a valid URL.");
                return;
            }
            saveConfiguration(newUrl, saveBtn);
        });
    }
});

function loadConfiguration(inputElement) {
    fetch('/api/settings/config')
        .then(response => {
            if (!response.ok) throw new Error("Settings endpoint not found.");
            return response.json();
        })
        .then(data => {
            if (data && data.ollamaBaseUrl) {
                inputElement.value = data.ollamaBaseUrl;
            }
        })
        .catch(() => {
            console.log("No existing configuration found. Using default.");
        });
}

function saveConfiguration(url, btnElement) {
    const originalText = btnElement.innerHTML;
    btnElement.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Saving...';
    btnElement.disabled = true;

    fetch('/api/settings/config', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ollamaBaseUrl: url })
    })
    .then(response => {
        if (!response.ok) throw new Error("Failed to save configuration.");
        alert("Configuration updated successfully.");
    })
    .catch(error => {
        console.error("Error saving configuration:", error);
        alert("Failed to save settings. Check backend connection.");
    })
    .finally(() => {
        btnElement.innerHTML = originalText;
        btnElement.disabled = false;
    });
}