# USER STORIES - PERSON 4 (US-007, US-013, US-022, US-023)

Reference: see 01_PROJECT_OVERVIEW for roles, environment and default credentials.
This set is self-contained: it does not depend on data or work from any other person.

---

## Story ID: US-007
- **Title:** Student Directory Filtering, Profile Inspection and Record Deletion
- **Module:** Student Enrollment & Management
- **Priority:** High
- **User Role:** Administrator (`admin`), Teacher (`teacher`), Owner (`owner`)
- **Story Type:** Functional / Data Management

### User Story Statement
As an authorized user (Administrator, Teacher, or Owner),  
I want to view the student directory, search/filter students by name or class, inspect their full profile in a detailed modal, and allow Administrators to delete student records,  
So that I can locate student information quickly and maintain accurate enrollment rosters.

### Business Context
Faculty and staff need quick access to student demographics, parent contact details, and class assignments. Administrators additionally need the capability to deregister withdrawn students and clean up obsolete records.

### Scope
- **In Scope:** Tabular student roster (`admin_panel/student.php`, `teacher_panel/student.php`, `owner_panel/student-list.php`); live name search filter; class/section selection dropdown filtering; detailed student profile modal (`modal-student.php`, `fetchStudentInfo.php`); cascading student deletion (`removeStudent.php`) for Administrators.
- **Out of Scope:** Sending feedback to students (handled in US-008), editing grades (handled in US-018).

### Preconditions
1. User must be authenticated as `admin`, `teacher`, or `owner`.
2. Enrolled students must exist in the database.

### Detailed Functional Description
1. User navigates to the Student page.
2. The system loads all enrolled students displaying Photo, Student ID, Full Name, Class, Section, Phone, Email, and Action buttons.
3. **Filtering & Search:**
   - User types a name into the Search input: Table rows filter dynamically matching First or Last name.
   - User selects Class and Section from dropdown filters: The system queries and displays only students enrolled in the matching class and section.
4. **View Profile Modal:**
   - User clicks the "View" button on a student row.
   - Modal window opens displaying Student Photo, Full Name, Student ID, Date of Birth, Gender, Class, Section, Phone, Email, Residential Address, and Guardian details (Guardian Name, Phone, Address, Relation).
5. **Student Record Deletion (Admin only):**
   - Administrator clicks the "Delete" icon on a student row.
   - System confirms action and executes `removeStudent.php`.
   - Deletes uploaded photo file from `studentUploads/` (preserving default placeholder).
   - Deletes records from `students`, `student_guardian`, and `users`.
   - Returns `"success"` and removes the student row from the UI.

### Business Rules
- **BR-023 (Role Deletion Restriction):** Record deletion is restricted to Administrators; Teachers and Owners have read/search permissions only.
- **BR-024 (Cascading Student Removal):** Deleting a student must clean up `students`, `student_guardian`, and `users` records and unlink uploaded profile photos.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Search Box | Student name search | No | String | Alphanumeric | Dynamic client/server text match. | `Student` |
| Class Filter | Filter directory by class | No | String | Configured classes (e.g. `12c`) | Matches `students.class`. | `12c` |
| Section Filter | Filter directory by section | No | String | Configured sections (e.g. `A`) | Matches `students.section`. | `A` |

### Acceptance Criteria
- **AC-032: Populate Student Directory Table**
  - **Scenario:** Authorized user visits the Student page.
  - **Conditions:** Enrolled students exist.
  - **Expected Behavior:** System renders table of students.
  - **Expected Outcome:** Table lists Student ID, Photo, Name, Class, Section, Phone, Email, and Action buttons.
- **AC-033: Search Filtering by Name**
  - **Scenario:** User searches for a student by name.
  - **Conditions:** Directory contains multiple students ("Aarav Patel", "Student Kumar").
  - **Expected Behavior:** Typing "Aarav" filters the table.
  - **Expected Outcome:** Only rows matching "Aarav" remain visible.
- **AC-034: Filter by Class and Section**
  - **Scenario:** Teacher selects Class `12c` and Section `A`.
  - **Conditions:** Students exist across multiple classes.
  - **Expected Behavior:** Directory refreshes to show only students enrolled in `12c - A`.
  - **Expected Outcome:** Displayed student list is restricted to Class 12c, Section A.
- **AC-035: View Detailed Student Modal**
  - **Scenario:** User clicks "View" button for a student.
  - **Conditions:** Student record exists.
  - **Expected Behavior:** System retrieves student and guardian records and displays modal.
  - **Expected Outcome:** Modal displays complete demographic, address, and guardian emergency contact details.
- **AC-036: Cascading Record Deletion by Administrator**
  - **Scenario:** Administrator deletes a student.
  - **Conditions:** Admin confirms deletion of student `S1718791292`.
  - **Expected Behavior:** System deletes database rows and custom uploaded photo.
  - **Expected Outcome:** System confirms deletion; row disappears; student can no longer authenticate.

### Test Data Requirements
- Default Seed Student: `S1718791292` (`Student kumar`, Class `12c`, Section `A`).
- Search Keyword: `kumar`.

### Dependencies & Isolation
- **Dependencies:** Enrolled student records exist.
- **Testing in Isolation:** Open `/admin_panel/student.php` or `/teacher_panel/student.php` to test search, filter, and modal views. For deletion testing, use a newly enrolled student from US-006.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Testable using default seed student data. |
| **Negotiable** | Yes | Focuses on directory navigation and roster maintenance rather than SQL statements. |
| **Valuable** | Yes | Daily operational capability for locating pupils and managing enrollments. |
| **Estimable** | Yes | Well-bounded search, modal view, and deletion operations. |
| **Small** | Yes | Cohesive directory query and maintenance story. |
| **Testable** | Yes | All search results, modal fields, and row removals are visually verifiable. |


---

## Story ID: US-013
- **Title:** Notice Publishing with Importance Levels, File Attachments and Target Roles
- **Module:** Institutional Notice Board
- **Priority:** High
- **User Role:** Administrator (`admin`), Owner (`owner`)
- **Story Type:** Functional / Communication

### User Story Statement
As an Administrator or School Owner,  
I want to compose and publish institutional notices with a title, body, importance rating (disks), and optional file attachments,  
So that urgent school announcements, holiday declarations, and administrative updates are broadcasted to staff and students.

### Business Context
Schools require a centralized digital bulletin board to distribute official announcements. Categorizing notices by importance helps users distinguish urgent operational updates (e.g., weather closures) from routine institutional news.

### Scope
- **In Scope:** Notice authoring form (`admin_panel/noticeboard.php`, `owner_panel/notices.php`); Title and Body input fields; Importance level selection (`disks`: 1 = Low, 2 = Normal, 3 = Urgent); File attachment upload (`allowedFileSize = 200 MB`) stored in `noticeUploads/`; unique file renaming (`senderId + timestamp + extension`); inserting into `notice` table (`createNotice.php`, `send-notice.php`); recording `sender_id`, `editor_id`, and `timestamp`.
- **Out of Scope:** Email broadcast delivery (not implemented in application code).

### Preconditions
1. User must be authenticated as `admin` or `owner`.

### Detailed Functional Description
1. User navigates to Notice Board (`admin_panel/noticeboard.php` or `owner_panel/notices.php`).
2. User fills out the notice composition form:
   - **Notice Title:** Headline of announcement.
   - **Notice Body:** Detailed text message.
   - **Importance Rating:** Selected via radio buttons or dropdown (1 = Low, 2 = Normal, 3 = Urgent).
   - **File Attachment:** Optional document or image upload.
3. User clicks `"Publish Notice"` (or `"Submit"`).
4. The system validates that Title and Importance are populated.
5. If a file is attached:
   - Checks file size against $200\text{ MB}$ limit ($200 \times 1024 \times 1024$ bytes).
   - If size $> 200\text{ MB}$: Rejects with `"File is too large, allowed limit is 200 MB"`.
   - Generates unique filename: `senderId + time() + "." + extension`.
   - Moves file to `noticeUploads/` directory.
6. Executes SQL insert into `notice` table:
   `INSERT INTO notice (sender_id, editor_id, title, body, importance, file, timestamp) VALUES (?, ?, ?, ?, ?, ?, current_timestamp())`.
7. On success, returns `"success"`, displays confirmation alert, and the notice appears at the top of the notice board feed.

### Business Rules
- **BR-038 (Importance Classification):** Notices must be tagged with an importance integer: `1` (Low), `2` (Normal), or `3` (Urgent), used to visually color-code notices across portals.
- **BR-039 (Attachment Size Boundary):** File attachments must not exceed 200 MB.
- **BR-040 (Sender Audit Attribution):** Notice must automatically store the author's user ID as `sender_id` and `editor_id`.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Notice Title (`title`) | Announcement headline | Yes | String | Plaintext characters | Max 100 characters; cannot be blank. | `Winter Break Schedule 2026` |
| Notice Body (`body`) | Full notice content | No | String | Plaintext / Multiline | Max 1000 characters. | `The school will remain closed from Dec 24 to Jan 2.` |
| Importance (`disks`) | Priority classification | Yes | Integer | `1` (Low), `2` (Normal), `3` (Urgent) | Must select valid priority. | `3` |
| File Attachment (`file`) | Attached announcement doc | No | Binary File | Any file up to 200 MB | Size $\le 200\text{ MB}$. | `holiday_schedule.pdf` |

### Acceptance Criteria
- **AC-060: Successfully Publish Notice Without Attachment**
  - **Scenario:** Administrator publishes a text-only announcement.
  - **Conditions:** Title is `"Staff Meeting"`, Body is `"Meeting at 3 PM in Conference Hall"`, Importance is `2`.
  - **Expected Behavior:** System inserts notice record with empty `file` column.
  - **Expected Outcome:** System returns `"success"`; notice appears in bulletin feed.
- **AC-061: Successfully Publish Notice With File Attachment**
  - **Scenario:** Administrator publishes a notice with a 2 MB PDF document.
  - **Conditions:** Valid title, body, importance `3`, and valid PDF attachment.
  - **Expected Behavior:** System saves file to `noticeUploads/` and stores filename in database.
  - **Expected Outcome:** Notice published successfully; attached file is accessible in feed.
- **AC-062: Rejection on File Attachment Exceeding 200 MB**
  - **Scenario:** User attempts to attach a file larger than 200 MB.
  - **Conditions:** File size is 205 MB.
  - **Expected Behavior:** System checks file size before moving to disk.
  - **Expected Outcome:** Upload rejected with error message `"File is too large, allowed limit is 200 MB"`; notice is not created.
- **AC-063: Rejection on Missing Title**
  - **Scenario:** User attempts to publish notice leaving the Title field empty.
  - **Conditions:** Empty Title input.
  - **Expected Behavior:** Client-side HTML5 validation halts submission.
  - **Expected Outcome:** Form not submitted; user prompted to enter Title.

### Test Data Requirements
- Title: `Annual Sports Day 2026`
- Body: `Track and field events commence at 9:00 AM on the main ground.`
- Importance: `3` (Urgent)
- Sample File: `schedule.png` (under 200 MB)

### Dependencies & Isolation
- **Dependencies:** Active Admin or Owner session.
- **Testing in Isolation:** Open `/admin_panel/noticeboard.php` or `/owner_panel/notices.php` and submit a notice directly.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Broadcast functionality independent of classes, students, or exams. |
| **Negotiable** | Yes | Details publishing constraints and priority classification without prescribing SQL syntax. |
| **Valuable** | Yes | Crucial administrative communication mechanism. |
| **Estimable** | Yes | Standard content form with defined 200 MB file boundary. |
| **Small** | Yes | Strictly addresses notice creation and publishing. |
| **Testable** | Yes | Verified by bulletin board listing and attachment availability. |


---

## Story ID: US-022
- **Title:** Bus Registration, Staff Assignment and Sequential Route Management
- **Module:** Transportation & Bus Fleet
- **Priority:** Medium
- **User Role:** Administrator (`admin`)
- **Story Type:** Functional / Fleet Management

### User Story Statement
As an Administrator,  
I want to register school buses, assign drivers and helpers with contact details, define sequential route stops with arrival times, and manage the fleet,  
So that student school bus transportation is organized, drivers/helpers are accountable, and bus routes are scheduled.

### Business Context
Institutions providing student transit must manage their fleet of vehicles, keep track of drivers and safety helpers for emergency contact, and define accurate stop locations with arrival times along each bus route.

### Scope
- **In Scope:** Bus management portal (`admin_panel/buses.php`); Bus Title and Bus Number registration; Driver Name & Contact, Helper Name & Contact inputs; generating unique Bus ID (`time()`); inserting/updating records in `buses` and `bus_staff` within a database transaction (`saveBus.php`); default initial terminal route stop (`SCHOOL`, `10:00 AM`); managing sequential route stops with location, arrival time, and serial sequence (`saveAllBusStops.php`); deleting bus stops (`deleteBusStop.php`); deleting a bus fleet record (`deleteBus.php`).
- **Out of Scope:** Live GPS satellite tracking (UI supports static stop schedules).

### Preconditions
1. User must be authenticated as an `admin`.

### Detailed Functional Description
1. **Bus & Staff Registration:**
   - Administrator navigates to Bus Service (`admin_panel/buses.php`).
   - Clicks "Add Bus" to open registration modal.
   - Enters: Bus Title (e.g., "North Route Express"), Bus Plate Number (e.g., "DL-01-AB-1234"), Driver Name, Driver Phone (10 digits), Helper Name, Helper Phone.
   - Clicks `"Submit"`.
   - `saveBus.php` initiates a database transaction:
     - Inserts record into `buses` (`bus_id`, `bus_title`, `bus_number` in uppercase).
     - Inserts Driver into `bus_staff` (`role = 'driver'`).
     - Inserts Helper into `bus_staff` (`role = 'helper'`).
     - Automatically creates the default terminal stop in `bus_root` (`location = 'SCHOOL'`, `arrival_time = '10:00 AM'`, `serial = 1`).
     - Commits transaction; returns `{"status":"success","message":"Created successfully!"}`.
2. **Sequential Route Stops Setup:**
   - Administrator selects a bus from the fleet list to view its route (`showBusRoot.php`).
   - Clicks "Add Stop" to add pick-up points (e.g. Stop 1: "Green Park Metro", Arrival: "07:15 AM").
   - Users can add multiple stops and re-order sequence.
   - Clicks `"Save Route"`.
   - `saveAllBusStops.php` clears existing route stops for that `bus_id` and re-inserts all stops in sequential order with incrementing `serial` numbers ($1, 2, 3\dots$).
   - Returns `{"status":"success","message":"Changes saved successfully!"}`.
3. **Bus Deletion:** Administrator can delete a bus, removing it and associated staff and route stops from the database (`deleteBus.php`).

### Business Rules
- **BR-064 (Transactional Multi-Entity Fleet Creation):** Bus registration must atomically insert records into `buses`, `bus_staff` (Driver and Helper), and `bus_root` (default terminal stop) within a database transaction.
- **BR-065 (Uppercase Bus Numbers):** Vehicle license plate numbers must be normalized to uppercase characters.
- **BR-066 (Strict Sequential Ordering):** Route stops must maintain an unbroken integer sequence (`serial` $1, 2, 3\dots$) representing the physical driving order of the bus.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Bus Title (`bus-title`) | Name of bus route / line | Yes | String | Plaintext characters | Max 100 characters; cannot be blank. | `Yellow Bus 03` |
| Bus Number (`bus-number`) | Vehicle license plate | Yes | String | Alphanumeric (converted to uppercase) | Max 20 characters; cannot be blank. | `HR-26-BR-9901` |
| Driver Name (`driver-name`) | Full name of assigned driver | Yes | String | Text characters | Max 100 characters; cannot be blank. | `Rajesh Kumar` |
| Driver Contact (`driver-contact`)| Driver phone number | Yes | String | 10-15 digits | Numeric contact string. | `9876543210` |
| Helper Name (`helper-name`) | Full name of bus attendant | Yes | String | Text characters | Max 100 characters; cannot be blank. | `Mukesh Singh` |
| Helper Contact (`helper-contact`)| Helper phone number | Yes | String | 10-15 digits | Numeric contact string. | `9876543211` |
| Stop Location (`location`) | Name of pick-up point | Yes | String | Text address / landmark | Max 255 characters; cannot be blank. | `Main Market Gate` |
| Arrival Time (`arrival_time`) | Scheduled morning pick-up | Yes | Time String | 12-hr time format (`HH:MM AM/PM`) | Cannot be blank. | `07:15 AM` |

### Acceptance Criteria
- **AC-096: Successfully Register New Bus with Staff and Default Stop**
  - **Scenario:** Administrator registers a new school bus with driver and helper.
  - **Conditions:** Valid title, plate number, driver, and helper contact info.
  - **Expected Behavior:** System executes transaction creating records in `buses`, `bus_staff`, and default `SCHOOL` stop in `bus_root`.
  - **Expected Outcome:** Returns `Created successfully!`; new bus appears in fleet directory.
- **AC-097: Enforce Uppercase Plate Numbers**
  - **Scenario:** Administrator enters lowercase bus plate number `up-14-bx-1234`.
  - **Conditions:** Input is lowercase text.
  - **Expected Behavior:** System converts plate string to uppercase (`UP-14-BX-1234`).
  - **Expected Outcome:** Stored bus record has uppercase plate number.
- **AC-098: Save Sequential Bus Route Stops**
  - **Scenario:** Administrator configures 3 pickup stops along the route.
  - **Conditions:** Stops: Stop 1 (06:45 AM), Stop 2 (07:05 AM), Stop 3 (07:25 AM).
  - **Expected Behavior:** System deletes old stops and inserts new stops with serials 1, 2, 3.
  - **Expected Outcome:** Returns `Changes saved successfully!`; stops render in chronological sequence.
- **AC-099: Delete Fleet Bus Record**
  - **Scenario:** Administrator deletes a retired bus from the fleet.
  - **Conditions:** Bus `1718791984` exists.
  - **Expected Behavior:** System deletes bus and associated route records.
  - **Expected Outcome:** Bus is removed from the fleet directory.

### Test Data Requirements
- Bus Title: `Metro Feeder Bus`
- Plate: `DL-1A-9876`
- Driver: `Kishan Lal` (Phone: `9876543201`)
- Helper: `Sonu Kumar` (Phone: `9876543202`)
- Stop: `City Center Metro`, Time: `07:10 AM`

### Dependencies & Isolation
- **Dependencies:** Active Admin session.
- **Testing in Isolation:** Open `/admin_panel/buses.php` and test bus registration, route stops management, and fleet deletion.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Fleet management operates independently of student grades or syllabus. |
| **Negotiable** | Yes | Specifies fleet and route configuration without dictating database engines. |
| **Valuable** | Yes | Important logistics management capability for student transportation. |
| **Estimable** | Yes | Concrete form inputs and structured sequential route array. |
| **Small** | Yes | Strictly addresses vehicle, staff, and route setup. |
| **Testable** | Yes | Roster lists, route sequences, and staff cards are directly testable. |


---

## Story ID: US-023
- **Title:** Student Bus Transportation Request Submission and Route Schedule Tracking
- **Module:** Transportation & Bus Fleet
- **Priority:** Medium
- **User Role:** Student (`student`), Administrator (`admin`)
- **Story Type:** Functional / Student Services

### User Story Statement
As a Student,  
I want to view available bus routes, pick-up stops, and arrival times, and submit a formal request for bus service, and allow administrators to approve my request,  
So that I can register for institutional school transit and access my bus route schedule.

### Business Context
Students who require school bus transportation need to explore route stops to identify the closest morning pick-up location. Once identified, submitting a service request allows administrators to allocate bus seating and approve transit privileges.

### Scope
- **In Scope:** Student bus panel (`student_panel/buspanel.php`); displaying "Request For Bus" button if `students.request` is empty; submitting transit request (`student_panel/fetch-data/send-request.php`) setting `request = 'pending'`; displaying pending status placeholder (`"pending"`); Admin bus requests approval panel (`admin_panel/partials/bus-requests.php`, `Accept-request.php`); updating student status to approved; route schedule view displaying stops and arrival times (`student_panel/buslocation.php`).
- **Out of Scope:** Online bus fee payment integration (static fee records handled separately).

### Preconditions
1. User must be authenticated as `student` or `admin`.
2. School buses and route stops must be configured in the system.

### Detailed Functional Description
1. **Student Bus Request Submission:**
   - Student navigates to Bus Service in the Student Portal (`student_panel/buspanel.php`).
   - System checks `students.request` for the student's ID (`$_SESSION['uid']`):
     - **If `request == ""` (Not Requested):** Displays blue button `"Request For Bus"` (`#request`).
     - **If `request == "pending"`:** Displays an illustrative pending image/banner indicating the request is awaiting administrative approval.
     - **If `request == "accepted"` (Approved):** Renders the assigned Bus Card with Driver Name, Driver Contact, Helper Name, Helper Contact, and Bus Plate Number.
   - When the student clicks `"Request For Bus"`, system invokes `send-request.php`.
   - Executes: `UPDATE students SET request = 'pending', request_date = CURRENT_DATE, request_time = CURRENT_TIME WHERE id = ?`.
   - UI immediately updates to show the pending status state.
2. **Administrative Approval:**
   - Administrator opens Bus Requests in Admin portal (`admin_panel/partials/bus-requests.php`).
   - Renders pending student requests showing Student Photo, Name, Class, and Date of Request.
   - Admin clicks `"Accept"`: System executes `Accept-request.php`, updating `students.request = 'accepted'`.
3. **Route Stops & Schedule Tracking:**
   - Student navigates to Bus Location / Schedule (`student_panel/buslocation.php`).
   - System lists the chronological stops and morning arrival times for their bus line.

### Business Rules
- **BR-067 (Three-State Transit Lifecycle):** Student transit access operates in three discrete states: Unrequested (`""`), Pending Review (`"pending"`), and Approved (`"accepted"`).
- **BR-068 (Duplicate Request Prevention):** A student with a `"pending"` or `"accepted"` request cannot submit duplicate bus requests.
- **BR-069 (Request Date/Time Audit):** When a student requests bus transit, the system must record the exact current date and time in `request_date` and `request_time`.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Student ID (`id`) | Unique student ID | Yes | String | `S` followed by timestamp | Must match authenticated student. | `S1718791292` |
| Transit Status (`request`) | Bus request status | Yes | String | `""`, `'pending'`, `'accepted'` | System state. | `pending` |

### Acceptance Criteria
- **AC-100: Submit New Bus Service Request**
  - **Scenario:** Student with no active transit request clicks "Request For Bus".
  - **Conditions:** Student `S1718791292` has `request = ""`.
  - **Expected Behavior:** System sets `students.request = 'pending'` and records timestamp.
  - **Expected Outcome:** Button disappears; pending application graphic/banner renders.
- **AC-101: Display Pending State for Awaiting Applications**
  - **Scenario:** Student with pending request loads the Bus panel.
  - **Conditions:** `students.request == 'pending'`.
  - **Expected Behavior:** System detects pending state.
  - **Expected Outcome:** UI displays pending notification; "Request For Bus" button is hidden.
- **AC-102: Administrator Approves Transit Request**
  - **Scenario:** Administrator reviews pending requests and clicks "Accept".
  - **Conditions:** Student request is pending.
  - **Expected Behavior:** System executes `UPDATE students SET request = 'accepted'`.
  - **Expected Outcome:** Request is removed from pending list; student now has full access to assigned bus card.
- **AC-103: Student Route Stop Schedule Inspection**
  - **Scenario:** Student opens Bus Location schedule view.
  - **Conditions:** Bus has configured stops in `bus_root`.
  - **Expected Behavior:** System renders list of stops ordered by serial sequence.
  - **Expected Outcome:** Student can view stop landmarks and scheduled morning arrival times.

### Test Data Requirements
- Student: `S1718791292` (`student@gmail.com`)
- Target Bus: `Bus 1` (Stops: `Stop 1` [06:50 AM], `Stop 2` [07:00 AM], `SCHOOL` [10:00 AM])

### Dependencies & Isolation
- **Dependencies:** Configured bus fleet and enrolled student account.
- **Testing in Isolation:** Log in as `student@gmail.com` to `/student_panel/buspanel.php`, click "Request For Bus", then verify the pending state in MySQL `students.request`.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Can be tested using any student account and existing bus route. |
| **Negotiable** | Yes | Specifies student request lifecycle without dictating UI animation libraries. |
| **Valuable** | Yes | Student self-service capability to secure institutional transit. |
| **Estimable** | Yes | Discrete 3-state workflow (`""` $\rightarrow$ `pending` $\rightarrow$ `accepted`). |
| **Small** | Yes | Strictly addresses bus transit requests and schedule viewing. |
| **Testable** | Yes | Verifiable through UI state changes, database flags, and stop listings. |

