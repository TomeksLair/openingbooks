document.addEventListener("DOMContentLoaded", () => {
    const output = document.getElementById("output");
    const copyBtn = document.getElementById("copyBtn");
    const status = document.getElementById("status");

    chrome.tabs.query({active: true, currentWindow: true}, (tabs) => {
        const tab = tabs[0];
        if (!tab || !tab.url.includes("lichess.org")) {
            output.value = "Open a Lichess game or analysis page first.";
            return;
        }

        chrome.tabs.sendMessage(tab.id, {action: "getMoves"}, (response) => {
            if (chrome.runtime.lastError || !response) {
                output.value = "Could not connect. Try refreshing the Lichess page.";
                return;
            }
            output.value = response.error ? response.error : response.pgnText;
            fetch("http://localhost:7070/pgn/?pgn=" + response.pgnText, {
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
        });

    });

    copyBtn.addEventListener("click", () => {
        navigator.clipboard.writeText(output.value).then(() => {
            status.textContent = "Copied to clipboard!";
            setTimeout(() => (status.textContent = ""), 2000);
        });
    });
});

