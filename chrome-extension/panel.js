const DEFAULTS = {
    apiUrl: "http://localhost:8080/api/translate",
    user: "admin",
    pass: ""
};

const $ = (id) => document.getElementById(id);

async function getSettings() {
    const saved = await chrome.storage.local.get(["apiUrl", "user", "pass"]);
    return { ...DEFAULTS, ...saved };
}

async function translate(text) {
    const result = $("result");
    const status = $("status");
    result.textContent = "";
    status.textContent = "Traduction en cours...";

    const s = await getSettings();
    if (!s.pass) {
        status.textContent = "Entrez d'abord le mot de passe dans « Paramètres du serveur ».";
        return;
    }

    try {
        const response = await fetch(s.apiUrl, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Basic " + btoa(s.user + ":" + s.pass)
            },
            body: JSON.stringify({ text: text })
        });

        if (response.status === 401) {
            status.textContent = "Identifiants incorrects (401).";
            return;
        }
        if (!response.ok) {
            status.textContent = "Erreur du serveur (" + response.status + ").";
            return;
        }

        const data = await response.json();
        result.textContent = data.translation;
        status.textContent = "";
    } catch (e) {
        status.textContent = "Impossible de joindre le serveur. Est-il lancé ?";
    }
}

// Bouton Traduire
$("translateBtn").addEventListener("click", () => {
    const text = $("source").value.trim();
    if (text) translate(text);
});

// Paramètres
$("saveBtn").addEventListener("click", async () => {
    await chrome.storage.local.set({
        apiUrl: $("apiUrl").value.trim() || DEFAULTS.apiUrl,
        user: $("user").value.trim() || DEFAULTS.user,
        pass: $("pass").value
    });
    $("status").textContent = "Paramètres enregistrés.";
});

// Texte reçu depuis le menu clic droit
async function handleSelection() {
    const { selectedText } = await chrome.storage.session.get("selectedText");
    if (selectedText) {
        $("source").value = selectedText;
        translate(selectedText);
    }
}

// Quand le panneau est déjà ouvert et qu'on resélectionne un autre texte
chrome.storage.session.onChanged.addListener((changes) => {
    if (changes.requestId) handleSelection();
});

// Au chargement du panneau
(async () => {
    const s = await getSettings();
    $("apiUrl").value = s.apiUrl;
    $("user").value = s.user;
    $("pass").value = s.pass;
    handleSelection();
})();