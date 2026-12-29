<?php
declare(strict_types=1);
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#070807">
    <title>NOVA — Sign in</title>
    <link rel="stylesheet" href="assets/css/auth.css">
</head>
<body>

<div class="auth-glow glow-one"></div>
<div class="auth-glow glow-two"></div>

<header class="auth-header">
    <a href="/" class="brand">
        <span class="brand-mark">N</span>
        <span class="brand-name">NOVA</span>
    </a>

    <button
        class="theme-toggle"
        id="themeToggle"
        type="button"
        aria-label="Toggle theme"
    >
        <span id="themeIcon">☼</span>
    </button>
</header>

<main class="auth-main">

    <section class="auth-shell">

        <div class="auth-intro">
            <div class="eyebrow">
                <span class="status-dot"></span>
                NOVA NETWORK
            </div>

            <h1 id="authTitle">
                Welcome back.
            </h1>

            <p id="authDescription">
                Sign in with your email to continue to your NOVA account.
            </p>
        </div>

        <div class="auth-card">

            <form id="emailForm" class="auth-form">

                <label for="email">
                    Email address
                </label>

                <div class="input-wrap">
                    <span class="input-icon">@</span>

                    <input
                        id="email"
                        name="email"
                        type="email"
                        autocomplete="email"
                        placeholder="you@example.com"
                        maxlength="190"
                        required
                    >
                </div>

                <button
                    type="submit"
                    class="primary-button"
                    id="sendButton"
                >
                    <span>Continue</span>
                    <span>↗</span>
                </button>

                <div
                    class="message"
                    id="emailMessage"
                    aria-live="polite"
                ></div>

            </form>


            <form
                id="otpForm"
                class="auth-form hidden"
            >

                <button
                    type="button"
                    class="back-button"
                    id="backButton"
                >
                    ← Change email
                </button>

                <div class="otp-sent">
                    <span class="mail-icon">✉</span>

                    <div>
                        <strong>Code sent</strong>
                        <span id="sentEmail"></span>
                    </div>
                </div>

                <label for="otp">
                    Verification code
                </label>

                <input
                    id="otp"
                    name="otp"
                    class="otp-input"
                    type="text"
                    inputmode="numeric"
                    autocomplete="one-time-code"
                    maxlength="6"
                    placeholder="000000"
                    required
                >

                <div class="otp-meta">
                    <span id="timer">10:00</span>

                    <button
                        type="button"
                        id="resendButton"
                        disabled
                    >
                        Resend code
                    </button>
                </div>

                <button
                    type="submit"
                    class="primary-button"
                    id="verifyButton"
                >
                    <span>Verify & continue</span>
                    <span>↗</span>
                </button>

                <div
                    class="message"
                    id="otpMessage"
                    aria-live="polite"
                ></div>

            </form>

        </div>

        <div class="auth-footer">
            <span>Secure email authentication</span>
            <span>•</span>
            <span>NOVA Network</span>
        </div>

    </section>

</main>

<script src="assets/js/auth.js"></script>

</body>
</html>
