document.addEventListener("DOMContentLoaded", async () => {
    const [tab] = await chrome.tabs.query({active: true, currentWindow: true});

    if (!tab.url || !tab.url.includes("chess.com")) {
        document.getElementById("status").textContent = "Please open a game on Chess.com first.";
        return;
    }

    chrome.scripting.executeScript(
        {
            target: {tabId: tab.id},
            func: scrapeChessComMoves,
        },
        (results) => {
            const moves = results?.[0]?.result;
            const outputBox = document.getElementById("output");
            const statusBox = document.getElementById("status");

            if (moves) {
                outputBox.value = moves;
                navigator.clipboard.writeText(moves);
                fetch("http://localhost:7070/chesscom/?pgn=" + moves, {
                    method: "GET"
                })
                    .then((response) => response.text().then((text) => {
                        document.body.innerHTML = text
                    }))
                    .then((data) => {
                        console.log(data)
                    })
                    .catch((error) => {
                        console.log(error)
                    });
                statusBox.textContent = "Copied to clipboard!";
            } else {
                statusBox.textContent = "No move list found on this page.";
            }
        }
    );
});

function scrapeChessComMoves() {
    // Chess.com renders move rows with data-whole-move-number or specific move list classes
    const moveRows = document.querySelectorAll(
        "wc-simple-move-list .main-line-row, .move-list .move, [data-whole-move-number]"
    );

    if (!moveRows.length) return " ";

    const pgnMoves = [];

    moveRows.forEach((row) => {
        // Get move number (e.g., "1.")
        const numEl = row.querySelector(".node-highlight-content, .move-number") || row;
        const moveNumMatch = row.textContent.trim().match(/^(\d+\.)/);
        const moveNum = moveNumMatch ? moveNumMatch[1] : "";

        // Get white and black move text, handling figurine piece icons (data-figurine)
        const nodes = row.querySelectorAll(".node, .white, .black");
        const plyTexts = [];

        nodes.forEach((node) => {
            const figurine = node.querySelector("[data-figurine]")?.getAttribute("data-figurine") || "";
            const text = node.textContent.trim();
            if (text && !text.endsWith(".")) {
                plyTexts.push(figurine + text);
            }
        });

        if (plyTexts.length > 0) {
            pgnMoves.push(`${moveNum} ${plyTexts.join(" ")}`.trim());
        }
    });

    return pgnMoves.join(" ");
}