# BIT235 Wiki Application - Part B

Spring Boot MVC wiki-style web application with Thymeleaf views, H2 database,
BCrypt password hashing, session-based admin access, and a full CRUD workflow.

## How to run (VS Code)

1. Open this folder in Visual Studio Code (`File > Open Folder...`).
2. Make sure Java 21 is installed. Maven is not required if you use the
   included Maven wrapper; otherwise use your own Maven installation.
3. Run the app in either way:
   - In VS Code: open `WikiApplication.java` and click **Run** above `main`, or
   - Terminal: `mvn spring-boot:run` (or `.\mvnw spring-boot:run` if a wrapper is present)
4. Open a browser at: http://localhost:8080

The H2 database is in-memory and seeded automatically on startup, so the
application works immediately after extraction - no SQL setup needed.

## Test accounts

| Username | Password    | Notes                                  |
|----------|-------------|----------------------------------------|
| 1        | 1           | Required test account (password hashed)|
| admin    | admin123    | Main demo admin                        |
| webmaster| wiki2026    | Secondary admin                        |

Passwords are stored only as BCrypt hashes. The `1`/`1` account is for
testing/marking only and would be removed in production.

## Project structure (MVC layering)

```
src/main/java/edu/bit235/wiki/
  WikiApplication.java          Application entry point
  config/
    AdminAuthInterceptor.java   Checks session before /admin/** pages
    WebConfig.java              Registers the interceptor
  controller/
    LoginController.java        Login / logout
    HomeController.java         Home page with recent articles
    ArticleController.java      Public article list + detail
    CategoryController.java     Public category list + detail
    AdminController.java        Admin console and all CRUD workflows
  model/
    Admin.java                  Admin entity (username + BCrypt hash)
    Category.java               Category entity (one-to-many articles)
    Article.java                Article entity (many-to-one category)
  repository/
    AdminRepository.java        Data access for admins
    CategoryRepository.java     Data access for categories
    ArticleRepository.java      Data access for articles
  service/
    AdminService.java           Authentication + hashing
    CategoryService.java        Category business logic + validation
    ArticleService.java         Article CRUD + validation
    DataInitializer.java        Seeds the in-memory database on startup

src/main/resources/
  templates/                    Thymeleaf views (incl. admin/ subfolder)
  static/css/style.css          External stylesheet
  static/js/validation.js       JavaScript form validation
  static/images/logo.png        Logo image

src/test/java/edu/bit235/wiki/
  AdminServiceTest.java         Password hashing + login validation tests
  ArticleServiceTest.java       Article CRUD + preview validation tests
```

## Request flow (for the Week 13/14 demonstration)

`Browser -> DispatcherServlet -> Controller -> Service -> Repository -> H2 -> Model -> Thymeleaf -> HTML`

Example: clicking **Read more** on an article sends `GET /articles/5`.
`ArticleController.detail()` asks `ArticleService.findById(5)`, which calls
`ArticleRepository.findById(5)`. The returned `Article` is added to the Model
and `article-detail.html` renders it.

Example: creating an article uses a two-step form:
`GET /admin/articles/new` (form) -> `POST /admin/articles/new` (confirmation
page) -> `POST /admin/articles/save` (Service calls Repository.save).
The same confirm-then-save pattern is used for delete.

Admin access is enforced by `AdminAuthInterceptor`, which checks the
`loggedInAdmin` session flag for every `/admin/**` URL and redirects to
`/login` when the flag is missing.

## Tests

Run `mvn test`. Five JUnit tests are included (password hashing, login
validation, article creation with category relationship, admin registration,
and input validation).

## Before submitting

- Add your GitHub repository link to the Word template.
- The footer already shows the web master's name (`Pei Jingyi`) on every page,
  set in `templates/fragments.html`. Change it there if the name ever needs updating.
- Fill in your student ID in the Word template (first and last name are already filled in).
- The screenshots listed in the Word template are already captured and inserted.
- Zip the whole project folder but **exclude** `target/` and generated files.
