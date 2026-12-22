function scrapeLichessMoves() {
    // Selectors cover live games (rm6/l4x) and analysis/study boards (tview2)
    const moveNodes = document.querySelectorAll('dv2x aux8');

    if (!moveNodes.length) {
        return {
            raw: [],
            pgnText: ""
        };
    }

    const moves = Array.from(moveNodes)
        .map(node => node.textContent.trim())
        .filter(text => text.length > 0);

    // Format into standard numbered pairs (e.g., "1. e4 e5 2. Nf3 Nc6")
    const formatted = [];
    for (let i = 0; i < moves.length; i += 2) {
        const moveNumber = Math.floor(i / 2) + 1;
        const whiteMove = moves[i];
        const blackMove = moves[i + 1] ? ` ${moves[i + 1]}` : "";
        formatted.push(`${moveNumber}. ${whiteMove}${blackMove}`);
    }

    return {
        raw: moves,
        pgnText: formatted.join(" ")
    };
}

// Listen for requests from popup.js
chrome.runtime.onMessage.addListener((request, sender, sendResponse) => {
    if (request.action === "getMoves") {
        sendResponse(scrapeLichessMoves());
    }
});