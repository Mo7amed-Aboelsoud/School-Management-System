# USER STORIES - PERSON 2 (US-010, US-011, US-012, US-015)

Reference: see 01_PROJECT_OVERVIEW for roles, environment and default credentials.
This set is self-contained: it does not depend on data or work from any other person.

---

## Story ID: US-010
- **Title:** Weekly Class Schedule Configuration Across Periods and Day Navigation
- **Module:** Class Timetable Scheduling
- **Priority:** High
- **User Role:** Administrator (`admin`), Teacher (`teacher`), Student (`student`)
- **Story Type:** Functional / Data Management

### User Story Statement
As an Administrator or Teacher,  
I want to configure the weekly academic timetable for each class and section across daily hourly periods (Monday through Saturday), and allow students to view their daily schedule,  
So that instructional periods are structured, teachers know their teaching slots, and students can view their daily class schedule.

### Business Context
Schools operate on organized weekly period routines. Administrators and instructors need an intuitive grid to allocate subjects to specific time slots across all school days, while students require a clear daily timetable view to prepare for each day's classes.

### Scope
- **In Scope:** Timetable matrix interface (`admin_panel/timetable.php`, `teacher_panel/timetable.php`, `student_panel/timetable.php`); selecting Class and Section; 8 predefined consecutive hourly periods (e.g. 07:00-08:00 up to 02:00-03:00); day-of-week selection (`mon`, `tue`, `wed`, `thu`, `fri`, `sat`); subject assignment per period; updating schedule in `time_table` table (`updateTimeTable.php`); student daily schedule view with previous/next day navigation (`timeTable.js`).
- **Out of Scope:** Automatic room conflict detection, teacher double-booking validation (not implemented in application code).

### Preconditions
1. Class and Section must exist.
2. Subjects for that class must be configured.
3. For student viewing, the student must be logged into their student portal.

### Detailed Functional Description
1. **Administrative Timetable Setup:**
   - Administrator or Teacher navigates to Timetable page (`timetable.php`).
   - Selects Class (e.g., `12c`), Section (e.g., `A`), and Day of the Week (Monday through Saturday).
   - System fetches existing timetable records for that class/section (`fetchTimeTable.php`).
   - An 8-period table displays: Start Time, End Time, and a dropdown/input for Subject per period.
   - User assigns subjects to the desired periods and clicks `"Save Timetable"`.
   - System executes `updateTimeTable.php`, updating the respective day column (`mon`, `tue`, `wed`, `thu`, `fri`, `sat`), Start Time, End Time, and records the current user ID as `editor_id`.
   - On success, displays confirmation: `"success"`.
2. **Student Timetable Viewing:**
   - Student navigates to Timetable in the Student Portal (`student_panel/timetable.php`).
   - System automatically queries timetable records matching the student's enrolled class and section for the current day.
   - Table renders: Start Time, End Time, and Subject Name.
   - Student clicks `" < "` (Previous Day) or `" > "` (Next Day) icons: The view updates dynamically to show the schedule for the adjacent weekday.

### Business Rules
- **BR-030 (Weekday Coverage):** The timetable supports 6 instructional days: Monday through Saturday. Sunday is excluded (submitting Sunday index $\ge 7$ triggers `"sunday error"`).
- **BR-031 (Period Structure):** Each class/section schedule supports 8 sequential instructional periods.
- **BR-032 (Audit Attribution):** Whenever a timetable slot is created or modified, the system must record the modifying user's ID in `editor_id` and update `timestamp`.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Class (`class`) | Target class for schedule | Yes | String | Alphanumeric (e.g. `12c`) | Must match existing class. | `12c` |
| Section (`section`) | Target section | Yes | String | Alphanumeric (e.g. `A`) | Must match existing section. | `A` |
| Day of Week (`dayOfWeak`) | Day being scheduled | Yes | Integer | `1` (Mon) to `6` (Sat) | Must be between 1 and 6. | `1` |
| Period Start Time | Period start hour | Yes | Time String | `HH:MM` | Valid 24-hr or 12-hr time. | `07:00` |
| Period End Time | Period end hour | Yes | Time String | `HH:MM` | Valid time; after start time. | `08:00` |
| Subject | Assigned subject | No | String | Configured subject name or empty | Text name. | `Mathematics` |

### Acceptance Criteria
- **AC-047: Load Existing Timetable Grid for Class and Section**
  - **Scenario:** Administrator selects Class `12c`, Section `A`, and Monday.
  - **Conditions:** Timetable records exist in `time_table`.
  - **Expected Behavior:** System retrieves 8 period records and populates start times, end times, and subjects.
  - **Expected Outcome:** Timetable grid renders 8 editable period rows.
- **AC-048: Save Updated Subject Allocations for a Weekday**
  - **Scenario:** Teacher changes the Period 3 subject from Math to Physics for Tuesday and clicks Save.
  - **Conditions:** Valid class/section selected; day is Tuesday (`dayOfWeak = 2`).
  - **Expected Behavior:** System executes UPDATE on `time_table.tue` where `s_no` matches period 3.
  - **Expected Outcome:** System returns `"success"`; changes persist upon reload.
- **AC-049: Prevent Timetable Submission for Sunday**
  - **Scenario:** User attempts to submit schedule data for Day index 7 (Sunday).
  - **Conditions:** Input `dayOfWeak = 7`.
  - **Expected Behavior:** Backend rejects the day index.
  - **Expected Outcome:** System returns `{"status":"sunday error","message":"Something went wrong!"}`; no database update.
- **AC-050: Student Daily Schedule Rendering**
  - **Scenario:** Student opens the Timetable page in Student Portal.
  - **Conditions:** Student is logged in; class is `12c`, section is `A`.
  - **Expected Behavior:** System loads schedule for today's weekday.
  - **Expected Outcome:** Table lists all 8 periods with Start Time, End Time, and assigned Subject.
- **AC-051: Student Schedule Day Navigation**
  - **Scenario:** Student clicks the Next Day (`>`) arrow.
  - **Conditions:** Currently viewing Monday's timetable.
  - **Expected Behavior:** Client-side script fetches and renders Tuesday's period schedule.
  - **Expected Outcome:** Table updates immediately to display Tuesday's assigned subjects.

### Test Data Requirements
- Class: `12c`, Section: `A`
- Monday Schedule: Period 1: `07:00-08:00` / `Hindi`; Period 2: `08:00-09:00` / `English`
- Student Account: `student@gmail.com` (enrolled in `12c - A`)

### Dependencies & Isolation
- **Dependencies:** Target class and section initialized in `time_table` (seed data includes 8 periods for `12c - A`).
- **Testing in Isolation:** Open `/admin_panel/timetable.php` to edit period allocations, then log into `/student_panel/timetable.php` to verify student display and day navigation.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Relies only on existing class/section timetable rows. |
| **Negotiable** | Yes | Specifies period allocation and navigation behavior rather than SQL column names. |
| **Valuable** | Yes | Core operational tool that structures the school's daily instructional routine. |
| **Estimable** | Yes | Fixed 8 periods across 6 days; clear inputs and navigation actions. |
| **Small** | Yes | Focused on schedule configuration and timetable viewing. |
| **Testable** | Yes | Observable via grid persistence and day-by-day table updates. |


---

## Story ID: US-011
- **Title:** Class Attendance Logging, Present/Absent Toggling and Submission
- **Module:** Daily Attendance Tracking
- **Priority:** High
- **User Role:** Administrator (`admin`), Teacher (`teacher`)
- **Story Type:** Functional / Data Management

### User Story Statement
As a Teacher or Administrator,  
I want to load the student roster for a specific class and section, mark each student as Present or Absent, and submit the daily attendance register,  
So that student daily school presence is accurately recorded and persisted for compliance and academic tracking.

### Business Context
Tracking daily attendance is mandatory in educational institutions. Instructors must take roll call every morning, mark absentees, and commit the register to the institutional database so parents, administrators, and students have transparent attendance records.

### Scope
- **In Scope:** Attendance marking UI (`admin_panel/attendence.php`, `teacher_panel/attendence.php`); selecting Class, Section, and Date; fetching enrolled students (`fetchStudentsForAttendence.php`); interactive Present/Absent toggle switches; bulk submission (`submitAttendence.php`); recording records in `attendence` table with Student ID, Status (`1` for Present, `0` for Absent), Class, Section, and Timestamp; viewing attendance history for specific dates (`fetchAttendenceOnDate.php`).
- **Out of Scope:** Attendance-based automated SMS alerts (not implemented).

### Preconditions
1. User must be authenticated as `admin` or `teacher`.
2. Students must be enrolled in the selected Class and Section.

### Detailed Functional Description
1. User navigates to the Attendance page (`attendence.php`).
2. Selects Class (e.g. `12c`), Section (e.g. `A`), and Date.
3. Clicks `"Take Attendance"` (or selects filters).
4. System fetches all students enrolled in that class and section (`fetchStudentsForAttendence.php`).
5. The page displays a table listing: Roll/Serial No, Student ID, Photo, Student Full Name, and a status toggle button (defaulted to `"Present"` / `1`).
6. For each absent student, the teacher clicks their toggle button, changing status to `"Absent"` / `0` (visually highlighted in red).
7. Teacher clicks `"Submit Attendance"`.
8. The system serializes the roster data into a JSON object containing `{student_id: {class, section, attendence}}`.
9. `submitAttendence.php` iterates through each student and inserts a new row into `attendence` table:
   `INSERT INTO attendence (student_id, attendence, class, section, date) VALUES (?, ?, ?, ?, current_timestamp())`.
10. System returns `"success"` and displays a confirmation notification.
11. **Historical View:** User can select a past date to inspect who was Present or Absent on that specific day via `fetchAttendenceOnDate.php`.

### Business Rules
- **BR-033 (Binary Attendance State):** Attendance status must be recorded as binary: `1` represents Present, `0` represents Absent.
- **BR-034 (Class-Section Scoping):** Roster must strictly list students belonging to the chosen Class and Section.
- **BR-035 (Date Attribution):** Submissions must record the timestamp of entry in the database.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Class (`class`) | Class being marked | Yes | String | Configured class (e.g. `12c`) | Mandatory selection. | `12c` |
| Section (`section`) | Section being marked | Yes | String | Configured section (e.g. `A`) | Mandatory selection. | `A` |
| Date | Date of attendance register | Yes | Date String | `YYYY-MM-DD` | Valid calendar date. | `2026-11-19` |
| Attendance Status | Present or Absent indicator | Yes | Binary String | `1` (Present), `0` (Absent) | Toggled per student row. | `1` |

### Acceptance Criteria
- **AC-052: Populate Class Student Roster for Attendance**
  - **Scenario:** Teacher selects Class `12c`, Section `A` and opens attendance form.
  - **Conditions:** Students exist enrolled in `12c - A`.
  - **Expected Behavior:** System fetches and renders all matching students.
  - **Expected Outcome:** Table lists each student with photo, name, ID, and default "Present" toggle switch.
- **AC-053: Toggle Student Attendance to Absent**
  - **Scenario:** Teacher clicks the status button for an absent student.
  - **Conditions:** Student toggle is currently "Present" (`1`).
  - **Expected Behavior:** Button toggles to "Absent" (`0`) with red styling.
  - **Expected Outcome:** State updates in local payload to `0`.
- **AC-054: Successful Bulk Attendance Submission**
  - **Scenario:** Teacher clicks "Submit Attendance" after marking statuses.
  - **Conditions:** Valid roster with mixed Present (`1`) and Absent (`0`) values.
  - **Expected Behavior:** System sends JSON payload to `submitAttendence.php` and executes inserts.
  - **Expected Outcome:** System returns `"success"`; records persist in `attendence` table; confirmation alert shown.
- **AC-055: Inspect Historical Attendance on Specific Past Date**
  - **Scenario:** User selects Class `12c`, Section `A`, and date `2024-06-19`.
  - **Conditions:** Historical attendance records exist for that date.
  - **Expected Behavior:** System queries records for that date and displays statuses.
  - **Expected Outcome:** Table renders exact historical Present/Absent records recorded on that day.

### Test Data Requirements
- Class: `12c`, Section: `A`
- Student ID: `S1718791292` (`Student kumar`)
- Historical Date: `2024-06-19`

### Dependencies & Isolation
- **Dependencies:** Enrolled students in the target class/section.
- **Testing in Isolation:** Open `/teacher_panel/attendence.php`, select Class `12c` / Section `A`, toggle attendance, submit, and query MySQL `attendence` table.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Operates independently of grades, timetables, or fees. |
| **Negotiable** | Yes | Focuses on roll-call marking and submission requirements. |
| **Valuable** | Yes | Essential compliance requirement for school operations. |
| **Estimable** | Yes | Direct roster load $\rightarrow$ toggle $\rightarrow$ save workflow. |
| **Small** | Yes | Strictly addresses daily attendance marking. |
| **Testable** | Yes | Verifiable via UI toggles, success response, and table records. |


---

## Story ID: US-012
- **Title:** Student Attendance Percentage and Historical Date Breakdown Inspection
- **Module:** Daily Attendance Tracking
- **Priority:** Medium
- **User Role:** Student (`student`), Owner (`owner`)
- **Story Type:** Functional / Reporting

### User Story Statement
As a Student or School Owner,  
I want to view my overall attendance percentage, summary statistics, and date-by-date attendance records,  
So that I can monitor compliance with attendance thresholds and verify my daily presence history.

### Business Context
Students must monitor their attendance percentage to ensure they meet minimum academic criteria (e.g. 75% requirement for examinations). School owners need institutional visibility to assess student presence patterns and audit overall school attendance health.

### Scope
- **In Scope:** Student dashboard attendance summary card and pie chart (`student_panel/index.php`, `fetchAttendencePercentage.php`); calculating total school days, days present, days absent, and attendance percentage; date-wise attendance log table (`fetchAttendence.php`); Owner portal student attendance inspection (`owner_panel/student-attendence.php`).
- **Out of Scope:** Attendance correction requests (not implemented).

### Preconditions
1. User must be authenticated as `student` or `owner`.
2. Attendance records must exist in `attendence` table for the target student.

### Detailed Functional Description
1. **Student Self-Service View:**
   - Student logs in and lands on Student Dashboard (`student_panel/index.php`).
   - System invokes `fetchAttendencePercentage.php` using `$_SESSION['uid']`.
   - Queries `attendence` table counting total records (`totalDays`), count of Present (`attendence = '1'`), and count of Absent (`attendence = '0'`).
   - Calculates percentage: `(presentCount / totalDays) * 100`.
   - Renders a Google Pie Chart visualizing Present vs. Absent ratio, along with text metrics: Total Classes, Present Days, Absent Days, and Percentage (e.g. `85%`).
   - Below the summary, the system renders a date-wise table (`fetchAttendence.php`) listing: Date, Day of Week, and Status (colored badge: Green "Present" or Red "Absent").
2. **Owner Institutional Audit:**
   - School Owner navigates to Student Attendance (`owner_panel/student-attendence.php`).
   - Selects Class and Section to inspect student attendance rates across the institution.

### Business Rules
- **BR-036 (Percentage Formula):** Attendance percentage is strictly computed as:  
  $$\text{Percentage} = \left(\frac{\text{Total Present Days}}{\text{Total Recorded Days}}\right) \times 100$$
- **BR-037 (Student Data Isolation):** When logged in as a student, the portal must strictly display attendance records belonging to `$_SESSION['uid']`.

### Field Specifications
*This functionality is read-only reporting and does not accept form inputs, except for optional Class/Section filters in the Owner portal.*

### Acceptance Criteria
- **AC-056: Compute and Render Student Attendance Percentage**
  - **Scenario:** Student logs in with existing attendance history.
  - **Conditions:** Student `S1718791292` has 10 total recorded days, with 8 Present and 2 Absent.
  - **Expected Behavior:** System calculates $8 / 10 \times 100 = 80\%$.
  - **Expected Outcome:** Dashboard displays 80% attendance metric and renders pie chart.
- **AC-057: Handle Zero Attendance Records Gracefully**
  - **Scenario:** Newly enrolled student logs in with no attendance recorded yet.
  - **Conditions:** 0 records in `attendence` table for student ID.
  - **Expected Behavior:** System avoids division by zero; displays 0% or `"No Attendance Records"`.
  - **Expected Outcome:** Clean UI rendering without PHP warnings.
- **AC-058: Chronological Date-Wise Attendance Log Display**
  - **Scenario:** Student views attendance breakdown table.
  - **Conditions:** Attendance recorded on multiple dates.
  - **Expected Behavior:** System lists records ordered by date.
  - **Expected Outcome:** Table displays Date, Day, and green "Present" or red "Absent" status badge for each entry.
- **AC-059: Owner Institutional Attendance Inspection**
  - **Scenario:** Owner accesses student attendance page and selects Class `12c`.
  - **Conditions:** Owner is authenticated.
  - **Expected Behavior:** System fetches attendance metrics for students in Class 12c.
  - **Expected Outcome:** Owner can review attendance percentages across class members.

### Test Data Requirements
- Seed Student: `S1718791292` (Seed attendance record: `2024-06-19`, `attendence = '1'`, Class `12c`, Section `A`).

### Dependencies & Isolation
- **Dependencies:** Existing records in `attendence` table.
- **Testing in Isolation:** Log into `/student_panel/index.php` as `student@gmail.com` to inspect chart and date table immediately.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Read-only analytics independent of other operational workflows. |
| **Negotiable** | Yes | Focuses on statistical calculation and log rendering requirements. |
| **Valuable** | Yes | Critical visibility for students to maintain attendance compliance. |
| **Estimable** | Yes | Defined mathematical formula and standard tabular breakdown. |
| **Small** | Yes | Strictly covers attendance viewing and metric auditing. |
| **Testable** | Yes | Mathematical calculation and badge states are objectively verifiable. |


---

## Story ID: US-015
- **Title:** Class-Subject Syllabus Document Upload, Overwrite and Repository Download
- **Module:** Academic Syllabus Management
- **Priority:** Medium
- **User Role:** Administrator (`admin`), Teacher (`teacher`), Student (`student`)
- **Story Type:** Functional / Data Management

### User Story Statement
As an Administrator or Teacher,  
I want to upload or update the syllabus document for a specific class and subject, automatically replacing previous versions, and allow students to download it,  
So that students and faculty have instant access to the current academic curriculum and course outlines.

### Business Context
Academic departments frequently update syllabi at the start of each semester. The system must maintain exactly one current syllabus file per class-subject combination, automatically cleaning up superseded documents to save storage and prevent curriculum confusion.

### Scope
- **In Scope:** Syllabus management page (`admin_panel/syllabus.php`, `teacher_panel/syllabus.php`, `student_panel/workspace.php`); selecting Class and Subject; uploading syllabus document (PDF/Image); checking `syllabus` table for existing class-subject record (`uploadSllyabus.php`); automatic deletion of old physical file from `syllabusUploads/` via `unlink()` on update; updating or inserting database record; student syllabus repository view and direct file download.
- **Out of Scope:** In-browser document annotation.

### Preconditions
1. Target Class and Subject must exist in the curriculum.
2. User must be authenticated as `admin`, `teacher`, or `student`.

### Detailed Functional Description
1. **Syllabus Upload & Automatic Replacement (Admin / Teacher):**
   - User navigates to Syllabus page (`syllabus.php`).
   - Selects Class (e.g. `12c`) and Subject (e.g. `Hindi`).
   - Selects a syllabus file from their device and clicks `"Upload"`.
   - `uploadSllyabus.php` checks if a record already exists for that `class` and `subject`:
     - **If Record Exists:** System locates the existing file on disk in `syllabusUploads/` and deletes it using `unlink()`. Moves the new file to `syllabusUploads/` named as `senderId + time() + "." + extension`, and executes an SQL `UPDATE` on `syllabus.file`.
     - **If No Record Exists:** System moves the file to `syllabusUploads/` and executes an SQL `INSERT` into `syllabus` (`class`, `subject`, `file`).
   - Returns `"success"` and refreshes syllabus table.
2. **Student Syllabus Download:**
   - Student navigates to Workspace (`student_panel/workspace.php`).
   - Student sees a list of subjects for their enrolled class.
   - For each subject with an uploaded syllabus, a "Download Syllabus" button is available linking to `../syllabusUploads/[filename]`.
   - Student clicks the button to download the latest syllabus document.

### Business Rules
- **BR-044 (Single Current Syllabus per Course):** There can only be one active syllabus document per class-subject combination. Uploading a new document for an existing class-subject must overwrite the database reference and delete the old physical file.
- **BR-045 (Role Upload Authorization):** Only Administrators and Teachers can upload or update syllabi; Students have download permissions only.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Class (`class`) | Target class | Yes | String | Configured class (e.g. `12c`) | Mandatory selection. | `12c` |
| Subject (`subject`) | Target subject | Yes | String | Configured subject in that class | Mandatory selection. | `Hindi` |
| Syllabus File (`file`) | Curriculum outline document | Yes | Binary File | PDF, Document, or Image | File must be provided. | `12c_Hindi_Syllabus.pdf` |

### Acceptance Criteria
- **AC-068: Successfully Upload Initial Syllabus for Subject**
  - **Scenario:** Teacher uploads syllabus for a class-subject that has no existing document.
  - **Conditions:** Class `12c`, Subject `Mathematics`; 0 existing records in `syllabus`.
  - **Expected Behavior:** System saves file in `syllabusUploads/` and inserts row into `syllabus`.
  - **Expected Outcome:** System returns `"success"`; document appears in syllabus list.
- **AC-069: Automatically Overwrite and Unlink Previous Syllabus File**
  - **Scenario:** Teacher uploads an updated syllabus for Class `12c`, Subject `Hindi`.
  - **Conditions:** Existing syllabus record exists with file `T17187911911718792274.png`.
  - **Expected Behavior:** System deletes `T17187911911718792274.png` from `syllabusUploads/`, saves new file, and updates record.
  - **Expected Outcome:** System returns `"success"`; old file is gone from server storage; new file is linked.
- **AC-070: Student Syllabus Download**
  - **Scenario:** Student clicks download on syllabus for enrolled subject in Workspace.
  - **Conditions:** Student enrolled in Class `12c`; syllabus uploaded for `Hindi`.
  - **Expected Behavior:** Browser downloads or displays the file from `syllabusUploads/`.
  - **Expected Outcome:** Current syllabus document opens successfully.
- **AC-071: Validation on Missing File or Selection**
  - **Scenario:** User clicks "Upload" without selecting a file or subject.
  - **Conditions:** Missing mandatory inputs.
  - **Expected Behavior:** Submission rejected with `"Something went Wrong!"`.
  - **Expected Outcome:** Upload aborted; no file or database mutation occurs.

### Test Data Requirements
- Class: `12c`, Subject: `Hindi`
- Existing File Seed: `T17187911911718792274.png`
- New Upload File: `new_syllabus_sample.pdf`

### Dependencies & Isolation
- **Dependencies:** Configured Class and Subject.
- **Testing in Isolation:** Open `/teacher_panel/syllabus.php` to upload/overwrite, then open `/student_panel/workspace.php` to verify student download.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Standalone document repository workflow. |
| **Negotiable** | Yes | Focuses on single-active-syllabus and overwrite behavior. |
| **Valuable** | Yes | Ensures faculty and students work from the current curriculum outline. |
| **Estimable** | Yes | Clear file replacement and download operations. |
| **Small** | Yes | Strictly covers syllabus document management. |
| **Testable** | Yes | File replacement on disk and download availability are objectively testable. |

