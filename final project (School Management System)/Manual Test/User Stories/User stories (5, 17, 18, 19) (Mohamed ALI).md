# USER STORIES - PERSON 5 (US-005, US-017, US-018, US-019)

Reference: see 01_PROJECT_OVERVIEW for roles, environment and default credentials.
This set is self-contained: it does not depend on data or work from any other person.

---

## Story ID: US-005
- **Title:** Teacher Directory Search, Profile Modal Inspection and Account Deletion
- **Module:** Teacher Profile Management
- **Priority:** Medium
- **User Role:** Administrator (`admin`), Owner (`owner`)
- **Story Type:** Functional / Data Management

### User Story Statement
As an Administrator or School Owner,  
I want to view the roster of teachers, search by name, inspect a detailed profile modal (including emergency guardian information), and remove a teacher when necessary,  
So that I can effectively audit faculty records and keep the active teacher directory up to date.

### Business Context
Administrative leadership and school owners need immediate visibility into the teaching staff. They must be able to search specific teachers, view complete profiles and emergency contact details, and remove faculty members who have left the institution.

### Scope
- **In Scope:** Tabular display of teachers (`admin_panel/teacher.php`, `owner_panel/teacher-list.php`); live search filtering by name; opening a modal window displaying comprehensive teacher and guardian details (`fetchTeacherInfo.php`, `modal-teacher.php`); deleting a teacher record and cascading removal from `teachers`, `teacher_guardian`, `users`, and profile image deletion (`removeTeacher.php`).
- **Out of Scope:** Editing teacher credentials (handled in settings/workspace).

### Preconditions
1. User must be authenticated as `admin` or `owner`.
2. At least one teacher record must exist in the database.

### Detailed Functional Description
1. The user navigates to the Teacher Management / Teacher List page.
2. The page loads all registered teachers showing their Profile Image, Teacher ID, Full Name, Class, Section, Subject, Phone, and Email, along with action buttons ("View" / "Delete").
3. **Search Filtering:** The user types into the Search box. The system filters table rows in real-time matching the entered text against teacher names.
4. **Profile Modal Inspection:** The user clicks on a teacher's row or "View" button.
   - The system triggers an asynchronous fetch (`fetchTeacherInfo.php`).
   - A modal window displays: Teacher Photo, Full Name, Teacher ID, Subject, Assigned Class/Section, Date of Birth, Gender, Phone, Email, Residential Address, and Guardian Emergency Contact details (Guardian Name, Phone, Address, Relation).
5. **Teacher Deletion:** An Administrator clicks the "Delete" icon/button for a teacher.
   - The system prompts for confirmation.
   - Upon confirmation, `assets/removeTeacher.php` deletes the teacher's profile picture file from disk (if not the default placeholder), deletes the record from `teachers`, deletes the guardian record from `teacher_guardian`, and deletes the login account from `users`.
   - Returns `"success"` and dynamically removes the row from the directory table.

### Business Rules
- **BR-016 (Cascading Teacher Deletion):** Deleting a teacher must remove all associated records from `teachers`, `teacher_guardian`, and `users` to prevent orphan records.
- **BR-017 (Protected Default Asset):** When deleting a teacher, custom uploaded profile images must be unlinked from disk, but the default placeholder (`1701517055user.png`) must never be deleted.
- **BR-018 (Multi-Role Visibility):** Both Administrators and School Owners have read access to the teacher directory and detail modals.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Search Input | Search filter for teacher directory | No | String | Alphanumeric text | Dynamically matches teacher name. | `Sharma` |
| Teacher ID (`id`) | Unique teacher identifier | Yes | String | `T` followed by numeric timestamp | Read-only system identifier. | `T1718791191` |

### Acceptance Criteria
- **AC-024: Populate Teacher Directory Table**
  - **Scenario:** Administrator loads the Teacher page with existing teachers.
  - **Conditions:** Database has teacher records.
  - **Expected Behavior:** System queries `teachers` table and renders records in tabular format.
  - **Expected Outcome:** Table displays Teacher ID, Name, Class, Section, Subject, Phone, and Email.
- **AC-025: Live Search Filtering by Teacher Name**
  - **Scenario:** User types a specific name into the search box.
  - **Conditions:** Directory contains multiple teachers ("Ramesh", "Priya", "Sunil").
  - **Expected Behavior:** Input event triggers client-side filter.
  - **Expected Outcome:** Table dynamically hides non-matching rows and displays only matching teachers.
- **AC-026: Open Teacher Profile Details Modal**
  - **Scenario:** User clicks "View" on a teacher record.
  - **Conditions:** Valid teacher record selected.
  - **Expected Behavior:** System fetches teacher and guardian details via AJAX.
  - **Expected Outcome:** Modal opens showing photo, personal demographics, assigned class/subject, and emergency guardian info.
- **AC-027: Successful Cascading Deletion of Teacher**
  - **Scenario:** Administrator confirms deletion of a teacher.
  - **Conditions:** Teacher `T1718791191` exists in `teachers`, `teacher_guardian`, and `users`.
  - **Expected Behavior:** System executes DELETE across `teachers`, `teacher_guardian`, and `users`.
  - **Expected Outcome:** System returns `"success"`; row is removed from table; login with that teacher's email fails with `"Invalid email or password!"`.

### Test Data Requirements
- Existing Teacher Record: `T1718791191` / `teacher@gmail.com`
- Search Term: `teacher`

### Dependencies & Isolation
- **Dependencies:** At least one teacher record exists (can use default seed record `T1718791191`).
- **Testing in Isolation:** Test search and modal view directly on `/admin_panel/teacher.php` or `/owner_panel/teacher-list.php`. For deletion, create a disposable teacher first via US-004.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Can be tested using seed data or newly created teacher records. |
| **Negotiable** | Yes | Focuses on directory search, inspection, and deletion workflows. |
| **Valuable** | Yes | High administrative utility for roster inspection and faculty auditing. |
| **Estimable** | Yes | Discrete user interactions: search, modal popup, and deletion action. |
| **Small** | Yes | Encompasses directory read and maintenance operations. |
| **Testable** | Yes | Search filtering, modal content, and table row removal are visually verifiable. |


---

## Story ID: US-017
- **Title:** Examination Assessment Setup with Passing Score Thresholds and Class Scoping
- **Module:** Examinations & Academic Marks
- **Priority:** High
- **User Role:** Administrator (`admin`)
- **Story Type:** Functional / Academic Assessment

### User Story Statement
As an Administrator,  
I want to create an examination assessment header by specifying the exam title, target class, section, subject (or composite 'ALL' subjects), total marks, and passing marks threshold,  
So that an official examination cycle is established against which student marks can be recorded.

### Business Context
Before grades can be entered, the academic administration must define the assessment parameters. Setting maximum score limits and minimum passing criteria ensures standard grading rules across the institution.

### Scope
- **In Scope:** Exam creation form (`admin_panel/marks.php`); Exam Title, Class, Section, Subject selection (individual subject or `'ALL'`), Total Marks, and Passing Marks; generating unique Exam ID (`E + timestamp + uniqid()`); inserting assessment record into `exams` table (`uploadExamTitle.php`); displaying active exams list.
- **Out of Scope:** Grading formulas / curving, entering individual student scores (handled in US-018).

### Preconditions
1. User must be authenticated as an `admin`.
2. Target Class, Section, and Subjects must be configured.

### Detailed Functional Description
1. Administrator navigates to Examinations & Marks (`admin_panel/marks.php`).
2. Administrator fills out the "Create New Exam" form:
   - **Exam Title:** Name of the assessment (e.g., "Mid-Term Examination 2026", "Unit Test 1").
   - **Class:** Target class (e.g., `12c`).
   - **Section:** Target section (e.g., `A`).
   - **Subject:** Specific subject (e.g., `Hindi`) OR `'ALL'` to create a multi-subject composite examination across all subjects taught in that class.
   - **Total Marks:** Maximum possible score (e.g., `100`).
   - **Passing Marks:** Minimum score required to pass (e.g., `33` or `40`).
3. Administrator clicks `"Create Exam"`.
4. System validates that all parameters are present.
5. System generates a unique Exam ID: `"E" . time() . uniqid()` (e.g., `E17187917486672ae442b976`).
6. Inserts the record into `exams` table with `timestamp = CURRENT_TIMESTAMP()`.
7. Returns `{"status":"success","examId":"..."}` and dynamically displays the new assessment in the active exams list.

### Business Rules
- **BR-049 (Composite or Single Subject Support):** An exam can be created for a single academic subject or configured with `subject = 'ALL'` to represent a comprehensive report card covering all class subjects.
- **BR-050 (Passing Threshold Constraint):** Passing marks must logically be less than or equal to total marks.
- **BR-051 (Assessment Master Key):** The generated `exam_id` serves as the foreign master key linking all individual student subject scores.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Exam Title (`title`) | Name of examination | Yes | String | Plaintext characters | Max 512 characters; cannot be blank. | `Mid-Term Assessment 2026` |
| Class (`class`) | Target class | Yes | String | Configured class (e.g. `12c`) | Mandatory selection. | `12c` |
| Section (`section`) | Target section | Yes | String | Configured section (e.g. `A`) | Mandatory selection. | `A` |
| Subject (`subject`) | Academic subject or all | Yes | String | Specific subject name OR `'ALL'` | Mandatory selection. | `ALL` |
| Total Marks (`total`) | Maximum exam score | Yes | Numeric / String | Positive integer (e.g. `100`, `50`) | Cannot be blank or zero. | `100` |
| Passing Marks (`passing`) | Minimum score to pass | Yes | Numeric / String | Positive integer $\le$ Total Marks | Must be $\le$ Total Marks. | `33` |

### Acceptance Criteria
- **AC-077: Successfully Create Composite Multi-Subject Exam**
  - **Scenario:** Administrator creates an assessment covering all subjects for Class 12c.
  - **Conditions:** Subject is `'ALL'`, Total Marks is `100`, Passing Marks is `33`.
  - **Expected Behavior:** System generates unique Exam ID starting with `E` and inserts into `exams`.
  - **Expected Outcome:** Returns status `success`; exam header is created and ready for marks entry.
- **AC-078: Successfully Create Single-Subject Exam**
  - **Scenario:** Administrator creates an assessment for a single course (e.g., Physics).
  - **Conditions:** Subject is `Physics`, Total Marks is `50`, Passing Marks is `18`.
  - **Expected Behavior:** System creates exam record scoped specifically to Physics.
  - **Expected Outcome:** Exam is created successfully with `subject = 'Physics'`.
- **AC-079: Validation on Missing Exam Parameters**
  - **Scenario:** Administrator attempts to submit exam without specifying Passing Marks.
  - **Conditions:** Passing Marks left blank.
  - **Expected Behavior:** Backend rejects submission via `uploadExamTitle.php`.
  - **Expected Outcome:** System returns `{"status":"error","message":"Missing required parameters."}`.

### Test Data Requirements
- Title: `Final Term Examination 2026`
- Class: `12c`, Section: `A`
- Subject: `ALL`
- Total: `100`, Passing: `33`

### Dependencies & Isolation
- **Dependencies:** Target Class and Section exist.
- **Testing in Isolation:** Open `/admin_panel/marks.php` and submit the exam header creation form directly.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Exam setup can be created independently prior to scoring. |
| **Negotiable** | Yes | Details assessment parameter rules rather than SQL column names. |
| **Valuable** | Yes | Essential prerequisite for all grading and progress reporting. |
| **Estimable** | Yes | Clear inputs and deterministic creation response. |
| **Small** | Yes | Strictly addresses examination assessment configuration. |
| **Testable** | Yes | Observable via API response, UI exam lists, and database insertion. |


---

## Story ID: US-018
- **Title:** Tabular Student Marks Entry, Validation and Bulk Persistence
- **Module:** Examinations & Academic Marks
- **Priority:** High
- **User Role:** Administrator (`admin`), Teacher (`teacher`)
- **Story Type:** Functional / Data Management

### User Story Statement
As an Administrator or Teacher,  
I want to select an existing examination, load the student roster with subject input fields, enter marks for each student, and submit the scoring sheet in bulk,  
So that students' academic performance scores are accurately recorded in the marks register.

### Business Context
Once examinations are evaluated, teachers must enter student scores into the institutional system. A structured tabular gradebook interface allows instructors to record scores across multiple subjects efficiently and commit the entire class register simultaneously.

### Scope
- **In Scope:** Gradebook entry UI (`admin_panel/marks.php`, `teacher_panel/marks.php`); selecting Exam Title; dynamically generating score table for enrolled students (`getStudentsForResult.php`, `fetchExamsHeaders.php`); handling single-subject or composite multi-subject inputs; entering numeric marks per student/subject; bulk JSON submission (`uploadMarks.php`); inserting individual score rows into `marks` table.
- **Out of Scope:** Automatic letter grading (A, B, C) (not implemented in application code).

### Preconditions
1. User must be authenticated as `admin` or `teacher`.
2. An active exam header must exist in `exams` table.
3. Students must be enrolled in the target class and section.

### Detailed Functional Description
1. User navigates to Marks Entry page (`marks.php`).
2. User selects an Exam from the exam selector dropdown.
3. System fetches the exam metadata (`fetchExamsHeaders.php`) to determine Class, Section, and whether the exam is for a single subject or `'ALL'` subjects.
4. System retrieves all students enrolled in that class/section (`getStudentsForResult.php`).
5. **Gradebook Table Generation:**
   - If single subject (e.g. `Hindi`): Renders a table with Student ID, Student Name, and one numeric input column for `Hindi`.
   - If `'ALL'` subjects: Queries all subjects registered for that class (`subjects` table) and renders a column for each subject (e.g., Hindi, Commerce, English) for every student row.
6. User enters the score obtained by each student in each subject field.
7. User clicks `"Save Marks"`.
8. The system serializes the inputs into a JSON payload structured as `{student_id: {examId: "...", marks: {subject_name: score_value}}}`.
9. `uploadMarks.php` parses the JSON, iterates through each student and subject, and inserts a row into `marks`:
   `INSERT INTO marks (exam_id, subject, student_id, marks) VALUES (?, ?, ?, ?)`.
10. System returns `"success"` and displays a confirmation alert.

### Business Rules
- **BR-052 (Matrix Score Persistence):** For multi-subject exams, each subject score for each student must be stored as an individual row in `marks` linked by `exam_id` and `student_id`.
- **BR-053 (Score Ceiling):** Entered marks must not exceed the exam's configured `total_marks`.
- **BR-054 (Roster Completeness):** The gradebook interface must render all students currently active in the exam's assigned class and section.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Exam Selection | Target assessment | Yes | String | Valid `exam_id` | Mandatory selection. | `E17187917486672ae442b976` |
| Student Subject Mark | Score obtained by student | Yes | Numeric String | Integer $\ge 0$ and $\le$ Total Marks | Must be a valid non-negative number. | `86` |

### Acceptance Criteria
- **AC-080: Dynamically Generate Multi-Subject Gradebook Matrix**
  - **Scenario:** User selects a composite (`ALL`) exam for Class `12c`.
  - **Conditions:** Class `12c` has 3 subjects (Hindi, Commerce, English) and 1 student.
  - **Expected Behavior:** System generates a table with columns for Student ID, Name, Hindi, Commerce, and English.
  - **Expected Outcome:** Table renders inputs for all 3 subjects for each student.
- **AC-081: Successfully Record and Persist Class Marks in Bulk**
  - **Scenario:** Teacher enters scores for all students and clicks "Save Marks".
  - **Conditions:** Scores: Student `S1718791292` gets Hindi: 86, Commerce: 62, English: 59.
  - **Expected Behavior:** System sends JSON payload to `uploadMarks.php` and executes batch inserts.
  - **Expected Outcome:** System returns `"success"`; 3 individual rows are created in `marks` table.
- **AC-082: Support Single-Subject Exam Scoring**
  - **Scenario:** Teacher selects an exam scoped strictly to `Hindi`.
  - **Conditions:** Exam has `subject = 'Hindi'`.
  - **Expected Behavior:** Table renders exactly one marks input column for Hindi.
  - **Expected Outcome:** Marks entry is restricted to the specific subject.
- **AC-083: Prevent Submission of Non-Numeric Marks**
  - **Scenario:** User enters text characters (e.g., `"absent"` or `"abc"`) into marks field.
  - **Conditions:** Non-numeric characters entered.
  - **Expected Behavior:** Client-side numeric validation restricts input or flags invalid format.
  - **Expected Outcome:** User is prompted to enter a valid numeric mark.

### Test Data Requirements
- Exam ID: `E17187917486672ae442b976` (Class `12c`, Section `A`, Subject `ALL`)
- Student: `S1718791292`
- Test Scores: Hindi: `86`, Commerce: `62`, English: `59`

### Dependencies & Isolation
- **Dependencies:** Existing exam header (US-017) and enrolled students in matching class/section.
- **Testing in Isolation:** Open `/teacher_panel/marks.php`, select default seed exam `Monthly test`, enter marks, and verify rows in `marks` table.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Can be tested using seed exam and student data. |
| **Negotiable** | Yes | Specifies gradebook matrix and bulk saving behavior rather than internal loop logic. |
| **Valuable** | Yes | Core teacher responsibility for logging student academic achievement. |
| **Estimable** | Yes | Standard tabular grid with JSON payload persistence. |
| **Small** | Yes | Strictly addresses score recording for an exam. |
| **Testable** | Yes | Objective persistence in database and visible scores in scorecards. |


---

## Story ID: US-019
- **Title:** Exam Score Card Viewing, Pass/Fail Tabulation and PDF Report Export
- **Module:** Examinations & Academic Marks
- **Priority:** High
- **User Role:** Administrator (`admin`), Student (`student`)
- **Story Type:** Functional / Reporting

### User Story Statement
As an Administrator or Student,  
I want to view examination scorecards with automated Pass/Fail evaluations, view longitudinal progress bar charts, and export printable PDF report cards,  
So that students and guardians can review academic results, track performance trends over time, and retain official assessment documents.

### Business Context
Students and parents require prompt feedback on examination performance. Automated evaluation of pass/fail status against official passing thresholds eliminates manual calculation errors, and downloadable PDF report cards provide permanent academic records.

### Scope
- **In Scope:** Student Examination portal (`student_panel/exam.php`); displaying list of taken exams; subject-by-subject score breakdown (`fetchSubjectiveResults.php`); computing Pass vs. Fail status based on `passing_marks`; student longitudinal progress bar chart (`progress.php`, `progress-data.php`); Admin PDF report generation (`downloadMarks.php`) rendering a printable table and invoking `html2pdf.js` for document download.
- **Out of Scope:** Automated class rank calculation (not implemented).

### Preconditions
1. User must be authenticated as `student` or `admin`.
2. Marks must be recorded for the student in `marks` table for at least one exam.

### Detailed Functional Description
1. **Student Exam Results View:**
   - Student navigates to Examination page (`student_panel/exam.php`).
   - System fetches all examinations taken by the student.
   - Table displays: Exam Title, Class, Section, Date/Timestamp, and a "Subjective Result" button.
   - Student clicks `"Subjective Result"`: A detailed breakdown opens showing each Subject, Maximum Marks, Passing Marks, Marks Obtained, and automated Status badge:
     - **Pass:** Displayed in Green if $\text{Marks Obtained} \ge \text{Passing Marks}$.
     - **Fail:** Displayed in Red if $\text{Marks Obtained} < \text{Passing Marks}$.
2. **Student Progress Chart:**
   - Student navigates to Progress Report (`student_panel/progress.php`).
   - `progress-data.php` computes the percentage score obtained across each examination cycle.
   - Google Material Bar Chart renders showing exams along the X-axis and percentage scores along the Y-axis (0-100%).
3. **Printable PDF Export (Admin):**
   - Administrator navigates to Marks page (`admin_panel/marks.php`), selects an exam, and clicks `"Download PDF"`.
   - System loads `assets/downloadMarks.php`, assembling an HTML table with Student ID, Name, Marks, and Pass/Fail Status.
   - Client-side `html2pdf.js` compiles the styled DOM into a downloadable `.pdf` document.

### Business Rules
- **BR-055 (Automated Pass/Fail Threshold):** A student is evaluated as "Pass" in a subject if and only if $\text{Marks Obtained} \ge \text{Passing Marks}$; otherwise, the status must evaluate to "Fail".
- **BR-056 (Student Data Privacy):** In the student portal, students can strictly view their own exam results and progress reports.
- **BR-057 (PDF Authenticity):** Exported PDF reports must accurately reflect the marks and passing threshold recorded in the database.

### Field Specifications
*This functionality is analytical reporting and report generation; no input forms are submitted except selecting an exam.*

### Acceptance Criteria
- **AC-084: Accurate Pass Status Evaluation on Subjective Result**
  - **Scenario:** Student views result where score exceeds passing threshold.
  - **Conditions:** Subject passing marks is `33`; student score is `86`.
  - **Expected Behavior:** System compares score with passing mark.
  - **Expected Outcome:** System displays green "Pass" badge.
- **AC-085: Accurate Fail Status Evaluation on Subjective Result**
  - **Scenario:** Student views result where score falls below passing threshold.
  - **Conditions:** Passing mark is `33`; student score is `21`.
  - **Expected Behavior:** System identifies failing score ($21 < 33$).
  - **Expected Outcome:** System displays red "Fail" badge.
- **AC-086: Render Google Bar Chart for Progress Tracking**
  - **Scenario:** Student accesses Progress Report page.
  - **Conditions:** Student has scores recorded in 2 or more exams.
  - **Expected Behavior:** System computes percentage per exam and feeds Google Charts.
  - **Expected Outcome:** Bar chart renders with exam names on X-axis and scores on Y-axis.
- **AC-087: Generate Downloadable PDF Result Sheet**
  - **Scenario:** Administrator requests PDF download for Exam `E17187917486672ae442b976`.
  - **Conditions:** Exam records exist.
  - **Expected Behavior:** System renders printable HTML table and triggers `html2pdf.js`.
  - **Expected Outcome:** Browser downloads a formatted PDF document containing student names, scores, and pass/fail statuses.

### Test Data Requirements
- Exam ID: `E17187917486672ae442b976` (Passing Marks: `33`)
- Student: `S1718791292` (Scores: Hindi `86` [Pass], English `59` [Pass], English test 2 `21` [Fail])

### Dependencies & Isolation
- **Dependencies:** Existing exam and marks records.
- **Testing in Isolation:** Log into `/student_panel/exam.php` and `/student_panel/progress.php` as `student@gmail.com` to test display and charts; trigger PDF export from `/admin_panel/marks.php`.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Read-only analytics independent of other operational workflows. |
| **Negotiable** | Yes | Focuses on result presentation, threshold logic, and PDF export. |
| **Valuable** | Yes | High student and administrative value for reporting academic outcomes. |
| **Estimable** | Yes | Clear logic ($score \ge pass$) and standard charting/PDF generation. |
| **Small** | Yes | Strictly covers result viewing, progress tracking, and report export. |
| **Testable** | Yes | Pass/Fail badges, chart bars, and PDF contents are verifiable. |

