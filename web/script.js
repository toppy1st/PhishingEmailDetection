async function analyzeEmail() {

    const email = document.getElementById("email").value;
    const status = document.getElementById("status");
    const button = document.getElementById("analyze");

    if (!email.trim()) {
        status.textContent = "Please enter an email first.";
        return;
    }

    button.disabled = true;
    status.textContent = "Analyzing email...";

    try {
        const response = await fetch("/analyze", {
            method: "POST",
            headers: {
                "Content-Type": "text/plain"
            },
            body: email
        });

        if (!response.ok) {
            throw new Error("Server error");
        }

        const data = await response.json();

        showResult("bayesResult", data.bayes);
        showResult("keywordResult", data.keyword);
        document.getElementById("confidence").textContent =
            "Model confidence: " + data.confidence + "%";

        status.textContent =
            "Analysis complete. Words analyzed: " + data.words;

    } catch (error) {
        status.textContent =
            "Unable to connect to the Java server.";
    } finally {
        button.disabled = false;
    }
}

function showResult(id, result) {

    const element = document.getElementById(id);

    element.textContent = result;

    element.className = result === "Phishing"
        ? "phishing"
        : "legitimate";
}