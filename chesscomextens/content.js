const selector = "#live-game-tab-scroll-container > wc-mode-swap-move-list > wc-simple-move-list > div > div.main-line-row.move-list-row.dark-row > div.node.black-move.main-line-ply > span > span";

function extractElement() {
    const element = document.querySelector(selector);
    if (element) {
        console.log("Extracted Move:", element.textContent.trim());
        return true;
    }
    return false;
}

// Watch for changes on the page until the move list renders
const observer = new MutationObserver(() => {
    if (extractElement()) {
        observer.disconnect(); // Stop watching once found
    }
});

// Start observing if the element isn't already there
if (!extractElement()) {
    observer.observe(document.body, {
        childList: true,
        subtree: true
    });
}