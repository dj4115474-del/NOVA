
(function () {

    "use strict";


    const root =
        document.documentElement;

    const themeToggle =
        document.getElementById("themeToggle");

    const menuToggle =
        document.getElementById("menuToggle");

    const mobileMenu =
        document.getElementById("mobileMenu");

    const copyCode =
        document.getElementById("copyCode");

    const copyMessage =
        document.getElementById("copyMessage");


    /* THEME */

    const savedTheme =
        localStorage.getItem("nova-theme");


    if (savedTheme === "light") {

        root.setAttribute(
            "data-theme",
            "light"
        );

    }


    function updateThemeIcon() {

        if (!themeToggle) {
            return;
        }


        const isLight =
            root.getAttribute("data-theme") === "light";


        const icon =
            themeToggle.querySelector(
                ".theme-icon"
            );


        if (icon) {

            icon.textContent =
                isLight ? "☾" : "☼";

        }


        themeToggle.setAttribute(
            "aria-label",
            isLight
                ? "Switch to dark theme"
                : "Switch to light theme"
        );

    }


    updateThemeIcon();


    themeToggle?.addEventListener(
        "click",
        function () {

            const isLight =
                root.getAttribute("data-theme") === "light";


            if (isLight) {

                root.removeAttribute(
                    "data-theme"
                );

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


            updateThemeIcon();

        }
    );


    /* MOBILE MENU */

    menuToggle?.addEventListener(
        "click",
        function () {

            mobileMenu?.classList.toggle(
                "open"
            );

        }
    );


    mobileMenu
        ?.querySelectorAll("a")
        .forEach(function (link) {

            link.addEventListener(
                "click",
                function () {

                    mobileMenu.classList.remove(
                        "open"
                    );

                }
            );

        });


    /* REFERRAL CODE */

    copyCode?.addEventListener(
        "click",
        async function () {

            const code =
                "NOVA-7K29X";


            try {

                await navigator.clipboard.writeText(
                    code
                );


                if (copyMessage) {

                    copyMessage.textContent =
                        "Referral code copied.";

                    setTimeout(
                        function () {

                            copyMessage.textContent =
                                "";

                        },
                        2200
                    );

                }

            } catch (error) {

                if (copyMessage) {

                    copyMessage.textContent =
                        code;

                }

            }

        }
    );


    /* SCROLL REVEAL */

    const revealItems =
        document.querySelectorAll(
            ".step-card, .network-panel, .feature-copy, .phone-card"
        );


    if (
        "IntersectionObserver"
        in window
    ) {

        const observer =
            new IntersectionObserver(
                function (entries) {

                    entries.forEach(
                        function (entry) {

                            if (
                                entry.isIntersecting
                            ) {

                                entry.target.style.opacity =
                                    "1";

                                entry.target.style.transform =
                                    "translateY(0)";

                                observer.unobserve(
                                    entry.target
                                );

                            }

                        }
                    );

                },
                {
                    threshold: 0.08
                }
            );


        revealItems.forEach(
            function (item) {

                item.style.opacity =
                    "0";

                item.style.transform =
                    "translateY(18px)";

                item.style.transition =
                    "opacity .7s ease, transform .7s ease";

                observer.observe(
                    item
                );

            }
        );

    }


})();

