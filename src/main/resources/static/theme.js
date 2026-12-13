(function () {
    "use strict";

    const key = "surveyhub-theme";
    const root = document.documentElement;
    const page = location.pathname.split("/").pop()
        .replace(/\.html$/, "") || "index";

    root.dataset.themePage = page;

    let theme = "light";

    try {
        if (localStorage.getItem(key) === "dark") {
            theme = "dark";
        }
    } catch (error) {
    }

    root.dataset.theme = theme;

    function init() {
        const header = document.querySelector("header");

        if (!header || document.getElementById("themeToggle")) {
            return;
        }

        const target = header.querySelector(".header-inner") || header;

        if (target === header) {
            header.classList.add("theme-header");
        }

        const button = document.createElement("button");

        button.type = "button";
        button.id = "themeToggle";
        button.className = "theme-toggle";
        button.setAttribute("aria-label", "Темна тема");

        function render() {
            root.dataset.theme = theme;

            button.textContent = theme === "dark"
                ? "☀ Світла тема"
                : "☾ Темна тема";

            button.setAttribute(
                "aria-pressed",
                String(theme === "dark")
            );
        }

        button.addEventListener("click", function () {
            theme = theme === "dark" ? "light" : "dark";

            try {
                localStorage.setItem(key, theme);
            } catch (error) {
            }

            render();
        });

        window.addEventListener("storage", function (event) {
            if (event.key === key || event.key === null) {
                theme = event.newValue === "dark"
                    ? "dark"
                    : "light";

                render();
            }
        });

        target.appendChild(button);
        render();
    }

    if (document.readyState === "loading") {
        document.addEventListener(
            "DOMContentLoaded",
            init,
            { once: true }
        );
    } else {
        init();
    }
}());