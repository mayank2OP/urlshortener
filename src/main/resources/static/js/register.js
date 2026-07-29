const registerForm = document.getElementById("registerForm");
const registerMessage = document.getElementById("formMessage");

function showMessage(message, type = "error") {
    registerMessage.textContent = message;
    registerMessage.classList.toggle("success", type === "success");
    registerMessage.hidden = false;
}

function setSubmitting(isSubmitting) {
    const button = registerForm.querySelector("button[type='submit']");
    button.disabled = isSubmitting;
    button.querySelector(".button-label").textContent = isSubmitting ? "Creating account…" : "Create account";
}

registerForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    registerMessage.hidden = true;

    if (!registerForm.reportValidity()) {
        return;
    }

    setSubmitting(true);

    try {
        const response = await fetch("/auth/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                name: document.getElementById("name").value.trim(),
                email: document.getElementById("email").value.trim(),
                password: document.getElementById("password").value
            })
        });

        if (!response.ok) {
            let message = "We could not create your account. Please review your details.";
            try {
                const error = await response.json();
                message = error.message || error.error || message;
            } catch (_) {
                // Keep the helpful default when the server has no JSON error body.
            }
            showMessage(message);
            return;
        }

        showMessage("Account created. Taking you to sign in…", "success");
        setTimeout(() => window.location.assign("/login"), 900);
    } catch (_) {
        showMessage("We could not reach LinkForge. Check your connection and try again.");
    } finally {
        setSubmitting(false);
    }
});
