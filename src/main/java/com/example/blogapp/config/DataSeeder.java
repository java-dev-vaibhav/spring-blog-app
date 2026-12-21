package com.example.blogapp.config;

import com.example.blogapp.model.*;
import com.example.blogapp.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Profile("dev")
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final TagRepository tags;
    private final PostRepository posts;
    private final CommentRepository comments;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, TagRepository tags, PostRepository posts,
                      CommentRepository comments, PasswordEncoder encoder) {
        this.users = users;
        this.tags = tags;
        this.posts = posts;
        this.comments = comments;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return; // seed only into an empty database

        // ---------- users ----------
        users.save(new User("Admin", "admin@blog.com", encoder.encode("admin123"), Role.ADMIN));
        User vaibhav = users.save(new User("Vaibhav", "vaibhav@blog.com", encoder.encode("password123"), Role.AUTHOR));
        User aarav = users.save(new User("Aarav", "aarav@blog.com", encoder.encode("password123"), Role.AUTHOR));
        User meera = users.save(new User("Meera", "meera@blog.com", encoder.encode("password123"), Role.AUTHOR));

        // ---------- posts (oldest first) ----------
        Post p1 = post("Getting Started with Spring Boot", vaibhav, 30,
                "A quick walkthrough of creating your first Spring Boot application.",
                "Spring Boot makes it easy to create stand-alone, production-grade Spring applications. "
                        + "In this post we create a project with Spring Initializr, add the web and Thymeleaf starters, "
                        + "and build a simple controller that returns a page.\n\n"
                        + "Key takeaways: auto-configuration removes most boilerplate, starters bundle related "
                        + "dependencies, and the embedded Tomcat server lets you run the app with a single command.",
                "java", "spring", "beginner");

        Post p2 = post("Understanding Spring Data JPA Relationships", aarav, 28,
                "One-to-many, many-to-many and self-referencing mappings explained.",
                "JPA lets you map object relationships to tables. A post has many comments (one-to-many), "
                        + "a post has many tags and a tag has many posts (many-to-many), and a comment can have a "
                        + "parent comment (self-reference).\n\n"
                        + "Remember: the side with mappedBy is the inverse side, and the side with the join column "
                        + "owns the relationship.",
                "java", "jpa", "database");

        Post p3 = post("PostgreSQL Tips for MySQL Developers", vaibhav, 26,
                "Differences you will notice when moving from MySQL to PostgreSQL.",
                "PostgreSQL uses double quotes for identifiers and single quotes for strings. It has SERIAL "
                        + "and identity columns instead of AUTO_INCREMENT, and the TEXT type has no practical length limit.\n\n"
                        + "Also note that the word \"user\" is reserved, so many projects name the table \"users\".",
                "postgresql", "database", "sql");

        Post p4 = post("Building REST APIs the Right Way", meera, 24,
                "Naming, status codes and pagination for clean REST APIs.",
                "Use nouns for resources (/posts, /comments), HTTP verbs for actions, and proper status codes: "
                        + "201 for created, 204 for deleted, 404 for missing resources.\n\n"
                        + "Always paginate list endpoints and let clients filter and sort using query parameters.",
                "java", "rest", "api");

        Post p5 = post("Thymeleaf Fragments and Reusable Layouts", aarav, 22,
                "Stop repeating your header and footer in every template.",
                "Fragments let you define a piece of markup once and include it anywhere using th:replace or "
                        + "th:insert. A recursive fragment can even render nested structures like threaded comments.",
                "thymeleaf", "frontend", "spring");

        Post p6 = post("Spring Security Basics: Authentication vs Authorization", meera, 20,
                "Who you are versus what you are allowed to do.",
                "Authentication answers \"who are you?\" and authorization answers \"what may you do?\". "
                        + "In Spring Security a SecurityFilterChain defines which URLs are public, which need a login, "
                        + "and which need a specific role.\n\n"
                        + "Never store plain-text passwords: hash them with BCrypt and let Spring compare the hashes.",
                "spring", "security", "java");

        Post p7 = post("Pagination, Sorting and Filtering with Specifications", vaibhav, 18,
                "Build dynamic queries with JPA Specifications.",
                "When a list page supports search, several filters and sorting at once, separate repository "
                        + "methods explode in number. A Specification lets you combine optional predicates at runtime "
                        + "and pass the result to findAll together with a Pageable.",
                "jpa", "spring", "database");

        Post p8 = post("Writing Cleaner Java with Streams", aarav, 16,
                "Replace verbose loops with readable stream pipelines.",
                "Streams let you describe what you want instead of how to loop. Use filter, map and collect "
                        + "for simple transformations, and keep each step small. If a pipeline needs a comment to be "
                        + "understood, a plain loop may be clearer.",
                "java", "streams");

        Post p9 = post("Indexes in PostgreSQL: When and Why", meera, 14,
                "Make slow queries fast without guessing.",
                "An index speeds up lookups at the cost of slower writes and extra disk space. Index columns "
                        + "you filter, join and sort on. Use EXPLAIN ANALYZE to check whether PostgreSQL actually uses "
                        + "the index before adding more.",
                "postgresql", "performance", "database");

        Post p10 = post("Understanding N+1 Queries in Hibernate", vaibhav, 12,
                "Why one page load can trigger hundreds of queries.",
                "Loading a list of posts and then touching each post's comments runs one query for the list "
                        + "plus one per post. Fix it with a join fetch, an entity graph, or by loading data in "
                        + "batches. Always check the SQL log when a page feels slow.",
                "hibernate", "jpa", "performance");

        post("Docker for Java Developers", aarav, 10,
                "Package your Spring Boot app into a container.",
                "A Dockerfile copies your built jar into a small Java runtime image and starts it. Combine it "
                        + "with docker compose to run the app and PostgreSQL together with one command.",
                "docker", "devops", "java");

        post("Git Workflows for Small Teams", meera, 8,
                "Branches, pull requests and sane commit messages.",
                "Keep main always deployable, create short-lived feature branches, and review every change "
                        + "through a pull request. Write commit messages that explain why, not only what.",
                "git", "teamwork");

        post("Handling Exceptions Gracefully in Spring MVC", vaibhav, 6,
                "Show friendly error pages instead of stack traces.",
                "Use @ControllerAdvice with @ExceptionHandler methods to turn exceptions into proper pages "
                        + "and status codes. Throw ResponseStatusException for simple cases like a missing post.",
                "spring", "java", "beginner");

        post("Deploying a Spring Boot App on AWS", aarav, 4,
                "From a jar file to a running server.",
                "Build the jar, create an EC2 instance, install Java, and run the jar as a service. Keep "
                        + "database passwords in environment variables, never in the repository.",
                "aws", "devops", "spring");

        post("Unit Testing with JUnit and Mockito", meera, 2,
                "Test your services without starting the whole application.",
                "Mock the repositories with Mockito, call the service method, and assert on the result. "
                        + "Fast unit tests give you confidence to refactor.",
                "java", "testing");

        // ---------- comments with nested replies ----------
        // Post 1: a thread four levels deep
        Comment c1 = comment(p1, null, "Rohan", "rohan@example.com",
                "Great intro! Is Spring Initializr the only way to create a project?");
        Comment c1a = comment(p1, c1, "Vaibhav", "vaibhav@blog.com",
                "Thanks Rohan! You can also create it from your IDE or with the Spring CLI.");
        Comment c1b = comment(p1, c1a, "Rohan", "rohan@example.com",
                "Nice, I will try the IDE wizard first.");
        comment(p1, c1b, "Vaibhav", "vaibhav@blog.com",
                "Good choice. It generates exactly the same project.");
        comment(p1, c1, "Sneha", "sneha@example.com",
                "Same question here, thanks for asking it.");
        comment(p1, null, "Karthik", "karthik@example.com",
                "Short and clear, helped me a lot as a beginner.");

        // Post 3
        Comment c3 = comment(p3, null, "Divya", "divya@example.com",
                "The reserved word \"user\" cost me an hour last week!");
        comment(p3, c3, "Vaibhav", "vaibhav@blog.com",
                "Same here, that is why I added it to the post.");
        comment(p3, null, "Arjun", "arjun@example.com",
                "Could you write a follow-up about indexes?");

        // Post 4
        Comment c4 = comment(p4, null, "Neha", "neha@example.com",
                "Should DELETE return 204 or 200 with a body?");
        Comment c4a = comment(p4, c4, "Meera", "meera@blog.com",
                "204 is the usual choice when there is nothing to return.");
        comment(p4, c4a, "Neha", "neha@example.com", "Makes sense, thank you!");

        // Post 6
        Comment c6 = comment(p6, null, "Imran", "imran@example.com",
                "Why BCrypt and not plain SHA-256?");
        Comment c6a = comment(p6, c6, "Meera", "meera@blog.com",
                "BCrypt is deliberately slow and adds a random salt, which makes brute-force attacks costly.");
        comment(p6, c6a, "Imran", "imran@example.com", "Got it, that explains the long hash string.");

        // Post 10
        Comment c10 = comment(p10, null, "Pooja", "pooja@example.com",
                "Join fetch or entity graph, which do you prefer?");
        comment(p10, c10, "Vaibhav", "vaibhav@blog.com",
                "Entity graph for simple cases, join fetch when I need a custom query.");
    }

    // ---------- helpers ----------
    private Post post(String title, User author, int daysAgo, String excerpt, String content, String... tagNames) {
        Post p = new Post();
        p.setTitle(title);
        p.setExcerpt(excerpt);
        p.setContent(content);
        p.setAuthor(author);
        p.setPublishedAt(LocalDateTime.now().minusDays(daysAgo));
        p.setPublished(true);

        Set<Tag> postTags = new LinkedHashSet<>();
        for (String name : tagNames) {
            postTags.add(tags.findByNameIgnoreCase(name).orElseGet(() -> {
                Tag t = new Tag();
                t.setName(name);
                return tags.save(t);
            }));
        }
        p.setTags(postTags);
        return posts.save(p);
    }

    private Comment comment(Post post, Comment parent, String name, String email, String text) {
        Comment c = new Comment();
        c.setPost(post);
        c.setParent(parent);
        c.setName(name);
        c.setEmail(email);
        c.setComment(text);
        return comments.save(c);
    }
}