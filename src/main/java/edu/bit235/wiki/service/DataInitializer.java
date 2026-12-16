package edu.bit235.wiki.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import edu.bit235.wiki.model.Admin;
import edu.bit235.wiki.model.Article;
import edu.bit235.wiki.model.Category;
import edu.bit235.wiki.model.User;
import edu.bit235.wiki.repository.AdminRepository;
import edu.bit235.wiki.repository.ArticleRepository;
import edu.bit235.wiki.repository.CategoryRepository;
import edu.bit235.wiki.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final AdminService adminService;
    private final UserService userService;

    public DataInitializer(AdminRepository adminRepository,
                           CategoryRepository categoryRepository,
                           ArticleRepository articleRepository,
                           UserRepository userRepository,
                           AdminService adminService,
                           UserService userService) {
        this.adminRepository = adminRepository;
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.adminService = adminService;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {

        if (adminRepository.count() > 0) {
            return;
        }

        adminRepository.save(new Admin("admin", adminService.hashPassword("admin123")));
        adminRepository.save(new Admin("1", adminService.hashPassword("1")));
        adminRepository.save(new Admin("webmaster", adminService.hashPassword("wiki2026")));
        adminRepository.save(new Admin("danny", adminService.hashPassword("danny123")));
        adminRepository.save(new Admin("eric", adminService.hashPassword("eric123")));

        userRepository.save(new User("richard", userService.hashPassword("password123")));
        userRepository.save(new User("Pei Jingyi", userService.hashPassword("password123")));

        Category java = categoryRepository.save(new Category("Java Programming",
                "Core Java, object-oriented design and language fundamentals."));
        Category spring = categoryRepository.save(new Category("Spring Boot",
                "MVC, dependency injection, Thymeleaf and REST basics."));
        Category web = categoryRepository.save(new Category("Web Development",
                "HTML, CSS, JavaScript and browser-side validation."));
        Category db = categoryRepository.save(new Category("Databases",
                "Relational models, JPA repositories and H2."));

        articleRepository.save(new Article(
                "Introduction to Object-Oriented Programming",
                "Object-oriented programming (OOP) organises code around objects that combine data and behaviour. "
                        + "The four main pillars are encapsulation, inheritance, polymorphism and abstraction. "
                        + "Encapsulation hides internal state behind methods; inheritance lets a subclass reuse a parent's "
                        + "features; polymorphism allows one interface to represent different underlying forms; and abstraction "
                        + "exposes only the essential characteristics of an object. Java is a class-based OOP language, so "
                        + "almost everything you write lives inside a class.",
                java));

        articleRepository.save(new Article(
                "Spring MVC Request Flow Explained",
                "When a user clicks a link, the browser sends an HTTP request to the embedded Tomcat server. "
                        + "Spring's DispatcherServlet receives the request and looks for a Controller method whose mapping "
                        + "matches the URL. The Controller calls a Service, the Service calls a Repository to read or write "
                        + "data, and the result is placed into the Model. The Controller then returns a view name, and Thymeleaf "
                        + "renders the HTML with the model data before it is sent back to the browser.",
                spring));

        articleRepository.save(new Article(
                "Thymeleaf Fragments for Reusable Layout",
                "Thymeleaf fragments let you write a piece of HTML once and reuse it on many pages. Put the navigation bar and "
                        + "footer in a fragments.html file, mark each block with th:fragment, then include it with th:replace or "
                        + "th:insert. This keeps the header and navigation consistent across every page and means a single edit "
                        + "updates the whole site - a practical example of the DRY (Don't Repeat Yourself) principle.",
                spring));

        articleRepository.save(new Article(
                "HTML and JavaScript Form Validation",
                "Client-side validation improves user experience by catching simple mistakes before the form is submitted. "
                        + "HTML5 attributes such as required, minlength and type=email handle the basics with no code. "
                        + "JavaScript adds custom checks, for example confirming that two password fields match or showing a "
                        + "friendly error message. Client-side validation can be bypassed, so the server must always repeat "
                        + "the same checks - this application validates again in the Service layer.",
                web));

        articleRepository.save(new Article(
                "Why We Hash Passwords",
                "Storing passwords as plain text is dangerous: anyone who reads the database immediately knows every user's "
                        + "password. A hash is a one-way function - you can turn a password into a hash, but not the other way round. "
                        + "BCrypt also adds a random salt, so two identical passwords produce different hashes and precomputed "
                        + "rainbow tables become useless. At login we hash the submitted password with the stored salt and compare "
                        + "the result with the stored hash.",
                db));

        articleRepository.save(new Article(
                "Spring Data JPA Repositories",
                "A Spring Data repository removes almost all boilerplate database code. By extending JpaRepository and declaring "
                        + "methods such as findByUsername or findTop5ByOrderByCreatedAtDesc, Spring generates the SQL at "
                        + "startup. Method parameters are passed as bound query parameters, which also protects against SQL "
                        + "injection. The Repository is used only by the Service layer, keeping the persistence details out of "
                        + "the controllers.",
                db));

        articleRepository.save(new Article(
                "Sessions: Remembering a Logged-In Admin",
                "HTTP is stateless, so the server does not remember you between requests. A session solves this: after a "
                        + "successful login the server creates a session and stores a flag such as loggedInAdmin. The session id "
                        + " travels in a cookie, and on each later request Spring finds the same session object. Admin pages check "
                        + "that flag and redirect to the login page when it is missing, which restricts access to authenticated "
                        + "users only.",
                web));
    }
}
