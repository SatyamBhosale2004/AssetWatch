# AssetWatch — Complete Team Handbook, File-by-File Guide & Viva Reference

**AssetWatch** is an IT Asset Lifecycle & Custody Management System built with **Java 21, Spring Boot (`4.2.0` / Spring Security `7.2.0`), Maven, Spring Data JPA, MySQL, Thymeleaf, and JWT**.

> **UI Color Palette (Enterprise Design System):**
> - **Page Background (`--bg-page: #fafafa`)** — Clean light canvas and light text on dark navbar
> - **Primary Text (`--text-primary: #1f1e19`)** — Dark headings, body copy, and table text
> - **Primary Accent (`--accent-primary: #1f4b5d`)** — Top navbar, primary buttons, focus states
> - **Secondary Highlight (`--secondary-highlight: #68cfeb`)** — Active navbar underline, greeting banner tint, primary KPI highlight

---

## 1. Team GitHub Workflow (Simple Copy-Paste onto `main`)

Your `main` branch on `https://github.com/SatyamBhosale2004/AssetWatch` already contains the empty folder skeleton (`pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`, `.gitignore`, and `.gitkeep` placeholders inside every `src/` folder).

### Step A — Clone the Repo
```bash
git clone https://github.com/SatyamBhosale2004/AssetWatch.git
cd AssetWatch
```

### Step B — Copy-Paste Only Your Assigned Files
1. Extract `assetwatch.zip` somewhere temporary (e.g., `D:\temp\assetwatch\`).
2. Check `workload-distribution.excalidraw` (or Section 4 below) for your member list.
3. Copy-paste **only your assigned files** (or paste the code into those exact file paths) into the matching folders inside `AssetWatch/`.
   - Example in Git Bash:
     ```bash
     cp /d/temp/assetwatch/src/main/java/com/cdac/entities/LoginDetails.java src/main/java/com/cdac/entities/
     ```

### Step C — Commit & Push to `main` (One by One)
Go in order (Member 1 -> Member 2 -> Member 3 -> Member 4 -> Member 5) so each person pulls the previous member's files before pushing:
```bash
# 1. Pull latest changes from teammates first
git pull origin main

# 2. Check only your files are changed
git status

# 3. Stage, commit, and push
git add .
git commit -m "feat: added files"
git push origin main
```

Once everyone has pushed their files, every teammate runs `git pull origin main` and refreshes STS (`F5` + `Alt + F5` Maven Update) to run the full project.

---

## 2. How to Import & Run From Scratch (STS + MySQL)

1. **Start MySQL Server** on `localhost:3306`.
2. **Import into Spring Tool Suite (STS):**
   - Open STS -> **File -> Import -> Maven -> Existing Maven Projects**.
   - Browse to your `AssetWatch` folder (where `pom.xml` lives) and click **Finish**.
   - Right-click the project -> **Maven -> Update Project** (`Alt + F5`) -> check **Force Update** -> **OK**.
3. **Configure Local MySQL Password (Never Committed to Git):**
   - Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties`.
   - Edit `application-local.properties`:
     ```properties
     spring.datasource.username=root
     spring.datasource.password=YOUR_MYSQL_PASSWORD
     ```
   - `.gitignore` excludes `application-local.properties` so your password stays private.
4. **Run the Application (Creates Tables Automatically):**
   - Right-click `src/main/java/com/cdac/AssetWatchApplication.java` -> **Run As -> Spring Boot App**.
   - Because `spring.jpa.hibernate.ddl-auto=update` and `createDatabaseIfNotExist=true` are set in `application.properties`, Hibernate automatically creates `assetwatch_db` and the 4 tables (`login_details`, `assets`, `asset_assignments`, `repair_logs`).
5. **Load Demo Data (`sample-data.sql`):**
   - Run `sample-data.sql` in MySQL Workbench or MySQL CLI (`SOURCE sample-data.sql;`).
   - Demo accounts (BCrypt-hashed passwords):
     - **Admin (`Satyam Admin`):** `admin@assetwatch.com` / `admin123`
     - **Employee 1 (`Rahul Verma` — has 1 active asset -> Offboarding `BLOCKED`):** `rahul@assetwatch.com` / `user123`
     - **Employee 2 (`Priya Sharma` — 0 active assets -> Offboarding `CLEARED`):** `priya@assetwatch.com` / `user123`
6. **Open in Browser:**
   - Visit `http://localhost:8080/login`.
7. **Run JUnit Tests in STS:**
   - Right-click `src/test/java/com/cdac/AssetWatchApplicationTests.java` -> **Run As -> JUnit Test** to run context, repository, warranty radar, offboarding, and 50% repair cost checks.

---

## 3. Complete End-to-End Request Flow

```text
Browser (Thymeleaf) ──(JWT_TOKEN HttpOnly Cookie)──┐
                                                    ├──> JwtAuthFilter ──> SecurityConfig ──> DispatcherServlet
Postman (REST JSON) ──(Authorization: Bearer JWT)───┘
                                                                               │
                         ┌─────────────────────────────────────────────────────┴──────────────────────┐
                         ▼                                                                            ▼
            Thymeleaf @Controllers                                                     @RestControllers
    (Auth, Dashboard, Asset, Repair, Assignment)                             (AuthRestController, AssetRestController)
                         │                                                                            │
                         └─────────────────────────────> @Service (@Transactional) <──────────────────┘
                                                                    │
                                                         Spring Data JPA Repositories
                                                                    │
                                                          MySQL 8 (assetwatch_db)
```

### How Hybrid JWT Auth Works
1. **Browser Login (`POST /login`):** `AuthController` calls `AuthenticationManager` (which uses `CustomUserDetailsService` + `BCryptPasswordEncoder`). On success, `JwtUtils` signs a JWT and stores it in an `HttpOnly` cookie named `JWT_TOKEN`, then redirects Admin to `/dashboard` and User to `/user/assets`.
2. **Postman Login (`POST /api/auth/login`):** `AuthRestController` validates credentials and returns `AuthResponse` JSON containing the `token`.
3. **Every Subsequent Request (`JwtAuthFilter`):** Checks `Authorization: Bearer <token>` header first (Postman). If absent, falls back to the `JWT_TOKEN` cookie (browser). If valid, populates `SecurityContextHolder`.
4. **Role Protection (`SecurityConfig`):**
   - Public: `/`, `/login`, `/signup`, `/logout`, `/api/auth/login`, `/css/**`, `/error`.
   - `ROLE_ADMIN` only: `/dashboard`, `/admin/**`, `/assets/add`, `/assets/edit/**`, `/assets/delete/**`, `/users/**`, `/api/users/**`, `/repairs/**`, `/assignments/offboard/**`, `/assignments/history`, `/assignments/return/**`.
   - `/api/assets/**`: `GET` allowed for `USER` & `ADMIN`; `POST`/`PUT`/`DELETE` restricted to `ADMIN`.

### Asset Lifecycle State Machine
- **New Asset:** Starts as `AVAILABLE`.
- **User Claims (`AVAILABLE -> ASSIGNED`):** Blocked if asset is not `AVAILABLE` or has `return_date IS NULL` (prevents double-allocation).
- **Admin Returns Asset:** Good condition -> `AVAILABLE`; Damaged -> `UNDER_REPAIR`.
- **Admin Logs Repair (`AVAILABLE -> UNDER_REPAIR`):** Blocked for `ASSIGNED` or `RETIRED` assets.
- **Admin Resolves Repair:** Returns to `AVAILABLE` (or `RETIRED` if unrepairable / >50% repair cost).
- **Retire / Edit / Delete Guards:** `RETIRED` assets cannot be edited; `ASSIGNED` assets cannot be soft-deleted (`status = false`) or manually status-flipped.

---

## 4. Every File Explained (Organized by 5-Member Workload)

### Member 1 — Core Setup, Security & JWT Infrastructure (12 files)

1. **`pom.xml`** — Maven project descriptor (`spring-boot-starter-parent` `4.2.0`, Java `21`). Declares `data-jpa`, `thymeleaf`, `validation`, `webmvc`, `security`, `jjwt` (`0.12.6`), `mysql-connector-j`, `lombok`, and test starters. Configures `maven-compiler-plugin` with Lombok annotation processing.
2. **`.gitignore`** — Prevents committing `target/`, IDE files (`.project`, `.classpath`, `.settings/`), `application-local.properties`, `*.excalidraw`, and `*.zip`.
3. **`src/main/resources/application.properties`** — Central Spring Boot config: imports optional `application-local.properties`, connects to `assetwatch_db`, sets `spring.jpa.open-in-view=false`, `ddl-auto=update`, `show-sql=true`, `jwt.secret`, and `jwt.expiration=86400000` (24h).
4. **`src/main/resources/application-local.properties.example`** — Template copied locally to `application-local.properties` so each developer sets their own MySQL username/password safely.
5. **`src/main/java/com/cdac/AssetWatchApplication.java`** — Entry point annotated with `@SpringBootApplication` (enables auto-configuration and component scanning across `com.cdac.*`).
6. **`src/main/java/com/cdac/entities/BaseEntity.java`** — `@MappedSuperclass` providing `id` (`@GeneratedValue(strategy = GenerationType.IDENTITY)`), `createdOn` (`@CreationTimestamp`), and `lastUpdated` (`@UpdateTimestamp`). Intentionally excludes `status` because `asset_assignments` and `repair_logs` do not have soft-delete boolean columns.
7. **`src/main/java/com/cdac/custom/exceptions/ResourceNotFoundException.java`** — Custom `RuntimeException` thrown when a requested ID/email does not exist in DB (`404` in REST).
8. **`src/main/java/com/cdac/security/JwtUtils.java`** — `@Component` using JJWT `0.12.6` (`Keys.hmacShaKeyFor`, `Jwts.builder()`, `Jwts.parser().verifyWith(...)`) to generate tokens with `subject = email` and `role` claim, extract claims, and validate signatures/expiry.
9. **`src/main/java/com/cdac/security/JwtAuthFilter.java`** — Extends `OncePerRequestFilter`. Reads JWT from `Authorization: Bearer <token>` or falls back to `JWT_TOKEN` cookie, validates it, loads `UserDetails`, and sets `SecurityContextHolder`.
10. **`src/main/java/com/cdac/security/CustomUserDetailsService.java`** — Implements Spring Security's `UserDetailsService`. Queries `findByEmailAndStatusTrue(email)` so soft-deleted users (`status = false`) cannot authenticate.
11. **`src/main/java/com/cdac/security/SecurityConfig.java`** — `@Configuration` + `@EnableWebSecurity`. Defines `BCryptPasswordEncoder`, Spring Security 7 `DaoAuthenticationProvider(userDetailsService)`, `AuthenticationManager`, `STATELESS` session policy, URL role rules, and separate JSON (`401`/`403`) vs Browser (`/login` redirect / `403`) error handling.
12. **`src/test/java/com/cdac/AssetWatchApplicationTests.java`** — Single JUnit 5 `@SpringBootTest` test suite using `@BeforeEach`, `@AfterEach`, field-level `@Autowired` repositories, `System.out.println`, and assertions to verify context load, `AVAILABLE` assets, 30-day warranty radar, 50% repair cost JPQL, and offboarding clearance.

---

### Member 2 — Authentication & User Account Module (13 files)

1. **`src/main/java/com/cdac/entities/Role.java`** — Enum: `ROLE_ADMIN`, `ROLE_USER`.
2. **`src/main/java/com/cdac/entities/Department.java`** — Enum: `IT`, `HR`, `FINANCE`, `SALES`, `OPERATIONS`.
3. **`src/main/java/com/cdac/entities/LoginDetails.java`** — `@Entity` mapped to `login_details` with `@AttributeOverride(name = "id", column = @Column(name = "user_id"))`. Holds `firstName`, `lastName`, `email` (unique), `password` (`@JsonProperty(access = WRITE_ONLY)` so password hashes never appear in JSON), `role`, `department`, and `status = true` (soft delete). Uses `@Getter`, `@Setter`, `@NoArgsConstructor`, `@ToString(exclude = "password")` (no `@Data`).
4. **`src/main/java/com/cdac/custom/exceptions/AuthenticationException.java`** — Custom `RuntimeException` for duplicate email registration or invalid login (`401` in REST).
5. **`src/main/java/com/cdac/dtos/AuthRequest.java`** — Java `record` receiving `email` and `password` JSON on `POST /api/auth/login` with `@NotBlank` and `@Email`.
6. **`src/main/java/com/cdac/dtos/AuthResponse.java`** — Java `record` returning `token`, `id`, `fullName`, `email`, `role`, and `message`.
7. **`src/main/java/com/cdac/repository/LoginDetailsRepository.java`** — `JpaRepository<LoginDetails, Long>` with `findByStatusTrue()`, `findByEmailAndStatusTrue(email)`, `existsByEmailIgnoreCase(email)`, and `findByStatusTrueAndRole(role)`.
8. **`src/main/java/com/cdac/service/UserService.java`** — Service interface defining user registration, lookup, active user/employee lists, and soft delete.
9. **`src/main/java/com/cdac/service/UserServiceImpl.java`** — `@Service`, `@Transactional(readOnly = true)`, `@RequiredArgsConstructor`. Trims/lowercases email, prevents duplicate email, encodes password with `BCryptPasswordEncoder`, and forces `Role.ROLE_USER` on signup.
10. **`src/main/java/com/cdac/controller/AuthController.java`** — Thymeleaf `@Controller` handling `GET /` (role-based redirect), `GET/POST /login` (sets `JWT_TOKEN` `HttpOnly` cookie), `GET/POST /signup` (`@Valid` + `BindingResult` + clean duplicate-email error handling), and `GET /logout` (clears cookie).
11. **`src/main/java/com/cdac/controller/AuthRestController.java`** — `@RestController` at `/api/auth` exposing `POST /api/auth/login` for Postman to obtain a JWT in `AuthResponse`.
12. **`src/main/resources/templates/login.html`** — Unified login card with email/password inputs, logout/success/error alerts, and link to `/signup`.
13. **`src/main/resources/templates/signup.html`** — Employee registration form bound with `th:object="${user}"`, department dropdown, and inline `th:errors` validation messages.

---

### Member 3 — Asset Inventory CRUD & REST API (14 files)

1. **`src/main/java/com/cdac/entities/AssetCategory.java`** — Enum: `LAPTOP`, `DESKTOP`, `MONITOR`, `MOBILE`, `ACCESSORY`.
2. **`src/main/java/com/cdac/entities/AssetStatus.java`** — Enum: `AVAILABLE`, `ASSIGNED`, `UNDER_REPAIR`, `RETIRED`.
3. **`src/main/java/com/cdac/entities/Asset.java`** — `@Entity` mapped to `assets`. Fields: `assetName`, `serialNo` (unique), `category`, `cost`, `purchaseDate`, `warrantyExpiry` (`@DateTimeFormat(iso = DATE)`), `assetStatus` (default `AVAILABLE`), and `status = true`. Annotated with `@NotBlank`, `@NotNull`, `@Min(1)`.
4. **`src/main/java/com/cdac/custom/exceptions/InvalidAssetStateException.java`** — Custom `RuntimeException` thrown when asset lifecycle rules are violated (e.g., double-allocation, editing `RETIRED`, deleting `ASSIGNED`).
5. **`src/main/java/com/cdac/dtos/ApiResponse.java`** — Standard JSON response DTO (`status`, `timeStamp`, `message`) matching `day10-data`.
6. **`src/main/java/com/cdac/repository/AssetRepository.java`** — `JpaRepository<Asset, Long>` with soft-delete queries (`findByStatusTrue`, `findByIdAndStatusTrue`), duplicate serial checks, search queries, status counts, and `findByWarrantyExpiryBetweenAndStatusTrue` for the 30-day warranty radar.
7. **`src/main/java/com/cdac/service/AssetService.java`** — Service interface for Asset CRUD, search, warranty radar, and KPI counts.
8. **`src/main/java/com/cdac/service/AssetServiceImpl.java`** — Enforces asset lifecycle rules (new assets start `AVAILABLE`, `RETIRED` cannot be edited, `ASSIGNED` cannot be deleted or manually status-flipped) and computes 30-day warranty expiries.
9. **`src/main/java/com/cdac/controller/AssetController.java`** — Thymeleaf CRUD `@Controller` at `/assets`: `GET /list` (with search + >50% repair flag), `GET/POST /add`, `GET/POST /edit/{id}`, `GET /delete/{id}`.
10. **`src/main/java/com/cdac/controller/AssetRestController.java`** — Minimal `@RestController` at `/api/assets` for Postman: `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`.
11. **`src/main/java/com/cdac/controller/RestGlobalExceptionHandler.java`** — `@RestControllerAdvice` scoped strictly to `AuthRestController` and `AssetRestController`, converting validation (`400`), auth (`401`), not-found (`404`), and state/duplicate conflicts (`409`) into clean JSON without breaking Thymeleaf HTML pages.
12. **`src/main/resources/templates/asset/list.html`** — Admin asset table with search bar, status pills, `>50% Repair Cost` warning pill, and Edit/Delete actions.
13. **`src/main/resources/templates/asset/add.html`** — Add Asset form (`@Valid` + inline `th:errors` on every input).
14. **`src/main/resources/templates/asset/edit.html`** — Edit Asset form (`@Valid` + inline `th:errors` + status selector).

---

### Member 4 — Custody, User Portal, Offboarding & Shared UI Layout (13 files)

1. **`src/main/java/com/cdac/entities/AssignmentStatus.java`** — Enum: `ACTIVE`, `RETURNED`.
2. **`src/main/java/com/cdac/entities/AssetAssignment.java`** — `@Entity` mapped to `asset_assignments`. Uses unidirectional `@ManyToOne` + `@JoinColumn` to `Asset` (`asset_id`) and `LoginDetails` (`user_id`), plus `assignDate`, `returnDate` (null while active), `conditionNote`, and `assignmentStatus`. No boolean `status` column.
3. **`src/main/java/com/cdac/repository/AssetAssignmentRepository.java`** — `JpaRepository<AssetAssignment, Long>` with `findByUserId`, `findByUserIdAndReturnDateIsNull` (Offboarding Clearance Checker), `existsByAssetIdAndReturnDateIsNull` (double-allocation guard), and `findAllByOrderByAssignDateDesc`.
4. **`src/main/java/com/cdac/service/AssignmentService.java`** — Service interface for claiming, returning, own records, audit trail, and offboarding clearance.
5. **`src/main/java/com/cdac/service/AssignmentServiceImpl.java`** — `@Transactional` service enforcing no double-allocation (`AVAILABLE -> ASSIGNED`), handling returns (`AVAILABLE` or `UNDER_REPAIR` if damaged), and checking unreturned assets for offboarding.
6. **`src/main/java/com/cdac/controller/AssignmentController.java`** — Handles Employee Portal (`GET /user/assets`, `POST /assignments/claim/{assetId}`, `GET /assignments/my-assets`) and Admin Custody/Offboarding (`GET /assignments/history`, `POST /assignments/return/{assignmentId}`, `GET /assignments/offboard/search`, `GET /assignments/offboard/{userId}`).
7. **`src/main/java/com/cdac/controller/NavbarControllerAdvice.java`** — `@ControllerAdvice` scoped to MVC `@Controller`s; populates `isLoggedIn`, `currentUserEmail`, `currentUserName`, `currentPath`, and `isAdmin` for navbar links and active tab highlight.
8. **`src/main/resources/templates/assignment/user-assets.html`** — Employee portal showing searchable `AVAILABLE` assets with one-click `Claim Asset`.
9. **`src/main/resources/templates/assignment/my-assets.html`** — Employee's own custody records (`ACTIVE` and `RETURNED`) filtered to the logged-in user.
10. **`src/main/resources/templates/assignment/history.html`** — Admin custody audit trail with scalable `<datalist>` employee offboarding lookup, live table filter input, and `Return Good` / `Return Damaged` actions.
11. **`src/main/resources/templates/assignment/offboard.html`** — Displays `CLEARED` or `BLOCKED` offboarding status, lists unreturned assets with quick `Mark Returned` button, and provides a scalable employee switcher.
12. **`src/main/resources/templates/fragments/navbar.html`** — Shared `#1f4b5d` top bar with `AssetWatch` wordmark, role-based links, `#68cfeb` active tab underline, user email, and `Logout` button.
13. **`src/main/resources/static/css/style.css`** — Single local stylesheet defining the `:root` palette, 1200px layout, 6-column KPI grid, forms, alerts (`overflow-wrap: anywhere`), tables, and semantic pills with zero icons.

---

### Member 5 — Repair Management, Admin Dashboard, Seed Data & Docs (13 files)

1. **`src/main/java/com/cdac/entities/RepairStatus.java`** — Enum: `OPEN`, `IN_PROGRESS`, `RESOLVED`.
2. **`src/main/java/com/cdac/entities/RepairLog.java`** — `@Entity` mapped to `repair_logs` with unidirectional `@ManyToOne` + `@JoinColumn(name = "asset_id")`. Tracks `issue`, `vendorName`, `vendorContact`, `sentDate`, `resolveDate`, `repairCost`, and `repairStatus`. No boolean `status` column.
3. **`src/main/java/com/cdac/repository/RepairLogRepository.java`** — `JpaRepository<RepairLog, Long>` with `findByAssetId`, `findAllByOrderBySentDateDesc`, `countByRepairStatusNot`, and two JPQL `SUM(r.repairCost)` queries (`getTotalRepairCostByAssetId` and `findAssetIdsExceedingHalfCost`).
4. **`src/main/java/com/cdac/service/RepairService.java`** — Service interface for repair CRUD, 50% cost alert IDs/totals, and open repair KPI count.
5. **`src/main/java/com/cdac/service/RepairServiceImpl.java`** — Blocks logging repairs on `ASSIGNED`/`RETIRED` assets, flips asset to `UNDER_REPAIR`, resolves to `AVAILABLE` or `RETIRED` (if checked), and restores asset to `AVAILABLE` if open ticket is deleted.
6. **`src/main/java/com/cdac/controller/RepairController.java`** — Thymeleaf CRUD `@Controller` at `/repairs`: `GET /list`, `GET/POST /add`, `GET/POST /edit/{id}`, `GET /delete/{id}`.
7. **`src/main/java/com/cdac/controller/DashboardController.java`** — Admin `@Controller` for `GET /dashboard` providing KPI counts, 30-Day Warranty Radar list, 50% Repair Cost Alert list + totals, formatted date, and employees list for offboarding lookup.
8. **`src/main/resources/templates/repair/list.html`** — Repair tickets table showing 50% cost threshold pill (`Within Limit` vs `Total > 50%`), repair status, and Edit/Delete actions.
9. **`src/main/resources/templates/repair/add.html`** — Log Repair Ticket form filtering eligible (`AVAILABLE` / `UNDER_REPAIR`) assets with inline `th:errors`.
10. **`src/main/resources/templates/repair/edit.html`** — Update/Resolve Repair Ticket form displaying cumulative repair spend, >50% warning banner, and checkbox to mark asset `RETIRED` on resolve.
11. **`src/main/resources/templates/dashboard.html`** — Admin dashboard with greeting banner (`Hi, Satyam Admin`), 6-card KPI grid, 2-column Quick Actions & scalable Offboarding Lookup, Warranty Expiry Radar table, and 50% Cost-to-Value Alert table.
12. **`sample-data.sql`** — MySQL seed script inserting `Satyam Admin`, `Rahul Verma`, `Priya Sharma` (with verified BCrypt hashes), 5 assets across all lifecycle states, 2 assignments (1 active for Rahul), and 2 repair logs (Dell Monitor >50% repair cost).
13. **`documentation.md`** — This complete project guide, Git workflow, file reference, Postman guide, and Viva Q&A.

---

## 5. Postman Testing Guide (REST APIs)

1. **Login & Get JWT (`POST http://localhost:8080/api/auth/login`):**
   - Header: `Content-Type: application/json`
   - Body:
     ```json
     {
       "email": "admin@assetwatch.com",
       "password": "admin123"
     }
     ```
   - Copy the `token` field from the response and set Postman **Authorization -> Bearer Token -> `<token>`**.
2. **Assets REST Endpoints (`/api/assets`):**
   - `GET http://localhost:8080/api/assets` — List active assets (`ROLE_USER` or `ROLE_ADMIN`)
   - `GET http://localhost:8080/api/assets/1` — Get single asset (`404` JSON if missing)
   - `POST http://localhost:8080/api/assets` — Create asset (`ROLE_ADMIN` only; `201 Created`):
     ```json
     {
       "assetName": "Dell Latitude 5440",
       "serialNo": "SN-DL-5440",
       "category": "LAPTOP",
       "cost": 85000.0,
       "purchaseDate": "2026-01-15",
       "warrantyExpiry": "2029-01-15"
     }
     ```
   - `PUT http://localhost:8080/api/assets/1` — Update asset (`ROLE_ADMIN` only; `409` if `RETIRED`)
   - `DELETE http://localhost:8080/api/assets/1` — Soft-delete asset (`ROLE_ADMIN` only; `409` if `ASSIGNED`)
3. **Negative Tests for Demo:**
   - No token -> `401 Unauthorized`
   - User token (`rahul@assetwatch.com`) on `POST /api/assets` -> `403 Forbidden`
   - Blank `assetName` or `cost: 0` -> `400 Bad Request` with `errors` map

---

## 6. Master Viva Questions & Quick Answers

1. **Why did you use `@Enumerated(EnumType.STRING)` instead of `ORDINAL`?**
   `ORDINAL` stores numbers (`0, 1, 2`), which break if enum order changes. `STRING` stores readable values (`'AVAILABLE'`, `'ROLE_ADMIN'`).
2. **Why `@AttributeOverride` in `LoginDetails`?**
   `BaseEntity` defines `id`; `@AttributeOverride(name = "id", column = @Column(name = "user_id"))` renames the PK column in `login_details` to `user_id` without duplicating the field.
3. **Why unidirectional `@ManyToOne` instead of bidirectional `@OneToMany`?**
   Simpler to maintain, avoids circular JSON serialization (`StackOverflowError`), and avoids extra collection queries.
4. **Why avoid `@Data` on JPA entities?**
   `@Data` generates `equals`, `hashCode`, and `toString` across all fields, which can trigger lazy-loading exceptions or infinite loops on relationships.
5. **How does the same JWT setup work for both Thymeleaf and Postman?**
   `JwtAuthFilter` checks `Authorization: Bearer <token>` first (Postman), and if missing, reads the `JWT_TOKEN` `HttpOnly` cookie (Thymeleaf).
6. **Why store the browser JWT in an `HttpOnly` cookie instead of `localStorage`?**
   `HttpOnly` cookies cannot be read by JavaScript (mitigating XSS) and are sent automatically by browsers on normal HTML form/link requests.
7. **Why is `SessionCreationPolicy.STATELESS` enabled?**
   Every request authenticates independently via JWT, so the server stores no `HttpSession` state.
8. **Why scope `@RestControllerAdvice` to `AuthRestController` and `AssetRestController`?**
   So REST endpoints return structured JSON errors (`400`, `401`, `404`, `409`) while Thymeleaf `@Controller`s render HTML views with `BindingResult` errors.
9. **How does Hibernate save updates in `softDeleteAsset` or `returnAsset` without calling `save()`?**
   Inside `@Transactional`, loaded entities are **Persistent**; Hibernate dirty checking flushes field updates on commit.
10. **How do you prevent double-allocation when two users claim the same asset?**
    `AssignmentServiceImpl.claimAsset` is `@Transactional` and checks both `asset.getAssetStatus() == AssetStatus.AVAILABLE` and `!assignmentRepository.existsByAssetIdAndReturnDateIsNull(assetId)` before setting `ASSIGNED`.
11. **How does the Offboarding Clearance Checker work?**
    `AssetAssignmentRepository.findByUserIdAndReturnDateIsNull(userId)` checks for active unreturned custody rows (`return_date IS NULL`). Empty = `CLEARED`, non-empty = `BLOCKED`.
12. **How does the 50% Replace-vs-Repair Alert work?**
    `RepairLogRepository.findAssetIdsExceedingHalfCost()` uses JPQL `GROUP BY r.asset.id, r.asset.cost HAVING SUM(r.repairCost) > (r.asset.cost * 0.5)`.
13. **How do you keep MySQL passwords out of Git?**
    `application.properties` loads `optional:classpath:application-local.properties`, and `application-local.properties` is in `.gitignore`.
