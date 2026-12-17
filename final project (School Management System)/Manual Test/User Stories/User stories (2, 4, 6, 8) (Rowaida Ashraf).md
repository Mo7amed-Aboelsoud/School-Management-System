# USER STORIES - PERSON 1 (US-002, US-004, US-006, US-008)

Reference: see 01_PROJECT_OVERVIEW for roles, environment and default credentials.
This set is self-contained: it does not depend on data or work from any other person.

---

## Story ID: US-002
- **Title:** Self-Service Password Reset via Email OTP Verification
- **Module:** Authentication & Access Control
- **Priority:** Medium
- **User Role:** Unauthenticated User (All Roles)
- **Story Type:** Functional / Security

### User Story Statement
As an unauthenticated user who has forgotten their password,  
I want to request a one-time verification code sent to my registered email address, verify the code, and set a new password,  
So that I can regain access to my account without administrative intervention.

### Business Context
Users occasionally forget login credentials. A self-service recovery mechanism reduces administrative overhead and minimizes downtime for teachers, students, and staff members by allowing secure automated recovery through an email One-Time Password (OTP).

### Scope
- **In Scope:** Switching between Login and Forgot Password UI views without page reload; email entry and domain MX check validation; generation of a 6-digit numeric OTP; dispatch via PHPMailer; OTP entry and verification against `$_SESSION['otp']`; new password and confirm password matching validation; password strength check; password update in `users` table; automatic login session initialization upon successful reset.
- **Out of Scope:** SMS-based recovery, security questions, rate limiting / throttling OTP requests (not present in implementation).

### Preconditions
1. The user must have a registered email address in the `users` table.
2. The user's email domain must have valid DNS MX records.
3. The mail server (SMTP in `forgotPassword.php`) must be reachable for email delivery (or session OTP inspected during testing).

### Detailed Functional Description
1. On the login page, the user clicks `"Forgot password?"`.
2. The Login form hides and the `Forgot Password` form appears displaying an Email input field, a "Back to login?" link, and a "Send Code" button.
3. The user enters their email and clicks "Send Code".
4. The system validates the email format and executes a DNS check (`checkdnsrr`) to confirm the domain has MX records. It queries the `users` table for the email.
   - If not found: Returns error `"Email not found!"`.
   - If found: Generates a random 6-digit numeric OTP (`rand(100000, 999999)`), stores it in `$_SESSION['otp']`, sends it to the user's email, and transitions the UI to the `OTP Verification` form.
5. In the `OTP Verification` form, the user sees their email (read-only), an OTP input field, "back" link, "resend OTP?" link, and "Verify Code" button.
6. The user enters the OTP code and clicks "Verify Code".
   - If OTP matches: The system removes `$_SESSION['otp']`, displays a success notification, and reveals the `Create New Password` form.
   - If OTP does not match: The system returns `"Invalid OTP!"`.
7. In the `Create New Password` form, the user enters `New Password` and `Confirm Password`, with an option to toggle "Show password".
8. The system performs client-side password strength validation (checking length $\ge 8$, lowercase, uppercase, numbers, and special characters) and ensures New Password equals Confirm Password.
9. Upon clicking "Change password", the system hashes the new password with `PASSWORD_DEFAULT`, updates `users.password_hash`, automatically initializes `$_SESSION['uid']`, and redirects the user to their portal dashboard.

### Business Rules
- **BR-005 (Registered Email & MX Requirement):** OTP dispatch requires the email to exist in the database and its domain to resolve valid MX records.
- **BR-006 (OTP Length & Expiry):** OTP is a 6-digit integer stored in session. Matching clears the OTP to prevent replay.
- **BR-007 (Password Confirmation Parity):** The new password and confirmation password must be identical before submission.
- **BR-008 (Post-Reset Auto-Authentication):** Upon successful password change, the user is automatically logged in and redirected to their role portal without re-entering credentials.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Recovery Email | Account email for OTP delivery | Yes | String | Valid email address | Must exist in `users`; domain must have MX records. | `teacher@gmail.com` |
| OTP Code | 6-digit verification code | Yes | Numeric String | 6 digits (`000000`-`999999`) | Must match `$_SESSION['otp']`. | `582914` |
| New Password | New secret account password | Yes | String | $\ge 8$ chars, mixed case, numbers, special chars | Must meet strength check; cannot be empty. | `Password@2026` |
| Confirm Password | Re-entry of new password | Yes | String | Identical to New Password | Must match New Password exactly. | `Password@2026` |

### Acceptance Criteria
- **AC-010: Successful OTP Generation for Registered Email**
  - **Scenario:** User requests a password reset code for a valid account email.
  - **Conditions:** Email exists in `users` (`admin@gmail.com`) with valid MX domain.
  - **Expected Behavior:** System generates 6-digit OTP, saves in session, sends email, switches UI to OTP form.
  - **Expected Outcome:** OTP form is displayed; input field `#otpDisabledEmail` shows the entered email.
- **AC-011: Rejection of Unregistered Email on Reset Request**
  - **Scenario:** User requests OTP for an email not present in `users`.
  - **Conditions:** Email is `unknown_user_999@gmail.com`.
  - **Expected Behavior:** System checks database and finds 0 records.
  - **Expected Outcome:** Error message `"Email not found!"` is displayed in alert box; form does not advance.
- **AC-012: Successful Verification of Correct OTP**
  - **Scenario:** User enters the exact 6-digit code received.
  - **Conditions:** Input matches `$_SESSION['otp']`.
  - **Expected Behavior:** System unsets `$_SESSION['otp']` and displays password reset form.
  - **Expected Outcome:** UI transitions to `#createNewPassword-form`.
- **AC-013: Rejection of Incorrect OTP Code**
  - **Scenario:** User enters an incorrect 6-digit code.
  - **Conditions:** Generated OTP is `123456`; user inputs `999999`.
  - **Expected Behavior:** System rejects verification request.
  - **Expected Outcome:** Alert displays `"Invalid OTP!"`; UI remains on OTP verification form.
- **AC-014: Validation of Password Mismatch**
  - **Scenario:** User enters differing values in New Password and Confirm Password.
  - **Conditions:** New Password is `Alpha123!`, Confirm Password is `Beta123!`.
  - **Expected Behavior:** System flags mismatch.
  - **Expected Outcome:** Validation message `"New password and confirm password are not same!"` is shown; submission blocked.
- **AC-015: Password Update and Automatic Session Initialization**
  - **Scenario:** User submits matching valid new password.
  - **Conditions:** Valid password meeting criteria submitted after verified OTP.
  - **Expected Behavior:** System updates `users.password_hash` with new bcrypt hash, assigns `$_SESSION['uid']`.
  - **Expected Outcome:** User is automatically logged in and redirected to their role's dashboard.

### Test Data Requirements
- Existing Account Email: `teacher@gmail.com`
- Unregistered Email: `fakepupil@gmail.com`
- Valid New Password: `Secure#2026Pass`
- Mismatched Password: `PassOne123!` vs `PassTwo123!`

### Dependencies & Isolation
- **Dependencies:** PHP session enabled; PHPMailer configuration (or testing in an environment where session OTP can be inspected).
- **Testing in Isolation:** The OTP value can be inspected directly in `$_SESSION['otp']` to test step 6 without relying on external SMTP delivery.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Operates independently from daily portal workflows. |
| **Negotiable** | Yes | Focuses on multi-step recovery requirements rather than internal mail transport libraries. |
| **Valuable** | Yes | Enables self-service account recovery, eliminating administrative dependency. |
| **Estimable** | Yes | Consists of clearly separated stages: email check, OTP match, and password update. |
| **Small** | Yes | Cohesive recovery capability. |
| **Testable** | Yes | Every step has observable state changes and distinct UI responses. |


---

## Story ID: US-004
- **Title:** Teacher Profile Registration with Auto-Generated Password Provisioning
- **Module:** Teacher Profile Management
- **Priority:** High
- **User Role:** Administrator (`admin`)
- **Story Type:** Functional / Data Management

### User Story Statement
As an Administrator,  
I want to register a new teacher by providing their personal, academic assignment, contact, and guardian details,  
So that the teacher is officially onboarded, their profile is stored, and an authenticated login account is automatically provisioned using their date of birth as their default password.

### Business Context
When hiring new educational faculty, administrators must register their professional profile, assign their primary teaching subject and homeroom class/section, record emergency guardian contacts, and provision login credentials so the instructor can begin entering attendance and grades.

### Scope
- **In Scope:** Teacher registration form (`admin_panel/teacher.php`); validation of unique email address in `users` table; generation of unique teacher ID (`T` followed by timestamp); storage in `teachers`, `teacher_guardian`, and `users` tables; automatic password generation derived by stripping hyphens from Date of Birth (`DDMMYYYY`) and hashing with Bcrypt; default profile picture assignment (`1701517055user.png`); role assignment as `teacher`.
- **Out of Scope:** Teacher salary configuration (handled under Owner payroll), editing teacher profiles (handled under US-005).

### Preconditions
1. User must be authenticated as an `admin`.
2. Existing classes and subjects should be configured for realistic dropdown selection.

### Detailed Functional Description
1. The administrator navigates to the Teacher Management page (`admin_panel/teacher.php`).
2. The administrator fills out the registration form across three sections:
   - **Personal & Academic:** First Name, Last Name, Class, Section, Subject, Gender, Date of Birth.
   - **Contact & Address:** Phone Number, Email Address, Address, City, Zip Code, State.
   - **Guardian / Emergency Contact:** Guardian Name, Guardian Phone, Guardian Address, Guardian City, Guardian Zip, Relationship.
3. The administrator clicks `"Submit"`.
4. The system validates that all required fields are filled.
5. The system queries the `users` table to verify that the submitted Email does not already belong to an existing user.
   - If email exists: The registration is rejected with the message `"Email already exists!"`.
6. If email is unique:
   - Generates a unique Teacher ID: `"T" . time()` (e.g., `T1718791191`).
   - Normalizes Date of Birth to `d-m-Y`.
   - Inserts the primary record into `teachers` table with default image `"1701517055user.png"`.
   - Inserts guardian record into `teacher_guardian` linked by Teacher ID.
   - Extracts the default password by removing hyphens from the date of birth (e.g., `19-06-2000` $\rightarrow$ `19062000`), hashes it using `password_hash()`, and creates the login account in `users` with `role = 'teacher'` and `theme = 'light'`.
7. The system returns `"success"`, displays a confirmation alert, and the new teacher appears in the teacher directory.

### Business Rules
- **BR-012 (Unique Email Constraint):** Every teacher email must be strictly unique across the entire `users` table. Duplicate registration must be prevented.
- **BR-013 (Auto-Provisioned DOB Password):** The initial login password for a new teacher must be automatically set to their Date of Birth in `DDMMYYYY` format (without hyphens or slashes).
- **BR-014 (Multi-Table Relational Atomic Persistence):** A teacher's registration must populate three tables simultaneously (`teachers`, `teacher_guardian`, `users`) linked by the identical unique Teacher ID.
- **BR-015 (Default Profile Image):** Newly created teachers must be assigned the default system user placeholder image (`1701517055user.png`).

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| First Name (`fname`) | Teacher's first name | Yes | String | Alphabetic characters | Max 100 characters; cannot be blank. | `Ramesh` |
| Last Name (`lname`) | Teacher's last name | Yes | String | Alphabetic characters | Max 100 characters; cannot be blank. | `Sharma` |
| Class (`class`) | Assigned homeroom class | Yes | String | Alphanumeric (e.g., `10th`, `12c`) | Max 20 characters. | `12c` |
| Section (`section`) | Assigned class section | Yes | String | Character (`A`, `B`, `C`) | Max 20 characters. | `A` |
| Subject (`subject`) | Primary teaching subject | Yes | String | Text | Max 50 characters. | `Physics` |
| Gender (`gender`) | Teacher's gender | Yes | String | `Male`, `Female`, `Other` | Dropdown selection. | `Male` |
| Date of Birth (`dob`) | Teacher's birth date | Yes | Date String | `YYYY-MM-DD` (converted to `DD-MM-YYYY`) | Valid calendar date. | `1990-05-15` |
| Phone (`phone`) | Teacher's contact phone | Yes | String | 10-15 digits | Numeric contact string. | `9876543210` |
| Email (`email`) | Official login email | Yes | String | Valid email address | Must be unique across `users` table. | `rsharma@school.org` |
| Address (`address`) | Residential street address | Yes | String | Text | Max 512 characters. | `45 Green Park Avenue` |
| City (`city`) | City of residence | Yes | String | Text | Max 50 characters. | `Jaipur` |
| Zip Code (`zip`) | Postal code | Yes | String | Alphanumeric / Postal digits | Max 20 characters. | `302001` |
| State (`state`) | State / Province | Yes | String | Text | Max 50 characters. | `Rajasthan` |
| Guardian Name (`guardian`) | Emergency contact full name | Yes | String | Text | Max 256 characters. | `Sunita Sharma` |
| Guardian Phone (`gphone`) | Emergency contact phone | Yes | String | 10-15 digits | Numeric contact string. | `9876543211` |
| Guardian Address (`gaddress`) | Emergency contact address | Yes | String | Text | Max 256 characters. | `45 Green Park Avenue` |
| Guardian City (`gcity`) | Emergency contact city | Yes | String | Text | Max 50 characters. | `Jaipur` |
| Guardian Zip (`gzip`) | Emergency postal code | Yes | String | Alphanumeric | Max 20 characters. | `302001` |
| Relation (`relation`) | Relationship to teacher | Yes | String | Text (e.g., `Spouse`, `Father`) | Max 100 characters. | `Spouse` |

### Acceptance Criteria
- **AC-020: Successful Teacher Registration and Account Creation**
  - **Scenario:** Administrator submits complete, valid teacher information with a unique email.
  - **Conditions:** Admin is logged in; all mandatory fields populated; email `rsharma@school.org` does not exist in `users`; DOB is `15-05-1990`.
  - **Expected Behavior:** System creates records in `teachers`, `teacher_guardian`, and `users`. It hashes default password `15051990`.
  - **Expected Outcome:** System returns `"success"`; UI displays confirmation; teacher appears in directory; user can authenticate with email and password `15051990`.
- **AC-021: Rejection on Duplicate Teacher Email**
  - **Scenario:** Administrator attempts to register a teacher with an email that is already registered.
  - **Conditions:** Email is `teacher@gmail.com` (existing user).
  - **Expected Behavior:** System identifies duplicate email in `users` table.
  - **Expected Outcome:** Registration is aborted; system returns message `"Email already exists!"`; no duplicate records are created.
- **AC-022: Validation of Missing Required Fields**
  - **Scenario:** Administrator attempts to submit teacher form with one or more required fields omitted.
  - **Conditions:** First Name or Phone or Date of Birth is left blank.
  - **Expected Behavior:** Client-side HTML5 validation highlights the missing input.
  - **Expected Outcome:** Form is not submitted to backend; validation error prompts user to complete the field.
- **AC-023: Verification of Default Image Assignment**
  - **Scenario:** Inspecting the newly created teacher's record.
  - **Conditions:** Teacher successfully created.
  - **Expected Behavior:** System assigns default placeholder.
  - **Expected Outcome:** Teacher record image column is set to `"1701517055user.png"`.

### Test Data Requirements
- Valid New Teacher: Name: `Sunil Verma`, Class: `10th`, Section: `B`, Subject: `Mathematics`, DOB: `1988-10-25` (Default Password: `25101988`), Email: `sverma@school.edu`, Phone: `9123456780`.
- Duplicate Email Data: Existing email `teacher@gmail.com`.

### Dependencies & Isolation
- **Dependencies:** Active Admin session.
- **Testing in Isolation:** Administrator can navigate directly to `/admin_panel/teacher.php` and submit the registration form. Verification of the new account can be executed immediately on `login.php`.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Can be executed independently; does not require prior teacher data. |
| **Negotiable** | Yes | Details business requirements of teacher onboarding rather than SQL queries. |
| **Valuable** | Yes | High business value: allows administrative staff to provision new instructors. |
| **Estimable** | Yes | Form fields, validation rules, and hashing logic are strictly defined. |
| **Small** | Yes | Dedicated strictly to teacher record creation. |
| **Testable** | Yes | Observable via UI success message, directory update, and new account login verification. |


---

## Story ID: US-006
- **Title:** Student Enrollment and Demographic/Guardian Profile Registration
- **Module:** Student Enrollment & Management
- **Priority:** High
- **User Role:** Administrator (`admin`)
- **Story Type:** Functional / Data Management

### User Story Statement
As an Administrator,  
I want to enroll a new student by submitting their demographic details, academic class/section, guardian information, and optional photograph,  
So that the student is registered into the school roster and an authenticated student login account is created with their date of birth as default password.

### Business Context
Student admission is a foundational school business process. The administrator must capture personal identity, academic placement, parent/guardian contact info, and provision student portal access so the pupil can access attendance, exam results, and study materials.

### Scope
- **In Scope:** Student registration form (`admin_panel/student.php`); validation of unique email in `users`; student ID generation (`S` followed by timestamp); profile photo upload handling (`jpg`, `jpeg`, `png`) with storage in `studentUploads/`; default image assignment if omitted; relational insertion into `students`, `student_guardian`, and `users`; auto-generated password derived from Date of Birth (`DDMMYYYY`) hashed with Bcrypt; default role `student`.
- **Out of Scope:** Student fee payment transactions (handled in student/owner fee panels), bus service assignment (handled under Transportation).

### Preconditions
1. User must be authenticated as `admin`.
2. Target Class and Section must exist.

### Detailed Functional Description
1. Administrator navigates to Student Management (`admin_panel/student.php`).
2. Fills out the student registration form:
   - **Student Identity:** First Name, Last Name, Father's Name, Date of Birth, Gender, Class, Section, Student Photo file upload.
   - **Contact & Address:** Phone Number, Email Address, Address, City, Zip Code, State.
   - **Guardian Info:** Guardian Name, Guardian Phone, Guardian Address, Guardian City, Guardian Zip, Relationship.
3. Clicks `"Submit"`.
4. The system validates mandatory fields and checks if Email exists in `users`.
   - If email exists: Rejects with `"Email already exists!"`.
5. If image is uploaded:
   - Checks extension against `['png', 'jpeg', 'jpg']`. If invalid, rejects with `"Invalid image format! (jpg, png, jpeg)"`.
   - Saves file to `studentUploads/` named as `uniqueId + timestamp + extension`.
6. Inserts record into `students` table.
7. Inserts guardian record into `student_guardian`.
8. Strips hyphens from Date of Birth (`DD-MM-YYYY` $\rightarrow$ `DDMMYYYY`), hashes password with Bcrypt, and inserts record into `users` with `role = 'student'`.
9. Returns `"success"` (or `"Image upload failed! (Student successfully added)"` if image move fails) and updates directory table.

### Business Rules
- **BR-019 (Student Email Uniqueness):** The email must be unique across all system users.
- **BR-020 (DOB Default Password):** Student's initial password is strictly their Date of Birth in `DDMMYYYY` format.
- **BR-021 (Allowed Image Formats):** Student profile pictures strictly permit `jpg`, `jpeg`, and `png` extensions.
- **BR-022 (Relational Student Integrity):** Enrollment must atomically create records in `students`, `student_guardian`, and `users`.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| First Name (`fname`) | Student first name | Yes | String | Alphabetic characters | Max 100 characters. | `Aarav` |
| Last Name (`lname`) | Student last name | Yes | String | Alphabetic characters | Max 100 characters. | `Patel` |
| Father's Name (`father`) | Father / Parent name | Yes | String | Text | Max 200 characters. | `Vikram Patel` |
| Date of Birth (`dob`) | Date of birth | Yes | Date String | `YYYY-MM-DD` | Converted to `DD-MM-YYYY`. | `2008-08-14` |
| Gender (`gender`) | Student gender | Yes | String | `Male`, `Female`, `Other` | Dropdown selection. | `Male` |
| Class (`class`) | Enrolled class | Yes | String | Alphanumeric (e.g. `10th`, `12c`) | Max 20 characters. | `12c` |
| Section (`section`) | Enrolled section | Yes | String | Text (`A`, `B`, `C`) | Max 50 characters. | `A` |
| Image (`image`) | Student portrait photo | No | Binary File | `.png`, `.jpg`, `.jpeg` | Max upload size; format validated. | `student_photo.jpg` |
| Phone (`phone`) | Contact phone | Yes | String | 10-15 digits | Numeric contact string. | `9812345678` |
| Email (`email`) | Official login email | Yes | String | Valid email address | Unique in `users`. | `apatel@school.org` |
| Address (`address`) | Home street address | Yes | String | Text | Max 200 characters. | `12 Station Road` |
| City (`city`) | City of residence | Yes | String | Text | Max 50 characters. | `Ahmedabad` |
| Zip (`zip`) | Postal code | Yes | String | Alphanumeric | Max 20 characters. | `380001` |
| State (`state`) | State / Province | Yes | String | Text | Max 50 characters. | `Gujarat` |
| Guardian Name (`guardian`) | Primary guardian name | Yes | String | Text | Max 200 characters. | `Vikram Patel` |
| Guardian Phone (`gphone`) | Primary guardian phone | Yes | String | 10-15 digits | Numeric contact string. | `9812345679` |
| Guardian Address (`gaddress`) | Guardian street address | Yes | String | Text | Max 200 characters. | `12 Station Road` |
| Guardian City (`gcity`) | Guardian city | Yes | String | Text | Max 100 characters. | `Ahmedabad` |
| Guardian Zip (`gzip`) | Guardian postal code | Yes | String | Alphanumeric | Max 50 characters. | `380001` |
| Relation (`relation`) | Relationship to student | Yes | String | Text | Max 256 characters. | `Father` |

### Acceptance Criteria
- **AC-028: Successful Student Enrollment with Photo**
  - **Scenario:** Administrator enrolls student with complete data and valid JPEG photo.
  - **Conditions:** Email `apatel@school.org` is unique; DOB is `14-08-2008`.
  - **Expected Behavior:** System saves photo to `studentUploads/`, creates records in `students`, `student_guardian`, and `users` with hashed password `14082008`.
  - **Expected Outcome:** System returns `"success"`; student appears in directory; student can log in using `apatel@school.org` and password `14082008`.
- **AC-029: Successful Enrollment with Default Photo**
  - **Scenario:** Administrator enrolls student without uploading a photo.
  - **Conditions:** Photo field omitted; valid mandatory data.
  - **Expected Behavior:** Image defaults to `"1701517055user.png"`.
  - **Expected Outcome:** Student created successfully with default user avatar.
- **AC-030: Rejection on Unsupported Image Extension**
  - **Scenario:** Administrator attempts to upload a `.pdf` or `.gif` as student photo.
  - **Conditions:** File extension is `.gif`.
  - **Expected Behavior:** System detects unsupported format.
  - **Expected Outcome:** System returns `"Invalid image format! (jpg, png, jpeg)"`; no records created.
- **AC-031: Rejection on Duplicate Student Email**
  - **Scenario:** Administrator submits student with an email that already exists.
  - **Conditions:** Email is `student@gmail.com`.
  - **Expected Behavior:** System identifies duplicate email in `users`.
  - **Expected Outcome:** System returns `"Email already exists!"`; enrollment aborted.

### Test Data Requirements
- Valid Student: Name: `Ananya Roy`, Class: `12c`, Section: `A`, DOB: `2006-11-20` (Password: `20112006`), Email: `aroy@school.edu`, Phone: `9876501234`.
- Duplicate Email: `student@gmail.com`.
- Invalid Image File: `test_document.pdf`.

### Dependencies & Isolation
- **Dependencies:** Active Admin session.
- **Testing in Isolation:** Administrator submits enrollment form directly on `/admin_panel/student.php`. Login verified immediately at `/login.php`.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Operates independently of teacher or course schedules. |
| **Negotiable** | Yes | Emphasizes enrollment data requirements rather than PHP file upload mechanics. |
| **Valuable** | Yes | Fundamental administrative capability required for all student lifecycle activities. |
| **Estimable** | Yes | Explicit fields, concrete format constraints, and defined password rules. |
| **Small** | Yes | Focused on student record creation. |
| **Testable** | Yes | Verifiable via UI confirmation, database persistence, and student portal login. |


---

## Story ID: US-008
- **Title:** Teacher-Student Classroom Feedback and Direct Message Exchange
- **Module:** Student Enrollment & Management
- **Priority:** Medium
- **User Role:** Teacher (`teacher`)
- **Story Type:** Functional / Communication

### User Story Statement
As a Teacher,  
I want to select a student from my class roster, write and send direct feedback messages, and view/delete past message logs,  
So that I can communicate academic guidance, behavioral notes, and commendations directly to individual students.

### Business Context
Instructors need an individualized channel to provide feedback, reprimand behavioral lapses, or acknowledge academic progress. Maintaining a logged feedback thread allows teachers to monitor ongoing communication with each pupil.

### Scope
- **In Scope:** Teacher feedback panel (`teacher_panel/student.php`); AJAX student selection; displaying student details and past feedback thread (`getStudentDetailsAndFeedback.php`); composing and sending new text messages (`sendFeedback.php`); inserting into `feedback` table; real-time append to thread; deleting feedback messages (`deleteFeedbackWithId.php`).
- **Out of Scope:** Student response messages (system implements teacher-to-student unidirectional messages), push notifications.

### Preconditions
1. User must be authenticated as a `teacher`.
2. Students must be enrolled in classes accessible by the teacher.

### Detailed Functional Description
1. Teacher navigates to Student Management (`teacher_panel/student.php`) and locates a student.
2. Teacher clicks on the student row to open the Feedback & Details side-panel.
3. System executes `getStudentDetailsAndFeedback.php`, displaying the student's photo, name, DOB, phone, email, and the chronological list of past feedback messages with timestamps and trash can delete icons.
   - If no previous feedback exists, displays `"No Feedbacks"`.
4. Teacher types a message into the textarea (`#feedback-message`) and clicks `"Send"`.
5. The system validates that message text is not empty.
6. System executes `sendFeedback.php`, inserting a new row into `feedback` with `sender_id = $_SESSION['uid']`, `receiver_id = studentId`, `msg = message`, and `timestamp = current_timestamp()`.
7. On success, returns `{"status":"success","msg":"successfully sent!"}`.
8. The UI clears the input textarea and appends the new feedback card with current date and delete icon directly into the conversation stream without full page reload.
9. To delete a feedback message, the teacher clicks the red trash icon on a message card. System executes `deleteFeedbackWithId.php` and removes the message card from view.

### Business Rules
- **BR-025 (Sender-Receiver Integrity):** The sender ID must strictly be captured from the active teacher session (`$_SESSION['uid']`), and the receiver ID must be a valid student ID.
- **BR-026 (Non-Empty Message):** Feedback messages must contain non-empty text; blank messages cannot be sent.
- **BR-027 (Author Deletion Rights):** Teachers can delete messages they have sent from the student's feedback history.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Feedback Message (`message`) | Content of feedback / note | Yes | String | Plaintext characters | Max 500 characters; cannot be blank. | `Excellent improvement in chemistry test!` |
| Receiver ID (`receiver`) | Unique ID of recipient student | Yes | String | `S` followed by timestamp | Must match valid student record. | `S1718791292` |

### Acceptance Criteria
- **AC-037: Load Student Feedback Conversation Stream**
  - **Scenario:** Teacher selects a student with existing feedback history.
  - **Conditions:** Teacher is logged in; student `S1718791292` has past feedback messages.
  - **Expected Behavior:** System queries `feedback` table for matching `sender_id` and `receiver_id`.
  - **Expected Outcome:** Feedback panel renders existing messages with timestamps and delete buttons.
- **AC-038: Empty State Display When No Feedback Exists**
  - **Scenario:** Teacher selects a student who has never received feedback.
  - **Conditions:** Zero matching records in `feedback` table.
  - **Expected Behavior:** System detects empty result.
  - **Expected Outcome:** Feedback panel displays `"No Feedbacks"` placeholder text.
- **AC-039: Successfully Send New Feedback Message**
  - **Scenario:** Teacher types a valid feedback message and clicks "Send".
  - **Conditions:** Non-empty message text: `"Please revise Chapter 4 over the weekend"`.
  - **Expected Behavior:** System inserts record into `feedback` table.
  - **Expected Outcome:** Message input clears; new card appears at the bottom of the thread with today's date; success status returned.
- **AC-040: Prevent Submission of Blank Feedback**
  - **Scenario:** Teacher clicks "Send" with an empty message field.
  - **Conditions:** Textarea is empty or whitespace only.
  - **Expected Behavior:** System prevents transmission.
  - **Expected Outcome:** No record created; error notification or client-side prompt displayed.
- **AC-041: Delete Feedback Message**
  - **Scenario:** Teacher clicks the trash icon on an existing feedback card.
  - **Conditions:** Feedback record `s_no = 7` is visible.
  - **Expected Behavior:** System deletes row from `feedback` table.
  - **Expected Outcome:** Message card is immediately removed from the feedback panel.

### Test Data Requirements
- Teacher Account: `teacher@gmail.com`
- Student Account: `S1718791292`
- Sample Message: `"Homework submitted on time. Keep up the good work!"`

### Dependencies & Isolation
- **Dependencies:** Active Teacher session; at least one enrolled student.
- **Testing in Isolation:** Log into Teacher Portal, navigate to `/teacher_panel/student.php`, select default student `Student kumar`, and interact with the feedback pane.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Can be tested in isolation using any existing student. |
| **Negotiable** | Yes | Focuses on teacher messaging workflow and audit logging. |
| **Valuable** | Yes | Supports pedagogical communication between instructor and student. |
| **Estimable** | Yes | Simple CRUD workflow (Create, Read, Delete) on feedback records. |
| **Small** | Yes | Dedicated strictly to direct student feedback. |
| **Testable** | Yes | Real-time UI message card insertion, deletion, and database persistence. |
