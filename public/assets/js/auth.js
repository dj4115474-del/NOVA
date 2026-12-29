(function () {
    "use strict";

    const root = document.documentElement;

    const themeToggle =
        document.getElementById("themeToggle");

    const themeIcon =
        document.getElementById("themeIcon");

    const emailForm =
        document.getElementById("emailForm");

    const otpForm =
        document.getElementById("otpForm");

    const emailInput =
        document.getElementById("email");

    const otpInput =
        document.getElementById("otp");

    const sendButton =
        document.getElementById("sendButton");

    const verifyButton =
        document.getElementById("verifyButton");

    const resendButton =
        document.getElementById("resendButton");

    const backButton =
        document.getElementById("backButton");

    const emailMessage =
        document.getElementById("emailMessage");

    const otpMessage =
        document.getElementById("otpMessage");

    const sentEmail =
        document.getElementById("sentEmail");

    const timer =
        document.getElementById("timer");

    const authTitle =
        document.getElementById("authTitle");

    const authDescription =
        document.getElementById("authDescription");

    let countdown = null;
    let currentEmail = "";

    const savedTheme =
        localStorage.getItem("nova-theme");

    if (savedTheme === "light") {
        root.setAttribute("data-theme", "light");
    }

    function updateTheme() {
        const light =
            root.getAttribute("data-theme") === "light";

        if (themeIcon) {
            themeIcon.textContent =
                light ? "☾" : "☼";
        }

        themeToggle?.setAttribute(
            "aria-label",
            light
                ? "Switch to dark theme"
                : "Switch to light theme"
        );
    }

    updateTheme();

    themeToggle?.addEventListener(
        "click",
        function () {
            const light =
                root.getAttribute("data-theme") === "light";

            if (light) {
                root.removeAttribute("data-theme");
                localStorage.setItem(
                    "nova-theme",
                    "dark"
                );
            } else {
                root.setAttribute(
                    "data-theme",
                    "light"
                );

                localStorage.setItem(
                    "nova-theme",
                    "light"
                );
            }

            updateTheme();
        }
    );

    function showMessage(element, message, type) {
        if (!element) return;

        element.textContent = message;
        element.className = "message";

        if (type) {
            element.classList.add(type);
        }
    }

    function setButtonLoading(button, loading, text) {
        if (!button) return;

        button.disabled = loading;

        const label =
            button.querySelector("span:first-child");

        if (label) {
            label.textContent =
                loading ? "Please wait…" : text;
        }
    }

    function startCountdown(seconds) {
        clearInterval(countdown);

        let remaining = seconds;

        resendButton.disabled = true;

        function update() {
            const minutes =
                Math.floor(remaining / 60);

            const secs =
                remaining % 60;

            timer.textContent =
                String(minutes).padStart(2, "0") +
                ":" +
                String(secs).padStart(2, "0");

            if (remaining <= 0) {
                clearInterval(countdown);
                resendButton.disabled = false;
                timer.textContent = "Expired";
                return;
            }

            remaining--;
        }

        update();

        countdown =
            setInterval(update, 1000);
    }

    async function sendOtp() {
        const email =
            emailInput.value.trim().toLowerCase();

        if (!email) {
            showMessage(
                emailMessage,
                "Enter your email address.",
                "error"
            );
            return;
        }

        setButtonLoading(
            sendButton,
            true,
            "Continue"
        );

        showMessage(
            emailMessage,
            "",
            ""
        );

        try {
            const body =
                new URLSearchParams();

            body.set("email", email);

            const response =
                await fetch(
                    "/api/auth/send-otp.php",
                    {
                        method: "POST",
                        headers: {
                            "Content-Type":
                                "application/x-www-form-urlencoded"
                        },
                        body
                    }
                );

            const data =
                await response.json();

            if (!response.ok || !data.success) {
                throw new Error(
                    data.message ||
                    "Unable to send verification code."
                );
            }

            currentEmail = email;

            sentEmail.textContent = email;

            emailForm.classList.add("hidden");
            otpForm.classList.remove("hidden");

            authTitle.textContent =
                "Check your inbox.";

            authDescription.textContent =
                "Enter the 6-digit code we sent to your email.";

            startCountdown(
                Number(data.expires_in || 600)
            );

            setTimeout(function () {
                otpInput.focus();
            }, 100);

        } catch (error) {
            showMessage(
                emailMessage,
                error.message,
                "error"
            );
        } finally {
            setButtonLoading(
                sendButton,
                false,
                "Continue"
            );
        }
    }

    async function verifyOtp() {
        const otp =
            otpInput.value.trim();

        if (!/^\d{6}$/.test(otp)) {
            showMessage(
                otpMessage,
                "Enter the 6-digit verification code.",
                "error"
            );
            return;
        }

        setButtonLoading(
            verifyButton,
            true,
            "Verify & continue"
        );

        showMessage(
            otpMessage,
            "",
            ""
        );

        try {
            const body =
                new URLSearchParams();

            body.set("email", currentEmail);
            body.set("otp", otp);

            const response =
                await fetch(
                    "/api/auth/verify-otp.php",
                    {
                        method: "POST",
                        headers: {
                            "Content-Type":
                                "application/x-www-form-urlencoded"
                        },
                        body
                    }
                );

            const data =
                await response.json();

            if (!response.ok || !data.success) {
                throw new Error(
                    data.message ||
                    "Verification failed."
                );
            }

            showMessage(
                otpMessage,
                "Verified. Opening NOVA…",
                "success"
            );

            window.location.href =
                data.redirect || "/dashboard.php";

        } catch (error) {
            showMessage(
                otpMessage,
                error.message,
                "error"
            );

            setButtonLoading(
                verifyButton,
                false,
                "Verify & continue"
            );
        }
    }

    async function resendOtp() {
        if (!currentEmail) return;

        resendButton.disabled = true;

        showMessage(
            otpMessage,
            "Sending a new code…",
            ""
        );

        try {
            const body =
                new URLSearchParams();

            body.set("email", currentEmail);

            const response =
                await fetch(
                    "/api/auth/send-otp.php",
                    {
                        method: "POST",
                        headers: {
                            "Content-Type":
                                "application/x-www-form-urlencoded"
                        },
                        body
                    }
                );

            const data =
                await response.json();

            if (!response.ok || !data.success) {
                throw new Error(
                    data.message ||
                    "Unable to resend the code."
                );
            }

            showMessage(
                otpMessage,
                "A new verification code was sent.",
                "success"
            );

            otpInput.value = "";

            startCountdown(
                Number(data.expires_in || 600)
            );

            otpInput.focus();

        } catch (error) {
            showMessage(
                otpMessage,
                error.message,
                "error"
            );

            resendButton.disabled = false;
        }
    }

    emailForm?.addEventListener(
        "submit",
        function (event) {
            event.preventDefault();
            sendOtp();
        }
    );

    otpForm?.addEventListener(
        "submit",
        function (event) {
            event.preventDefault();
            verifyOtp();
        }
    );

    resendButton?.addEventListener(
        "click",
        resendOtp
    );

    backButton?.addEventListener(
        "click",
        function () {
            clearInterval(countdown);

            otpForm.classList.add("hidden");
            emailForm.classList.remove("hidden");

            authTitle.textContent =
                "Welcome back.";

            authDescription.textContent =
                "Sign in with your email to continue to your NOVA account.";

            showMessage(otpMessage, "", "");

            otpInput.value = "";
            emailInput.focus();
        }
    );

    otpInput?.addEventListener(
        "input",
        function () {
            otpInput.value =
                otpInput.value
                    .replace(/\D/g, "")
                    .slice(0, 6);
        }
    );
})();
