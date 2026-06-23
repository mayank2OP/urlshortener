const form =
    document.getElementById("registerForm");

form.addEventListener("submit", async (e) => {

    e.preventDefault();

    const name =
        document.getElementById("name").value.trim();

    const email =
        document.getElementById("email").value.trim();

    const password =
        document.getElementById("password").value.trim();

    try {

        const response = await fetch(
            "/auth/register",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    name,
                    email,
                    password
                })
            }
        );

		if (!response.ok) {

		    const error = await response.json();

		    alert(error.message || error.error);

		    return;
		}

        alert("Registration successful!");

        window.location.href = "/login";

    } catch (error) {

        alert("Something went wrong. Please try again.");

        console.error(error);
    }

});