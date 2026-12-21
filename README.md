# Blog Application

A Spring Boot blog with Thymeleaf views, Spring Data JPA, PostgreSQL and Spring Security.

## Features

- Create, edit and delete posts, assign tags, save drafts and publish from My Drafts.
- Browse paginated posts, search across titles, content, excerpts, authors and tags, filter by author, tag or date range, and sort by date or title.
- Sign in to comment and reply in nested threads.
- Authors manage their own posts and comments on those posts. Admins can manage all posts and comments.
- Register, sign in, sign out and change your password.

## Run locally

1. Install JDK 25 and create a PostgreSQL database.
2. Set the database variables below in your shell. Use a separate empty database and the `dev` profile to try the demo.
3. Run `./mvnw spring-boot:run` and open [the blog](http://localhost:8080).

| Variable | Purpose | Default |
| --- | --- | --- |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/blogdb` |
| `DB_USERNAME` | Database user | `postgres` |
| `DB_PASSWORD` | Database password supplied at runtime | Set for your database |
| `SPRING_PROFILES_ACTIVE` | Use `dev` to enable demo data | Default Spring profile |
| `PORT` | HTTP listening port | `8080` |

## Demo logins (development only)

The dev profile creates these accounts only when the users table is empty.

| Role | Email | Demo password |
| --- | --- | --- |
| Admin | `admin@blog.com` | `admin123` |
| Author | `vaibhav@blog.com` | `password123` |
| Author | `aarav@blog.com` | `password123` |
| Author | `meera@blog.com` | `password123` |

## Deployment

Build the image with `docker build -t blog-application .`. Configure the three database variables in the hosting environment and use a PostgreSQL host reachable from the container. Keep the dev profile disabled and use a separate production database.

Run the image with `docker run --rm -p 8080:8080 -e DB_URL -e DB_USERNAME -e DB_PASSWORD blog-application` to pass through the database variables from your shell. If your platform supplies `PORT`, route traffic to that port. The server uses native forwarded-header handling behind a proxy.
