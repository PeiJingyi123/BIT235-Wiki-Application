

(function () {
    "use strict";

    function showError(message, errorElement, field) {
        if (errorElement) {
            errorElement.textContent = message;
        }
        if (field) {
            field.focus();
        }
    }

    function clearErrorOnInput(form, errorElement) {
        form.addEventListener("input", function () {
            if (errorElement) {
                errorElement.textContent = "";
            }
        });
    }

    var loginForm = document.getElementById("loginForm");
    if (loginForm) {
        var loginError = document.getElementById("loginJsError");
        clearErrorOnInput(loginForm, loginError);

        loginForm.addEventListener("submit", function (event) {
            var username = loginForm.elements["username"].value.trim();
            var password = loginForm.elements["password"].value;

            if (!username) {
                event.preventDefault();
                showError("Please enter your username.", loginError, loginForm.elements["username"]);
            } else if (!password) {
                event.preventDefault();
                showError("Please enter your password.", loginError, loginForm.elements["password"]);
            }
        });
    }

    var articleForm = document.getElementById("articleForm");
    if (articleForm) {
        var articleError = document.getElementById("articleJsError");
        clearErrorOnInput(articleForm, articleError);

        articleForm.addEventListener("submit", function (event) {
            var title = articleForm.elements["title"].value.trim();
            var categoryId = articleForm.elements["categoryId"].value;
            var content = articleForm.elements["content"].value.trim();

            if (title.length < 3) {
                event.preventDefault();
                showError("Title must be at least 3 characters.", articleError, articleForm.elements["title"]);
            } else if (!categoryId) {
                event.preventDefault();
                showError("Please choose a category.", articleError, articleForm.elements["categoryId"]);
            } else if (content.length < 10) {
                event.preventDefault();
                showError("Content must be at least 10 characters.", articleError, articleForm.elements["content"]);
            }
        });
    }

    function checkPasswordMatch(formId, errorId) {
        var form = document.getElementById(formId);
        if (!form) return;
        var error = document.getElementById(errorId);
        clearErrorOnInput(form, error);
        form.addEventListener("submit", function (event) {
            var u = form.elements["username"].value.trim();
            var p = form.elements["password"].value;
            var c = form.elements["confirmPassword"].value;
            if (u.length < 3) {
                event.preventDefault();
                showError("Username must be at least 3 characters.", error, form.elements["username"]);
            } else if (p.length < 4) {
                event.preventDefault();
                showError("Password must be at least 4 characters.", error, form.elements["password"]);
            } else if (p !== c) {
                event.preventDefault();
                showError("Passwords do not match.", error, form.elements["confirmPassword"]);
            }
        });
    }
    checkPasswordMatch("registerForm", "registerJsError");
    checkPasswordMatch("adminAccountForm", "adminAccountJsError");

    var categoryForm = document.getElementById("categoryForm");
    if (categoryForm) {
        var categoryError = document.getElementById("categoryJsError");
        clearErrorOnInput(categoryForm, categoryError);

        categoryForm.addEventListener("submit", function (event) {
            var name = categoryForm.elements["name"].value.trim();
            if (name.length < 2) {
                event.preventDefault();
                showError("Category name must be at least 2 characters.", categoryError, categoryForm.elements["name"]);
            }
        });
    }
})();
