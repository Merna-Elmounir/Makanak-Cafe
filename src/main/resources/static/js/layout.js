document.addEventListener("DOMContentLoaded", function () {

    // Get Elements
    const sidebar = document.getElementById("sidebar");
    const sidebarToggle = document.getElementById("sidebarToggle");
    const themeToggle = document.getElementById("themeToggle");


    // =========================
    // 1. DARK / LIGHT MODE
    // =========================

    function updateThemeIcon(theme) {
        if (themeToggle) {
            themeToggle.textContent =
                theme === "dark" ? "☀" : "☾";
        }
    }

    // Load saved theme
    const savedTheme =
        localStorage.getItem("makanak-theme") || "light";

    document.documentElement.setAttribute(
        "data-theme",
        savedTheme
    );

    updateThemeIcon(savedTheme);

    // Change theme when clicked
    if (themeToggle) {

        themeToggle.addEventListener("click", function () {

            const currentTheme =
                document.documentElement.getAttribute("data-theme");

            const newTheme =
                currentTheme === "dark" ? "light" : "dark";

            document.documentElement.setAttribute(
                "data-theme",
                newTheme
            );

            localStorage.setItem(
                "makanak-theme",
                newTheme
            );

            updateThemeIcon(newTheme);

        });

    }


    // =========================
    // 2. SIDEBAR TOGGLE
    // =========================

    if (sidebar && sidebarToggle) {

        sidebarToggle.addEventListener("click", function () {

            if (window.innerWidth <= 768) {

                sidebar.classList.toggle("mobile-open");

            } else {

                sidebar.classList.toggle("collapsed");

            }

        });

    }


    // =========================
    // 3. CLOSE MOBILE SIDEBAR
    // =========================

    document.addEventListener("click", function (event) {

        if (
            window.innerWidth <= 768 &&
            sidebar &&
            sidebarToggle &&
            sidebar.classList.contains("mobile-open") &&
            !sidebar.contains(event.target) &&
            !sidebarToggle.contains(event.target)
        ) {

            sidebar.classList.remove("mobile-open");

        }

    });

});