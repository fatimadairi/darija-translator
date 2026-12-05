chrome.runtime.onInstalled.addListener(() => {
    chrome.contextMenus.create({
        id: "translate-darija",
        title: "Traduire en Darija",
        contexts: ["selection"]
    });
});

chrome.contextMenus.onClicked.addListener((info, tab) => {
    if (info.menuItemId !== "translate-darija") return;

    // Ouvrir le panneau tout de suite (Chrome l'exige juste après le clic)
    chrome.sidePanel.open({ tabId: tab.id });

    // Donner le texte sélectionné au panneau
    chrome.storage.session.set({
        selectedText: info.selectionText,
        requestId: Date.now()
    });
});