const accountInitials = document.getElementById("accountInitials");
const accountButton = document.getElementById("accountButton");
const accountPanel = document.getElementById("accountPanel");
const accountPanelName = document.getElementById("accountPanelName");
const accountSignedIn = document.getElementById("accountSignedIn");
const adminReviewLink = document.getElementById("adminReviewLink");
const accountLoginLink = document.getElementById("accountLoginLink");
const accountLogoutForm = document.getElementById("accountLogoutForm");

accountButton.addEventListener("click", function () {
    const isOpen = !accountPanel.classList.contains("hidden");
    accountPanel.classList.toggle("hidden");
    accountButton.setAttribute("aria-expanded", String(!isOpen));
    accountPanel.setAttribute("aria-hidden", String(isOpen));
});

document.addEventListener("click", function (event) {
    if (!accountPanel.contains(event.target) && !accountButton.contains(event.target)) {
        accountPanel.classList.add("hidden");
        accountButton.setAttribute("aria-expanded", "false");
        accountPanel.setAttribute("aria-hidden", "true");
    }
});

fetch("account-info")
    .then(function (response) {
        if (!response.ok) {
            throw new Error("No signed-in account was found.");
        }
        return response.text();
    })
    .then(function (accountInfo) {
        const lines = accountInfo.split("\n");
        const username = lines[0].trim();
        const role = (lines[1] || "USER").trim();

        if (!username) {
            throw new Error("Account name is empty.");
        }

        const nameParts = username.split(/\s+/);
        let initials = nameParts[0].charAt(0);
        if (nameParts.length > 1) {
            initials += nameParts[nameParts.length - 1].charAt(0);
        }

        accountInitials.textContent = initials.toUpperCase();
        accountButton.title = role === "ADMIN" ? username + " (Admin)" : username;
        accountButton.setAttribute("aria-label", "Open account panel for " + username);
        accountPanelName.textContent = username;

        if (role === "ADMIN") {
            adminReviewLink.classList.remove("hidden");
        }
    })
    .catch(function () {
        accountInitials.textContent = "?";
        accountButton.title = "Sign in";
        accountPanelName.textContent = "Not signed in";
        accountSignedIn.classList.add("hidden");
        accountLogoutForm.classList.add("hidden");
        accountLoginLink.classList.remove("hidden");
    });
