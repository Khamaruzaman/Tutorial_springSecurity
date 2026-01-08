# Spring Security + JWT Example

This is a small Spring Boot project that demonstrates using Spring Security with JSON Web Tokens (JWT) for stateless authentication. The project provides basic user registration and login endpoints and a protected `Student` API.

## Project overview

- Technology: Spring Boot, Spring Security, Spring Data JPA (H2/other), jjwt (io.jsonwebtoken) for JWT handling.
- Purpose: show how to issue JWTs at login, validate them with a filter (`JWTFilter`), and protect endpoints with a stateless security configuration (`SecurityConfig`).

## Security architecture (high-level)

- `SecurityConfig` configures Spring Security to:
  - Permit `/register` and `/login` to be accessed anonymously.
  - Require authentication for all other endpoints.
  - Use stateless sessions (`SessionCreationPolicy.STATELESS`).
  - Add a custom `JWTFilter` before Spring's `UsernamePasswordAuthenticationFilter` to extract and validate tokens.
- `JWTService` is responsible for generating and validating JWTs (signing key and expiry).
- Authentication is performed via `AuthenticationManager` and a `DaoAuthenticationProvider` wired to `MyUserDetailsService`.

Relevant files:
- `src/main/java/com/example/springSecurity/Config/SecurityConfig.java`
- `src/main/java/com/example/springSecurity/filter/JWTFilter.java`
- `src/main/java/com/example/springSecurity/service/JWTService.java`
- `src/main/java/com/example/springSecurity/controller/UserController.java`
- `src/main/java/com/example/springSecurity/controller/StudentController.java`

## API endpoints

1. Register a new user

- POST /register
- Body (JSON):
  {
    "username": "alice",
    "password": "secret"
  }
- Notes: Passwords are stored using BCrypt (12 rounds) as implemented in `UserService.saveUser`.

2. Login and receive JWT

- POST /login
- Body (JSON):
  {
    "username": "alice",
    "password": "secret"
  }
- Response: a JWT string (in this project the controller returns the raw token string).

3. Get students (protected)

- GET /student
- Header: `Authorization: Bearer <JWT>`
- Response: JSON array of students

4. Add student (protected)

- POST /student
- Header: `Authorization: Bearer <JWT>`
- Body: Student JSON (see `Student` entity fields)

5. Root and CSRF (utility)

- GET /  — returns a simple "Hello World" with session id (not used for JWT auth)
- GET /csrf — returns CSRF token object (project disables CSRF for JWT flow)

## Authentication flow (summary)

1. User registers (`/register`) — password is hashed and saved.
2. User logs in (`/login`) — credentials are authenticated by Spring Security; on successful authentication, `UserService.varifyUser` calls `JWTService.generateToken` and returns the token.
3. Client sends the token in the `Authorization: Bearer <token>` header for subsequent requests.
4. `JWTFilter` extracts the token, validates it via `JWTService.validateToken`, loads the user via `MyUserDetailsService`, and sets the `SecurityContext` for the request.

## Token details (based on current code)

- Signing key: the current `JWTService` generates a random HMAC key at application startup and stores it in-memory (Base64-encoded). This means tokens will only be valid for the current JVM instance (they become invalid after restart).
- Expiration: tokens are currently set to expire after 1 hour (see `JWTService` code: `expiration = now + 1000L * 60 * 60`).

Security note: For a real application, do NOT generate an ephemeral key at startup. Instead, provide a stable secret via environment variable or a keystore so tokens remain valid across restarts and can be rotated securely.

## Run locally (Windows)

From the project root (this repo includes the Maven wrapper):

```powershell
# build
./mvnw.cmd -DskipTests package

# run
./mvnw.cmd spring-boot:run
```

Or run the built jar:

```powershell
java -jar target/springSecurity-0.0.1-SNAPSHOT.jar
```

If you use a Unix-like shell, use `./mvnw` instead of `mvnw.cmd`.

## Example curl requests

1) Register

```bash
curl -X POST http://localhost:8080/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"secret"}'
```

2) Login (receive token)

```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"secret"}'
```

The response will be a JWT token string. Use it like this for protected endpoints:

```bash
curl -H "Authorization: Bearer <TOKEN>" http://localhost:8080/student
```

## Troubleshooting

- Invalid or expired token: tokens expire after 1 hour. Re-login to obtain a new token.
- Token invalid after restart: the current implementation generates a random secret at startup; tokens issued before a restart will fail validation.
- 401 from protected endpoints: ensure the `Authorization` header is present and the token is valid.
- CORS: if calling from a browser-based client, configure CORS in `SecurityConfig`.

## Next steps / recommended improvements

- Move JWT signing secret out of memory and into environment variables or a secrets manager. Example: read `JWT_SECRET` from env and use it in `JWTService`.
- Add refresh tokens and revocation/blacklist if you need immediate logout/invalidations.
- Return a structured JSON response for `/login` (e.g., token, tokenType, expiresIn) rather than a raw string.
- Add API documentation (Swagger/OpenAPI).
- Add integration tests for authentication flows.

## References in this repo

- `SecurityConfig.java` — shows endpoints allowed and the addition of `JWTFilter`.
- `JWTFilter.java` — extracts the token and validates it for every request.
- `JWTService.java` — token generation and validation logic (update this before production use).

---

If you want, I can: fix `JWTService` to use a stable secret from environment variables, correct any jjwt API issues, and run a quick compile check. Tell me whether you want me to (A) only update README further, or (B) update/fix `JWTService` now.  

