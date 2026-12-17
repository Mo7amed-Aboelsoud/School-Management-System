# USER STORIES - PERSON 6 (US-001, US-003, US-009, US-024)

Reference: see 01_PROJECT_OVERVIEW for roles, environment and default credentials.
This set is self-contained: it does not depend on data or work from any other person.

---

## Story ID: US-001
- **Title:** Unified Credentials Login and Role-Based Portal Routing
- **Module:** Authentication & Access Control
- **Priority:** High
- **User Role:** Unauthenticated User (All Roles: Administrator, Teacher, Student, Owner)
- **Story Type:** Security / Functional

### User Story Statement
As an unauthenticated user (Administrator, Teacher, Student, or Owner),  
I want to log in to the system using my registered email address and password on a single login screen,  
So that I can securely access my dedicated role-specific operational dashboard.

### Business Context
The institution operates a centralized web portal where administrative staff, instructors, pupils, and school executives share a single entry point. A single login gateway reduces confusion, enforces unified security verification, and routes authenticated users directly to their relevant workspace while preventing unauthorized access to other operational areas.

### Scope
- **In Scope:** Single login screen UI (`/login.php`), email and password submission, credentials verification against bcrypt password hashes in the database, creation of authenticated user session (`$_SESSION['uid']`), role identification, and automatic redirection to `/admin_panel/dashboard.php`, `/teacher_panel/dashboard.php`, `/student_panel/index.php`, or `/owner_panel/index.php`. Password visibility toggle on the password field. Display of validation messages for missing inputs or invalid credentials. Active session auto-redirection when accessing the login page while already logged in.
- **Out of Scope:** Multi-factor authentication, account lockout after failed attempts (not implemented in code), password reset flows (handled in US-002).

### Preconditions
1. The user's account must exist in the `users` table with a valid `email`, `role`, and `password_hash`.
2. The user must currently be unauthenticated (no active `$_SESSION['uid']`).

### Detailed Functional Description
1. The user navigates to the application URL (`/` or `/login.php`).
2. The system renders the Login form featuring Email and Password input fields, a Password Visibility toggle icon, a "Forgot password?" link, and a "Submit" button.
3. The user enters their registered email and password and clicks "Submit" (or presses Enter).
4. The system validates that both email and password are provided. If either is missing, the submission is rejected.
5. The system performs secure server-side verification: it looks up the user record by email, then compares the submitted plaintext password with the stored bcrypt hash using `password_verify()`.
6. **On Success:** The system initializes an authenticated session with `$_SESSION['uid']` set to the user's unique identifier and automatically redirects the browser to the appropriate dashboard according to the user's registered role:
   - `admin` $\rightarrow$ `/admin_panel/dashboard.php`
   - `teacher` $\rightarrow$ `/teacher_panel/dashboard.php`
   - `student` $\rightarrow$ `/student_panel/index.php`
   - `owner` $\rightarrow$ `/owner_panel/index.php`
7. **On Failure (Invalid Credentials):** The system does not create a session. It returns an error response and dynamically displays an alert box containing the message `"Invalid email or password!"`.
8. **Active Session Detection:** If a user who is already authenticated attempts to navigate to `login.php`, the system detects `$_SESSION['uid']`, queries the database for their role, and immediately redirects them to their respective dashboard without displaying the login form.

### Business Rules
- **BR-001 (Unified Gateway):** All system user roles must authenticate through the exact same login form and API endpoint (`login-backend.php`).
- **BR-002 (Single Role Destination):** An authenticated user must be routed strictly to the portal matching their assigned role (`admin`, `teacher`, `student`, `owner`).
- **BR-003 (Non-Disclosing Credential Error):** For security purposes, if either the email does not exist or the password does not match, the application must display the identical generic message: `"Invalid email or password!"` without disclosing whether the email exists.
- **BR-004 (Active Session Bypass):** Authenticated users must not be presented with the login form; they must be automatically routed to their active dashboard.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Email | User's registered account email address | Yes | String | Valid email address (`user@domain.com`) | Must be valid email syntax; cannot be empty. | `admin@gmail.com` |
| Password | User's secret account password | Yes | String | Plaintext characters | Cannot be empty; verified against stored bcrypt hash. | `123` |

### Acceptance Criteria
- **AC-001: Successful Login and Dashboard Redirection for Administrator**
  - **Scenario:** An administrator logs in with valid credentials.
  - **Conditions:** Email is `admin@gmail.com`, password is `123`, role in database is `admin`.
  - **Expected Behavior:** System validates credentials, sets `$_SESSION['uid']` to `A9876543210`.
  - **Expected Outcome:** User is successfully redirected to `admin_panel/dashboard.php`.
- **AC-002: Successful Login and Dashboard Redirection for Teacher**
  - **Scenario:** A teacher logs in with valid credentials.
  - **Conditions:** Valid teacher email and password; database role is `teacher`.
  - **Expected Behavior:** System validates credentials and sets session.
  - **Expected Outcome:** User is redirected to `teacher_panel/dashboard.php`.
- **AC-003: Successful Login and Dashboard Redirection for Student**
  - **Scenario:** A student logs in with valid credentials.
  - **Conditions:** Valid student email and password; database role is `student`.
  - **Expected Behavior:** System validates credentials and sets session.
  - **Expected Outcome:** User is redirected to `student_panel/index.php`.
- **AC-004: Successful Login and Dashboard Redirection for School Owner**
  - **Scenario:** An owner logs in with valid credentials.
  - **Conditions:** Valid owner email and password; database role is `owner`.
  - **Expected Behavior:** System validates credentials and sets session.
  - **Expected Outcome:** User is redirected to `owner_panel/index.php`.
- **AC-005: Authentication Rejection on Invalid Password**
  - **Scenario:** User enters a registered email but an incorrect password.
  - **Conditions:** Existing email `admin@gmail.com` with incorrect password `wrongpass`.
  - **Expected Behavior:** Password verification fails.
  - **Expected Outcome:** User remains on the login page; alert box displays `"Invalid email or password!"`; no session is created.
- **AC-006: Authentication Rejection on Non-Existent Email**
  - **Scenario:** User attempts to log in with an email that does not exist in the database.
  - **Conditions:** Email `nonexistent_user@gmail.com`.
  - **Expected Behavior:** System finds 0 matching records in `users` table.
  - **Expected Outcome:** User remains on login screen; alert box displays `"Invalid email or password!"`.
- **AC-007: Validation on Missing Mandatory Inputs**
  - **Scenario:** User attempts to submit the login form leaving email or password blank.
  - **Conditions:** Empty email or empty password input.
  - **Expected Behavior:** Client-side HTML5 validation prevents submission; if bypassed, backend returns `"Both fields are required"`.
  - **Expected Outcome:** Form is not submitted, or error message is displayed; authentication does not proceed.
- **AC-008: Password Visibility Toggle Interaction**
  - **Scenario:** User clicks the eye icon inside the password field.
  - **Conditions:** Password has been typed into the password input.
  - **Expected Behavior:** Clicking the eye icon (`#togglePassword`) changes the input type from `password` to `text` and toggles the eye icon class. Clicking again reverts the input type back to `password`.
  - **Expected Outcome:** User can visually inspect and hide their typed password on demand.
- **AC-009: Automatic Redirection for Already Authenticated Users**
  - **Scenario:** A logged-in user manually enters the URL `http://localhost/school-management-system/login.php`.
  - **Conditions:** Active session exists with `$_SESSION['uid']`.
  - **Expected Behavior:** Server detects active session and retrieves user role.
  - **Expected Outcome:** User is redirected to their corresponding dashboard without showing the login form.

### Test Data Requirements
- Valid Admin: `admin@gmail.com` / `123`
- Valid Teacher: `teacher@gmail.com` / `123`
- Valid Student: `student@gmail.com` / `123`
- Valid Owner: `owner@gmail.com` / `123`
- Invalid Credentials: `admin@gmail.com` / `invalidPass99`
- Non-existent User: `nobody@schooltest.org` / `somepassword`

### Dependencies & Isolation
- **Dependencies:** MySQL `users` table populated with default seed records.
- **Testing in Isolation:** Can be tested immediately without prerequisite configuration. Test data can be verified directly in MySQL `users` table.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Relies only on existing seed accounts; testable in complete isolation. |
| **Negotiable** | Yes | Specifies observable UI and redirect behaviors rather than internal PHP routing logic. |
| **Valuable** | Yes | Essential security checkpoint that controls access for all system actors. |
| **Estimable** | Yes | Fixed inputs, precise responses, and deterministic routing paths. |
| **Small** | Yes | Strictly covers user login and initial routing. |
| **Testable** | Yes | Scenarios produce unambiguous, observable outcomes (dashboard redirects, error alerts). |


---

## Story ID: US-003
- **Title:** Session Termination and Explicit Portal Logout
- **Module:** Authentication & Access Control
- **Priority:** High
- **User Role:** Authenticated User (Administrator, Teacher, Student, Owner)
- **Story Type:** Security / Functional

### User Story Statement
As an authenticated user,  
I want to log out of the portal explicitly from any page and confirm my intention via a confirmation modal,  
So that my active session is completely destroyed and subsequent users of the device cannot access my private data.

### Business Context
Educational systems are frequently accessed from shared devices in libraries, computer labs, staff rooms, and shared family computers. A secure, accessible logout mechanism that destroys server-side session variables prevents session hijacking and unauthorized record tampering.

### Scope
- **In Scope:** Logout button accessible in sidebars/navbars across all portals; modal confirmation dialog ("Do you really want to logout?"); session clearing via `session_unset()` and `session_destroy()`; redirection to `login.php`; protection against browser "Back" button accessing protected pages post-logout.
- **Out of Scope:** Idle session timeout (not implemented in application code).

### Preconditions
1. The user must currently be authenticated with an active session (`$_SESSION['uid']` set).
2. The user is on any internal page across Admin, Teacher, Student, or Owner panels.

### Detailed Functional Description
1. The user clicks the "Logout" link/icon located in the sidebar (Admin/Teacher) or navigation bar (Student/Owner).
2. The system triggers a confirmation modal dialog (`#logout-modal`) asking: `"Do you really want to logout?"` with two buttons: `"Close"` and `"Logout"`.
3. If the user clicks `"Close"`, the modal closes and the user remains on their current page with active session intact.
4. If the user clicks `"Logout"`, the system invokes the logout action (`assets/logout.php`), which executes `session_unset()` and `session_destroy()`.
5. The browser is immediately redirected to `login.php`.
6. If the user subsequently attempts to click the browser's "Back" button or directly enter protected URLs (e.g. `/admin_panel/dashboard.php`), `noSessionRedirect.php` intercepts the request, verifies that `$_SESSION['uid']` is absent, and redirects the user to `login.php`.

### Business Rules
- **BR-009 (Explicit Confirmation):** The system must present a confirmation modal before terminating the session to prevent accidental logouts.
- **BR-010 (Complete Session Invalidation):** Logging out must destroy all session data on the server.
- **BR-011 (Post-Logout Access Denial):** Following logout, no protected panel page can be accessed without re-authenticating.

### Field Specifications
*This user action does not take form input fields. It is executed via interactive UI buttons (`Close` and `Logout`).*

### Acceptance Criteria
- **AC-016: Trigger Logout Confirmation Modal**
  - **Scenario:** Authenticated user clicks the Logout button in the navigation menu.
  - **Conditions:** User is logged into any portal.
  - **Expected Behavior:** Application opens a modal window with the message `"Do you really want to logout?"`.
  - **Expected Outcome:** Modal displays with "Close" and "Logout" buttons; session remains active.
- **AC-017: Cancel Logout via Modal Dismissal**
  - **Scenario:** User clicks "Close" (or outside modal) to cancel logout.
  - **Conditions:** Logout confirmation modal is active.
  - **Expected Behavior:** Modal closes; session remains active.
  - **Expected Outcome:** User remains on the current dashboard; subsequent clicks operate normally.
- **AC-018: Complete Session Termination and Redirection**
  - **Scenario:** User confirms logout by clicking the red "Logout" button inside the modal.
  - **Conditions:** Active user session.
  - **Expected Behavior:** System executes `session_unset()` and `session_destroy()`.
  - **Expected Outcome:** User is redirected to `login.php`; session is invalidated.
- **AC-019: Unauthorized Navigation Blocked Post-Logout**
  - **Scenario:** User clicks browser "Back" button or types protected URL into address bar after logout.
  - **Conditions:** Browser has logged out; user attempts to access `/admin_panel/dashboard.php`.
  - **Expected Behavior:** `noSessionRedirect.php` detects missing `$_SESSION['uid']`.
  - **Expected Outcome:** Browser is redirected to `login.php`; no protected student or teacher data is rendered.

### Test Data Requirements
- Any authenticated session (`admin`, `teacher`, `student`, or `owner`).

### Dependencies & Isolation
- **Dependencies:** Active session created via US-001.
- **Testing in Isolation:** Log into any role, perform logout confirmation, and verify URL interception.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Can be tested from any portal page with an active session. |
| **Negotiable** | Yes | Specifies observable UI interaction and session termination requirements. |
| **Valuable** | Yes | Protects sensitive student and institutional records on shared devices. |
| **Estimable** | Yes | Highly straightforward workflow with clear modal and redirect behavior. |
| **Small** | Yes | Strictly addresses session exit. |
| **Testable** | Yes | Verifiable through UI state and URL access interception. |


---

## Story ID: US-009
- **Title:** Class Curriculum Subject Registration, Duplicate Prevention and Removal
- **Module:** Academic Subject Management
- **Priority:** High
- **User Role:** Administrator (`admin`)
- **Story Type:** Functional / Data Management

### User Story Statement
As an Administrator,  
I want to register academic subjects for specific classes, prevent duplicate subject names within the same class, and delete outdated subjects,  
So that the school's academic curriculum is accurately established as a foundation for timetables, exams, syllabus uploads, and study notes.

### Business Context
Before schedules, examinations, syllabi, or lecture notes can be created, the school curriculum must define which subjects are taught in each grade level. Enforcing subject uniqueness within each class prevents duplicate course offerings and conflicting timetable entries.

### Scope
- **In Scope:** Subject registration form (`admin_panel/subjects.php`); selection of target Class; entering Subject Name; validation against duplicate subject names in the same class in `subjects` table; generating unique Subject ID (`class + uniqid()`); inserting into `subjects`; tabular list of registered subjects; subject deletion (`deleteSubject.php`).
- **Out of Scope:** Assigning subject teachers (handled in US-004), grading criteria (handled in US-017).

### Preconditions
1. User must be authenticated as an `admin`.
2. Valid classes must be available in the system.

### Detailed Functional Description
1. Administrator navigates to Curriculum Subjects (`admin_panel/subjects.php`).
2. Administrator selects a Class from the dropdown and types the Subject Name (e.g., "Physics", "Chemistry").
3. Administrator clicks `"Add Subject"`.
4. The system validates that both Class and Subject Name are provided.
5. System checks `subjects` table for an existing record matching both `class` and `subject_name`.
   - If match found: System rejects the submission and displays `"This subject already exists!"`.
6. If unique:
   - Generates a unique Subject ID (e.g. `12c6672ac911a253`).
   - Inserts record into `subjects` (`subject_id`, `subject_name`, `class`).
   - Returns `"success"` and appends the new subject to the registered subjects table.
7. To remove a subject, administrator clicks the "Delete" button next to a subject row.
   - System invokes `assets/deleteSubject.php` by `s_no`.
   - Deletes the row from `subjects` table and refreshes the subject listing.

### Business Rules
- **BR-028 (Class-Level Subject Uniqueness):** A subject name must be strictly unique within any given class. The same subject name (e.g., "English") may exist across different classes, but cannot be added twice to the same class.
- **BR-029 (Curriculum Prerequisite):** Configured subjects serve as master data for examinations, syllabus uploads, notes distribution, and timetable slots.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Class (`class`) | Academic class / grade level | Yes | String | Dropdown / Text (e.g., `12c`, `10th`) | Must select a valid class. | `12c` |
| Subject Name (`subject`) | Official title of academic course | Yes | String | Alphabetic / Alphanumeric text | Max 100 characters; cannot be blank. | `Physics` |

### Acceptance Criteria
- **AC-042: Successfully Add New Subject to Class**
  - **Scenario:** Administrator adds a unique subject to an existing class.
  - **Conditions:** Class is `12c`, Subject Name is `Biology`; combination does not exist.
  - **Expected Behavior:** System validates uniqueness and inserts record into `subjects`.
  - **Expected Outcome:** System returns `"success"`; `Biology` appears in the subject table for Class 12c.
- **AC-043: Prevent Duplicate Subject in Same Class**
  - **Scenario:** Administrator attempts to add a subject that already exists in that class.
  - **Conditions:** Subject `Hindi` already exists in Class `12c`.
  - **Expected Behavior:** System identifies duplicate `class` and `subject_name`.
  - **Expected Outcome:** Insertion aborted; system displays `"This subject already exists!"`; no duplicate row created.
- **AC-044: Permit Same Subject Name in Different Classes**
  - **Scenario:** Administrator adds a subject with a name that exists in a different class.
  - **Conditions:** `Hindi` exists in Class `12c`; administrator adds `Hindi` to Class `10th`.
  - **Expected Behavior:** Uniqueness check passes because class differs.
  - **Expected Outcome:** Subject created successfully for Class `10th`.
- **AC-045: Validation on Missing Mandatory Inputs**
  - **Scenario:** Administrator submits subject form without selecting a class or entering a name.
  - **Conditions:** Empty Subject Name or unselected class.
  - **Expected Behavior:** Client-side validation blocks submission; backend returns `"Invalid request"`.
  - **Expected Outcome:** Form submission halted; user prompted to supply required fields.
- **AC-046: Successful Deletion of Subject**
  - **Scenario:** Administrator deletes an existing subject from the list.
  - **Conditions:** Subject exists in table (`s_no = 3`).
  - **Expected Behavior:** System executes DELETE query on `subjects` for that `s_no`.
  - **Expected Outcome:** Row removed from database and UI table.

### Test Data Requirements
- Target Class: `12c`
- New Subject: `Computer Science`
- Existing Duplicate Subject: `Hindi` (in Class `12c`)

### Dependencies & Isolation
- **Dependencies:** Active Admin session.
- **Testing in Isolation:** Open `/admin_panel/subjects.php` and test additions, duplicate checks, and deletions directly.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Standalone curriculum setup; does not depend on teachers or students. |
| **Negotiable** | Yes | Details curriculum setup rules rather than database column types. |
| **Valuable** | Yes | Fundamental master data needed by all downstream academic modules. |
| **Estimable** | Yes | Simple create/read/delete workflow with a clear duplicate constraint. |
| **Small** | Yes | Strictly addresses subject record management. |
| **Testable** | Yes | Duplicate warnings and table changes are easily verified. |


---

## Story ID: US-024
- **Title:** Personal Profile Updating, To-Do Reminders Lifecycle and Theme/Language Settings
- **Module:** User Workspace & UI Personalization
- **Priority:** Low
- **User Role:** Authenticated User (Administrator, Teacher, Student, Owner)
- **Story Type:** Functional / UI Personalization

### User Story Statement
As an authenticated user,  
I want to update my personal profile contact info, manage a personal to-do reminders list, toggle between Light and Dark interface themes, and select my preferred display language,  
So that my contact details remain current, my daily tasks are tracked, and the portal interface is customized to my visual and linguistic preferences.

### Business Context
User productivity is enhanced when users can customize their environment, maintain personal to-do checklists, adjust display modes for low-light environments, and access the interface in their native language.

### Scope
- **In Scope:** Profile management (`admin_panel/settings.php`, `teacher_panel/settings.php`, `updateProfile.php`); updating Phone, Address, City, Zip, State; profile picture upload and removal (`updateProfilePic.php`, `removeProfilePic.php`); personal to-do reminder creation, completion toggle, and deletion (`addReminder.php`, `fetchReminders.php`, `changeReminderStatus.php`, `deleteReminder.php`) in `reminders` table; Light/Dark theme toggling persisted to `users.theme` (`themeSet.php`, `user_theme.php`); multi-language selection widget via Google Translator (`oranbyte-google-translator.js`).
- **Out of Scope:** Email address modification (emails serve as immutable unique login identifiers).

### Preconditions
1. User must be authenticated in their respective portal.

### Detailed Functional Description
1. **Personal Profile Updates:**
   - User navigates to Settings / Workspace (`settings.php`).
   - Profile view displays Name, Email (disabled/read-only), Role, and editable fields: Phone Number, Street Address, City, Zip Code, and State.
   - User modifies contact info and clicks `"Update Profile"`.
   - `updateProfile.php` validates input and executes `UPDATE` on the user's demographic record (`admins`, `teachers`, or `students`).
   - User can upload a new profile picture (validating `jpg`, `jpeg`, `png`) or click "Remove Picture" to revert to default `1701517055user.png`.
2. **Personal To-Do Reminders Lifecycle:**
   - On the settings/dashboard workspace, user accesses the Reminders widget.
   - User types a task reminder (e.g., "Post daily homework", "Prepare mid-term question paper") into `#reminder-input` and clicks `"Add"`.
   - `addReminder.php` inserts a row into `reminders` (`id = $_SESSION['uid']`, `message`, `status = 'pending'`).
   - The task appears in the checklist with an unchecked circle.
   - User clicks the status circle: `changeReminderStatus.php` toggles status between `'pending'` and `'completed'` (striking through text).
   - User clicks the trash icon: `deleteReminder.php` deletes the reminder row from the database.
3. **Theme & Language Personalization:**
   - User clicks the Theme Toggle icon (Sun / Moon) in the header.
   - Client-side script toggles `dark-theme` CSS class on `<body>` and invokes `themeSet.php`, saving `'dark'` or `'light'` into `users.theme`.
   - On subsequent logins, the user's saved theme preference is automatically loaded from the database.
   - User clicks the Multi-Language dropdown (`#oranbyte-google-translator`): Selects preferred language (e.g. Spanish, French, Hindi, German), and the page content translates dynamically.

### Business Rules
- **BR-070 (Email Immutability):** Users cannot change their registered account email address in the self-service profile settings.
- **BR-071 (Reminder User Isolation):** Reminders are private to the individual user; queries must strictly filter by `reminders.id = $_SESSION['uid']`.
- **BR-072 (Theme Persistence):** Selected UI theme (Light or Dark) must be persisted in the database (`users.theme`) so that it applies across sessions and devices.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Phone (`phone`) | Personal contact phone | Yes | String | 10-15 digits | Numeric contact string. | `9876543210` |
| Address (`address`) | Home street address | Yes | String | Plaintext characters | Max 512 characters. | `78 Sector 14` |
| City (`city`) | City of residence | Yes | String | Plaintext characters | Max 50 characters. | `Gurugram` |
| Zip (`zip`) | Postal zip code | Yes | String | Alphanumeric | Max 20 characters. | `122001` |
| State (`state`) | State / Province | Yes | String | Plaintext characters | Max 50 characters. | `Haryana` |
| Reminder Message (`msg`) | Personal to-do text | Yes | String | Plaintext characters | Max 2000 characters; cannot be blank. | `Review chemistry exam draft` |
| Theme (`theme`) | Visual color palette | Yes | String | `'light'` or `'dark'` | Persisted in database. | `dark` |

### Acceptance Criteria
- **AC-104: Successfully Update Contact Information**
  - **Scenario:** Teacher updates phone number and city in Settings.
  - **Conditions:** Valid phone `9876543210` and city `Gurugram`.
  - **Expected Behavior:** System updates demographic record.
  - **Expected Outcome:** System confirms update; new phone and city persist upon page reload.
- **AC-105: Create and Display Personal To-Do Reminder**
  - **Scenario:** User creates a new task reminder.
  - **Conditions:** Non-empty reminder text: `"Schedule parent-teacher conference"`.
  - **Expected Behavior:** System inserts record into `reminders` with `status = 'pending'`.
  - **Expected Outcome:** New task card appears in checklist; status defaults to pending.
- **AC-106: Toggle Reminder Completion Status**
  - **Scenario:** User clicks status circle on a pending reminder.
  - **Conditions:** Reminder currently has `status = 'pending'`.
  - **Expected Behavior:** System executes `UPDATE reminders SET status = 'completed'`.
  - **Expected Outcome:** Reminder text renders with strike-through styling; status updates in database.
- **AC-107: Delete Personal Reminder**
  - **Scenario:** User clicks trash icon on a reminder.
  - **Conditions:** Reminder exists (`s_no = 70`).
  - **Expected Behavior:** System executes DELETE on `reminders` for that `s_no`.
  - **Expected Outcome:** Reminder card is immediately removed from the interface.
- **AC-108: Toggle and Persist Dark Theme Mode**
  - **Scenario:** User clicks the Moon theme toggle icon.
  - **Conditions:** User is currently in Light mode.
  - **Expected Behavior:** System applies `dark-theme` CSS class and calls `themeSet.php`.
  - **Expected Outcome:** Interface switches to dark background; `users.theme` updates to `'dark'`; logging out and back in restores Dark mode automatically.
- **AC-109: Multi-Language Translation Execution**
  - **Scenario:** User selects a different language from the Google Translator widget.
  - **Conditions:** Page loaded with translation widget.
  - **Expected Behavior:** Script translates page labels and text to the selected language.
  - **Expected Outcome:** Navigation links, headings, and buttons render in the chosen language.

### Test Data Requirements
- User Account: Any authenticated role (`admin@gmail.com`, `teacher@gmail.com`)
- New Phone: `9988776655`, New City: `Pune`
- Test Reminder: `Submit final grades before Friday`

### Dependencies & Isolation
- **Dependencies:** Active authenticated session.
- **Testing in Isolation:** Open `/admin_panel/settings.php` or `/teacher_panel/settings.php` to test profile editing, reminder workflows, theme toggling, and language selection.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Personal workspace settings operate independently of academic records. |
| **Negotiable** | Yes | Focuses on personalization preferences and task tracking behaviors. |
| **Valuable** | Yes | Provides daily personal productivity and accessibility for all users. |
| **Estimable** | Yes | Distinct, well-bounded UI actions (profile save, to-do CRUD, theme flag). |
| **Small** | Yes | Cohesive personalization and workspace capability. |
| **Testable** | Yes | Profile changes, to-do states, and dark mode persistence are visually testable. |
