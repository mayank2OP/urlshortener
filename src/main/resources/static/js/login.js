const loginForm = document.getElementById("loginForm");
const loginMessage = document.getElementById("formMessage");

function showMessage(message) {
    loginMessage.textContent = message;
    loginMessage.hidden = false;
}

function setSubmitting(isSubmitting) {
    const button = loginForm.querySelector("button[type='submit']");
    button.disabled = isSubmitting;
    button.querySelector(".button-label").textContent = isSubmitting ? "Signing in…" : "Sign in";
}

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    loginMessage.hidden = true;

    if (!loginForm.reportValidity()) {
        return;
    }

    setSubmitting(true);

    try {
        const response = await fetch("/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                email: document.getElementById("email").value.trim(),
                password: document.getElementById("password").value
            })
        });

        if (!response.ok) {
            let message = "That email and password combination was not recognized.";
            try {
                const error = await response.json();
                message = error.message || error.error || message;
            } catch (_) {
                // Keep the helpful default when the server has no JSON error body.
            }
            showMessage(message);
            return;
        }

        const data = await response.json();
        localStorage.setItem("token", data.token);
        window.location.assign("/dashboard");
    } catch (_) {
        showMessage("We could not reach LinkForge. Check your connection and try again.");
    } finally {
        setSubmitting(false);
    }
});
