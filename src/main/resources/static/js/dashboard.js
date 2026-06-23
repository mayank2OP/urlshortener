const token = localStorage.getItem("token");

if (!token) {
    window.location.href = "/login";
}

async function shortenUrl() {

    const longUrl =
        document.getElementById("longUrl").value.trim();

    if (!longUrl) {
        alert("Please enter a URL");
        return;
    }

    const response = await fetch(
        "/api/url/shorten",
        {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                longUrl: longUrl
            })
        }
    );

    if (!response.ok) {
        alert("Failed to shorten URL");
        return;
    }

    document.getElementById("longUrl").value = "";

    await loadUrls();
}

async function loadUrls() {

    const response = await fetch(
        "/api/url/my-urls",
        {
            headers: {
                "Authorization": "Bearer " + token
            }
        }
    );

    if (!response.ok) {
        alert("Unable to load URLs");
        return;
    }

    const urls = await response.json();

    const tbody =
        document.querySelector("#urlTable tbody");

    tbody.innerHTML = "";

    urls.forEach(url => {

        tbody.innerHTML += `
            <tr>

                <td class="long-url">
                    <a href="${url.longUrl}" target="_blank">
                        ${url.longUrl}
                    </a>
                </td>

                <td>
                    <a href="${url.shortUrl}" target="_blank">
                        ${url.shortUrl}
                    </a>
                </td>

                <td>
                    ${url.clickCount}
                </td>

                <td>

                    <button onclick="copyUrl('${url.shortUrl}')">
                        Copy
                    </button>

                    <button onclick="showAnalytics(${url.id})">
                        Analytics
                    </button>

                </td>

            </tr>
        `;
    });
}

function copyUrl(shortUrl) {

    navigator.clipboard.writeText(shortUrl);

    showToast("Short URL copied!");
}

async function showAnalytics(id) {

    const response = await fetch(
        `/api/url/analytics/${id}`,
        {
            headers: {
                "Authorization": "Bearer " + token
            }
        }
    );

    if (!response.ok) {
        alert("Unable to load analytics");
        return;
    }

    const analytics = await response.json();

    document.getElementById("analyticsContent").innerHTML = `
        <p><strong>Clicks:</strong> ${analytics.clickCount}</p>

        <p><strong>Created:</strong><br>
        ${analytics.createdAt}</p>

        <p><strong>Last Accessed:</strong><br>
        ${analytics.lastAccessed ?? "Never"}</p>

        <p><strong>Expiry Date:</strong><br>
        ${analytics.expiryDate ?? "No Expiry"}</p>
    `;

    document.getElementById("analyticsModal")
        .style.display = "flex";
}

function closeModal() {

    document.getElementById("analyticsModal")
        .style.display = "none";
}

window.onclick = function(event) {

    const modal =
        document.getElementById("analyticsModal");

    if (event.target === modal) {
        closeModal();
    }
};

function showToast(message) {

    const toast =
        document.createElement("div");

    toast.className = "toast";

    toast.innerText = message;

    document.body.appendChild(toast);

    setTimeout(() => {
        toast.remove();
    }, 2000);
}

function logout() {

    localStorage.removeItem("token");

    window.location.href = "/login";
}

window.onload = () => {
    loadUrls();
};

window.addEventListener("focus", () => {
    loadUrls();
});