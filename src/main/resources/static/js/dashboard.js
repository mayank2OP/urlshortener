const token = localStorage.getItem("token");

if (!token) {
    window.location.replace("/login");
}

const shortenForm = document.getElementById("shortenForm");
const longUrlInput = document.getElementById("longUrl");
const urlFormMessage = document.getElementById("urlFormMessage");
const tableBody = document.querySelector("#urlTable tbody");
const tableLoading = document.getElementById("tableLoading");
const tableWrapper = document.getElementById("tableWrapper");
const emptyState = document.getElementById("emptyState");
const modal = document.getElementById("analyticsModal");
const modalCloseButton = document.getElementById("closeModalButton");
let lastFocusedElement = null;

function authHeaders(extraHeaders = {}) {
    return {
        ...extraHeaders,
        "Authorization": `Bearer ${token}`
    };
}

function handleUnauthorized(response) {
    if (response.status === 401 || response.status === 403) {
        localStorage.removeItem("token");
        window.location.replace("/login");
        return true;
    }
    return false;
}

function showFormMessage(message) {
    urlFormMessage.textContent = message;
    urlFormMessage.hidden = false;
}

function showToast(message, type = "success") {
    const toast = document.createElement("div");
    toast.className = `toast${type === "error" ? " error" : ""}`;
    toast.textContent = message;
    document.getElementById("toastRegion").appendChild(toast);
    setTimeout(() => toast.remove(), 2600);
}

function formatDate(value) {
    if (!value) {
        return "Never";
    }
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return value;
    }
    return new Intl.DateTimeFormat(undefined, {
        dateStyle: "medium",
        timeStyle: "short"
    }).format(date);
}

function getHostname(value) {
    try {
        return new URL(value).hostname.replace(/^www\./, "");
    } catch (_) {
        return "Destination";
    }
}

function createLinkCell(url) {
    const cell = document.createElement("td");
    cell.className = "destination";

    const link = document.createElement("a");
    link.href = url.longUrl;
    link.target = "_blank";
    link.rel = "noopener noreferrer";
    link.textContent = url.longUrl;
    link.title = url.longUrl;

    const meta = document.createElement("span");
    meta.textContent = `${getHostname(url.longUrl)} · Added ${formatDate(url.createdAt)}`;

    cell.append(link, meta);
    return cell;
}

function createShortLinkCell(url) {
    const cell = document.createElement("td");
    const link = document.createElement("a");
    link.className = "short-link";
    link.href = url.shortUrl;
    link.target = "_blank";
    link.rel = "noopener noreferrer";
    link.textContent = url.shortUrl;
    link.title = url.shortUrl;
    cell.appendChild(link);
    return cell;
}

function createActionsCell(url) {
    const cell = document.createElement("td");
    cell.className = "row-actions";

    const copyButton = document.createElement("button");
    copyButton.type = "button";
    copyButton.className = "table-button";
    copyButton.textContent = "Copy";
    copyButton.addEventListener("click", () => copyUrl(url.shortUrl));

    const analyticsButton = document.createElement("button");
    analyticsButton.type = "button";
    analyticsButton.className = "table-button";
    analyticsButton.textContent = "Analytics";
    analyticsButton.addEventListener("click", () => showAnalytics(url.id, analyticsButton));

    cell.append(copyButton, analyticsButton);
    return cell;
}

function renderUrls(urls) {
    tableBody.replaceChildren();

    urls.forEach((url) => {
        const row = document.createElement("tr");
        const clicksCell = document.createElement("td");
        clicksCell.className = "click-count";
        clicksCell.textContent = Number(url.clickCount || 0).toLocaleString();
        row.append(createLinkCell(url), createShortLinkCell(url), clicksCell, createActionsCell(url));
        tableBody.appendChild(row);
    });

    const totalClicks = urls.reduce((sum, url) => sum + Number(url.clickCount || 0), 0);
    document.getElementById("totalLinks").textContent = urls.length.toLocaleString();
    document.getElementById("totalClicks").textContent = totalClicks.toLocaleString();
    document.getElementById("linkCountLabel").textContent = `${urls.length} ${urls.length === 1 ? "link" : "links"}`;
    tableLoading.hidden = true;
    emptyState.hidden = urls.length !== 0;
    tableWrapper.hidden = urls.length === 0;
}

async function loadUrls({ quiet = false } = {}) {
    if (!quiet) {
        tableLoading.hidden = false;
        tableWrapper.hidden = true;
        emptyState.hidden = true;
    }

    try {
        const response = await fetch("/api/url/my-urls", {
            headers: authHeaders()
        });

        if (handleUnauthorized(response)) {
            return;
        }
        if (!response.ok) {
            throw new Error("Unable to load URLs");
        }

        renderUrls(await response.json());
    } catch (_) {
        tableLoading.hidden = true;
        document.getElementById("linkCountLabel").textContent = "Unavailable";
        if (!quiet) {
            emptyState.hidden = false;
            emptyState.querySelector("h3").textContent = "We could not load your links";
            emptyState.querySelector("p").textContent = "Please check your connection and refresh the page.";
        }
        showToast("Could not refresh your links.", "error");
    }
}

shortenForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    urlFormMessage.hidden = true;

    let longUrl = longUrlInput.value.trim();
    if (longUrl && !/^https?:\/\//i.test(longUrl)) {
        longUrl = `https://${longUrl}`;
    }

    try {
        const parsedUrl = new URL(longUrl);
        if (!["http:", "https:"].includes(parsedUrl.protocol)) {
            throw new Error("Unsupported protocol");
        }
    } catch (_) {
        showFormMessage("Enter a valid web address, such as example.com/article.");
        longUrlInput.focus();
        return;
    }

    const button = shortenForm.querySelector("button[type='submit']");
    button.disabled = true;
    button.querySelector(".button-label").textContent = "Forging link…";

    try {
        const response = await fetch("/api/url/shorten", {
            method: "POST",
            headers: authHeaders({ "Content-Type": "application/json" }),
            body: JSON.stringify({ longUrl })
        });

        if (handleUnauthorized(response)) {
            return;
        }
        if (!response.ok) {
            let message = "We could not shorten that URL. Please try again.";
            try {
                const error = await response.json();
                message = error.message || error.error || message;
            } catch (_) {
                // Keep the default message when no JSON body is provided.
            }
            showFormMessage(message);
            return;
        }

        longUrlInput.value = "";
        showToast("Your new short link is ready.");
        await loadUrls({ quiet: true });
    } catch (_) {
        showFormMessage("We could not reach LinkForge. Check your connection and try again.");
    } finally {
        button.disabled = false;
        button.querySelector(".button-label").textContent = "Shorten link";
    }
});

async function copyUrl(shortUrl) {
    try {
        await navigator.clipboard.writeText(shortUrl);
        showToast("Short link copied.");
    } catch (_) {
        const fallback = document.createElement("textarea");
        fallback.value = shortUrl;
        fallback.setAttribute("readonly", "");
        fallback.style.position = "fixed";
        fallback.style.opacity = "0";
        document.body.appendChild(fallback);
        fallback.select();
        document.execCommand("copy");
        fallback.remove();
        showToast("Short link copied.");
    }
}

function addAnalyticsItem(label, value, primary = false) {
    const item = document.createElement("div");
    item.className = `analytics-item${primary ? " primary" : ""}`;
    const labelElement = document.createElement("span");
    labelElement.textContent = label;
    const valueElement = document.createElement("strong");
    valueElement.textContent = value;
    item.append(labelElement, valueElement);
    document.getElementById("analyticsContent").appendChild(item);
}

async function showAnalytics(id, trigger) {
    lastFocusedElement = trigger;
    modal.hidden = false;
    document.body.style.overflow = "hidden";
    document.getElementById("analyticsLoading").hidden = false;
    const content = document.getElementById("analyticsContent");
    content.hidden = true;
    content.replaceChildren();
    modalCloseButton.focus();

    try {
        const response = await fetch(`/api/url/analytics/${id}`, {
            headers: authHeaders()
        });

        if (handleUnauthorized(response)) {
            return;
        }
        if (!response.ok) {
            throw new Error("Unable to load analytics");
        }

        const analytics = await response.json();
        addAnalyticsItem("Total clicks", Number(analytics.clickCount || 0).toLocaleString(), true);
        addAnalyticsItem("Created", formatDate(analytics.createdAt));
        addAnalyticsItem("Last accessed", formatDate(analytics.lastAccessed));
        addAnalyticsItem("Expires", analytics.expiryDate ? formatDate(analytics.expiryDate) : "No expiry");
        document.getElementById("analyticsLoading").hidden = true;
        content.hidden = false;
    } catch (_) {
        closeModal();
        showToast("Could not load link analytics.", "error");
    }
}

function closeModal() {
    modal.hidden = true;
    document.body.style.overflow = "";
    if (lastFocusedElement) {
        lastFocusedElement.focus();
    }
}

modalCloseButton.addEventListener("click", closeModal);
modal.addEventListener("click", (event) => {
    if (event.target === modal) {
        closeModal();
    }
});
document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !modal.hidden) {
        closeModal();
    }
});

document.querySelector(".logout-button").addEventListener("click", () => {
    localStorage.removeItem("token");
    window.location.assign("/login");
});

loadUrls();
window.addEventListener("focus", () => loadUrls({ quiet: true }));
