const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");
const accountMessage = document.getElementById("accountMessage");

function showMessage(message, isError) {
    accountMessage.textContent = message;
    accountMessage.classList.toggle("text-red-600", isError);
    accountMessage.classList.toggle("text-emerald-700", !isError);
}

document.getElementById("createAccountButton").addEventListener("click", function () {
    loginForm.classList.add("hidden");
    registerForm.classList.remove("hidden");
    accountMessage.textContent = "";
});

document.getElementById("showLoginButton").addEventListener("click", function () {
    registerForm.classList.add("hidden");
    loginForm.classList.remove("hidden");
    accountMessage.textContent = "";
});

registerForm.addEventListener("submit", function (event) {
    const password = document.getElementById("registerPassword").value;
    const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@#$%^&+=]).{8,}$/;
    if (!registerForm.reportValidity()) {
        event.preventDefault();
    } else if (!passwordPattern.test(password)) {
        event.preventDefault();
        showMessage("Use 8+ characters with uppercase, lowercase, a number, and a special character.", true);
    }
});

loginForm.addEventListener("submit", function (event) {
    if (!loginForm.reportValidity()) event.preventDefault();
});

const status = new URLSearchParams(window.location.search);
if (status.get("registered") === "true") showMessage("Account created. You can now sign in.", false);
if (status.get("loggedOut") === "true") showMessage("You have been signed out.", false);
if (status.get("error") === "exists") showMessage("An account with this email already exists.", true);
if (status.get("error") === "login") showMessage("Email or password is incorrect.", true);
if (status.get("error") === "invalid") showMessage("Check your details and password requirements.", true);
