# USER STORIES - PERSON 3 (US-014, US-016, US-020, US-021)

Reference: see 01_PROJECT_OVERVIEW for roles, environment and default credentials.
This set is self-contained: it does not depend on data or work from any other person.

---

## Story ID: US-014
- **Title:** Notice Stream Inspection, Attached Document Download and Notice Removal
- **Module:** Institutional Notice Board
- **Priority:** Medium
- **User Role:** All Users (Admin, Teacher, Student, Owner)
- **Story Type:** Functional / Communication

### User Story Statement
As an authenticated user (Administrator, Teacher, Student, or Owner),  
I want to view the institutional notice board stream, filter/inspect notice contents, download attached files, and allow administrators to delete expired notices,  
So that I stay informed of official announcements and administrators can curate the bulletin board.

### Business Context
Notices must be consumable by all school stakeholders on their respective portals. Students and teachers need to review details and download schedules, while administrators must maintain a clean bulletin board by purging obsolete announcements.

### Scope
- **In Scope:** Notice feed display across all panels (`admin_panel/noticeboard.php`, `teacher_panel/noticeboard.php`, `student_panel/index.php`, `owner_panel/notices.php`); visual priority indicators (color-coded badges based on `importance`: Low, Normal, Urgent); downloading attached files from `noticeUploads/`; inspecting full notice text in modal (`fetchNoticeText.php`); deleting notices (`deleteNotice.php`, `notice-delete.php`) with unlinking of attached files from disk.
- **Out of Scope:** Editing published notice content (system uses delete and re-create).

### Preconditions
1. User must be authenticated in their respective portal.
2. At least one notice must exist in `notice` table.

### Detailed Functional Description
1. User navigates to the Notice Board / Notices page or inspects the dashboard bulletin widget.
2. The system loads notices from `notice` table ordered by timestamp descending (`fetchNotices.php`, `getNoticeForDashboard.php`).
3. Each notice card renders: Title, Publish Date, Sender Identity, Importance Badge (Red for Urgent, Yellow/Blue for Normal, Green/Grey for Low), and a snippet of the Body.
4. If a file is attached: A download link/button is displayed linking to `../noticeUploads/[filename]`. The user clicks the link to download or view the file in browser.
5. **Full Text Modal:** User clicks on a notice card to open a modal window displaying the full announcement text.
6. **Notice Deletion (Admin/Owner):**
   - Administrator or Owner clicks the red Trash icon on a notice card.
   - System invokes `assets/deleteNotice.php` (or `owner_panel/fetch-data/notice-delete.php`).
   - If a file attachment exists, deletes the physical file from `noticeUploads/` using `unlink()`.
   - Deletes the record from `notice` table.
   - Returns `"success"` and removes the notice card from the feed.

### Business Rules
- **BR-041 (Public Stakeholder Visibility):** All active notices are publicly visible to all authenticated roles across the institution.
- **BR-042 (Physical Asset Cleanup on Deletion):** Deleting a notice must physically remove any attached file from the `noticeUploads/` directory.
- **BR-043 (Role Deletion Authorization):** Deletion capabilities are restricted to Administrators and School Owners.

### Field Specifications
*This functionality is primarily a consumption and maintenance feed; no form input fields are required.*

### Acceptance Criteria
- **AC-064: Render Notice Cards with Priority Badges**
  - **Scenario:** User views the notice board containing notices with various importance levels.
  - **Conditions:** Notices exist with importance `1`, `2`, and `3`.
  - **Expected Behavior:** System renders notices sorted chronologically with appropriate visual badges.
  - **Expected Outcome:** Urgent notices are visually highlighted; titles and dates are accurately formatted.
- **AC-065: Download Attached Notice Document**
  - **Scenario:** Student clicks the attachment link on a notice with a PDF file.
  - **Conditions:** Notice record has a valid file in `noticeUploads/`.
  - **Expected Behavior:** Browser initiates download or inline preview of the file from `noticeUploads/`.
  - **Expected Outcome:** File opens/downloads without 404 error.
- **AC-066: View Full Notice Body in Modal**
  - **Scenario:** User clicks "Read More" or clicks on a notice item.
  - **Conditions:** Notice body contains lengthy text.
  - **Expected Behavior:** System fetches full text and displays modal dialog.
  - **Expected Outcome:** Complete body text is readable in modal.
- **AC-067: Delete Notice and Unlink Attached File**
  - **Scenario:** Administrator deletes a notice that has an attached image.
  - **Conditions:** Notice `s_no = 51` exists with file `A98765432101718791385.png`.
  - **Expected Behavior:** System deletes database record and unlinks file from disk.
  - **Expected Outcome:** System confirms deletion; card disappears from feed; file is deleted from `noticeUploads/`.

### Test Data Requirements
- Default Seed Notice: `s_no = 53` (`Holiday notice`, Importance `1`).
- Notice with attachment: `s_no = 51` (`Notice title`, Attachment `A98765432101718791385.png`).

### Dependencies & Isolation
- **Dependencies:** Existing records in `notice` table.
- **Testing in Isolation:** Open `/teacher_panel/noticeboard.php` or `/student_panel/index.php` to verify display/download; open `/admin_panel/noticeboard.php` to verify deletion.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Feeds can be tested independently across any user portal. |
| **Negotiable** | Yes | Specifies bulletin rendering, download, and deletion behaviors. |
| **Valuable** | Yes | Informs all institutional users of official school updates. |
| **Estimable** | Yes | Straightforward feed retrieval and file download/delete actions. |
| **Small** | Yes | Strictly addresses notice viewing, downloading, and removal. |
| **Testable** | Yes | Badges, modal contents, downloads, and deletion removals are visually testable. |


---

## Story ID: US-016
- **Title:** Study Notes Upload with File Attachment, Commenting and Class Filtering
- **Module:** Lecture Notes Management
- **Priority:** Medium
- **User Role:** Administrator (`admin`), Teacher (`teacher`), Student (`student`)
- **Story Type:** Functional / Academic Content

### User Story Statement
As an Administrator or Teacher,  
I want to upload instructional study notes with titles, descriptive comments, class/subject tagging, and attached files, and allow students to filter and download notes,  
So that students have continuous access to classroom learning materials, lecture slides, and homework resources.

### Business Context
Instructors supplement classroom lectures with digital notes, reference PDFs, and homework assignments. A categorized notes repository allows students to access learning materials organized by class and subject at any time.

### Scope
- **In Scope:** Notes upload interface (`admin_panel/notes.php`, `teacher_panel/notes.php`); Title, Class, Subject, Comment, and File Attachment inputs; file storage in `notesUploads/` with unique prefix; inserting into `notes` table (`uploadNotes.php`); class-based notes directory filtering; detailed note modal (`showNotesInfo.php`); note deletion (`deleteNote.php`); student notes exploration and file download in Student Workspace (`student_panel/workspace.php`).
- **Out of Scope:** Student submissions/homework turn-in (not implemented).

### Preconditions
1. User must be authenticated as `admin`, `teacher`, or `student`.
2. Target Class and Subject must exist.

### Detailed Functional Description
1. **Teacher / Admin Notes Creation:**
   - User navigates to Notes page (`notes.php`).
   - Enters Note Title, selects Class and Subject, types teacher comments/instructions, and attaches a study file (document or image).
   - Clicks `"Upload Note"`.
   - `uploadNotes.php` validates that all inputs and file are present without upload errors.
   - Saves file to `notesUploads/` prefixed with `senderId + time()`.
   - Inserts record into `notes` (`sender_id`, `editor_id`, `class`, `subject`, `title`, `comment`, `file`, `timestamp`).
   - Returns `"success"` and displays confirmation; note appears in notes table.
2. **Browsing and Modal Inspection:**
   - Users can filter notes by Class and Subject.
   - Clicking on a note row opens a modal (`showNotesInfo.php`) displaying Title, Author, Subject, Class, Timestamp, Comment, and an "Open File" button.
3. **Note Deletion (Teacher / Admin):**
   - User clicks Delete on a note.
   - System invokes `deleteNote.php`, deletes the physical file from `notesUploads/`, and deletes the database record.
4. **Student Access:**
   - Student navigates to Workspace (`student_panel/workspace.php`).
   - System displays study notes published for the student's enrolled class.
   - Student reviews teacher comments and clicks the attachment link to download study materials.

### Business Rules
- **BR-046 (Mandatory Attachment):** Notes creation requires an attached file; text-only notes without attachments are rejected.
- **BR-047 (Scoped Student Delivery):** Students can only view notes published for their enrolled class.
- **BR-048 (Storage Cleanup on Deletion):** Deleting a note must delete both the database record and the attached file from `notesUploads/`.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Title (`title`) | Title of study note / topic | Yes | String | Plaintext | Max 100 characters; cannot be blank. | `Thermodynamics Chapter 3` |
| Class (`class`) | Enrolled class | Yes | String | Configured class (e.g. `12c`) | Mandatory selection. | `12c` |
| Subject (`subject`) | Target subject | Yes | String | Configured subject | Mandatory selection. | `Physics` |
| Comment (`comment`) | Teacher instructions / notes | Yes | String | Plaintext / Multiline | Max 1000 characters; cannot be blank. | `Read sections 3.1 to 3.4 for Monday.` |
| File (`file`) | Study file / lecture slides | Yes | Binary File | PDF, Document, or Image | Must be attached without error. | `ch3_thermo.pdf` |

### Acceptance Criteria
- **AC-072: Successfully Publish Study Note with Attachment**
  - **Scenario:** Teacher submits complete note with attached PDF.
  - **Conditions:** Class `12c`, Subject `Hindi`, valid Title, Comment, and attachment.
  - **Expected Behavior:** System saves file in `notesUploads/` and inserts into `notes`.
  - **Expected Outcome:** System returns `"success"`; note card renders in notes list.
- **AC-073: Rejection on Missing File Attachment**
  - **Scenario:** Teacher attempts to publish note without attaching a file.
  - **Conditions:** Title and comment entered; file field left empty.
  - **Expected Behavior:** System detects missing file input.
  - **Expected Outcome:** System returns `"Something went Wrong!1"`; note is not created.
- **AC-074: Filter Notes by Class and Subject**
  - **Scenario:** User filters notes directory by Class `12c`.
  - **Conditions:** Notes exist across multiple classes.
  - **Expected Behavior:** Table refreshes to show only notes matching Class `12c`.
  - **Expected Outcome:** Only Class 12c study notes are visible.
- **AC-075: Open Note Details Modal and Download Attachment**
  - **Scenario:** User clicks on a note in the directory.
  - **Conditions:** Valid note selected.
  - **Expected Behavior:** Modal displays complete note text, author, and attachment link.
  - **Expected Outcome:** User can read teacher instructions and click to download the attached file.
- **AC-076: Delete Study Note and Physical Attachment**
  - **Scenario:** Teacher deletes an existing study note.
  - **Conditions:** Note exists in `notes` with file in `notesUploads/`.
  - **Expected Behavior:** System executes `deleteNote.php`, deletes file from disk, and removes database row.
  - **Expected Outcome:** Note is removed from directory; file no longer exists in `notesUploads/`.

### Test Data Requirements
- Title: `Hindi Homework Week 2`
- Class: `12c`, Subject: `Hindi`
- Comment: `Complete exercises on page 45.`
- Sample File: `homework.png`

### Dependencies & Isolation
- **Dependencies:** Configured Class and Subject.
- **Testing in Isolation:** Open `/teacher_panel/notes.php` to publish and delete notes; log into `/student_panel/workspace.php` to verify student file download.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Content distribution workflow independent of exams or attendance. |
| **Negotiable** | Yes | Details notes publishing and download workflow rather than filesystem mechanics. |
| **Valuable** | Yes | Core academic capability for sharing study materials with students. |
| **Estimable** | Yes | Standard multipart form submission with straightforward modal inspection. |
| **Small** | Yes | Strictly addresses study note distribution. |
| **Testable** | Yes | Observable via directory cards, modal data, file downloads, and deletion cleanup. |

---

## Story ID: US-020
- **Title:** Teacher Leave Application Submission, Duration Calculation and Resubmission
- **Module:** Staff Leave Management
- **Priority:** High
- **User Role:** Teacher (`teacher`)
- **Story Type:** Functional / Employee Self-Service

### User Story Statement
As a Teacher,  
I want to submit a formal leave application specifying leave category, reason, start date, and end date, view my application status, and edit pending requests,  
So that I can request planned or emergency time off and track administrative approvals.

### Business Context
Teachers require a formalized digital process to request time off for illness, family obligations, or personal matters. Enforcing future-date rules and maintaining status visibility ensures uninterrupted classroom coverage.

### Scope
- **In Scope:** Leave application form (`teacher_panel/leaves.php`); Leave Type dropdown (Casual, Medical, Maternity, Marriage, Paternity, Other); Leave Description textarea; Start Date and End Date pickers; validation that Start Date $>$ today's date; inserting application into `leaves` table with status `'pending'` (`submitLeave.php`); displaying previous leaves list with status badges (`pending`, `approved`, `rejected`); editing pending leave requests (`UPDATE leaves WHERE status = 'pending'`).
- **Out of Scope:** Leave balance quotas / deduction accruals (not implemented).

### Preconditions
1. User must be authenticated as a `teacher`.

### Detailed Functional Description
1. Teacher navigates to Leaves page (`teacher_panel/leaves.php`).
2. Teacher fills out the "New Leave" form:
   - **Leave Type:** Dropdown (Casual Leave, Medical Leave, Maternity Leave, Marriage Leave, Paternity Leave, Other Leave).
   - **Leave Description:** Explanation / justification for absence.
   - **Start Date:** Calendar picker (`YYYY-MM-DD`).
   - **End Date:** Calendar picker (`YYYY-MM-DD`).
3. Teacher clicks `"SUBMIT"`.
4. `submitLeave.php` compares `start_date` with today's date:
   - If $\text{today's date} \ge \text{start\_date}$: Rejects submission with error `{"status":"ERROR","message":"Start date must be greater than today!"}`.
5. If valid future date:
   - Inserts record into `leaves` (`sender_id = $_SESSION['uid']`, `send_date = current_timestamp()`, `leave_type`, `leave_desc`, `start_date`, `end_date`, `status = 'pending'`).
   - Returns `{"status":"success","message":"Leave application sended successfully!"}`.
6. The page refreshes and displays the new application in the "Previous Leaves" list tagged with a yellow `"pending"` badge.
7. **Editing Pending Leave:**
   - For any application in `'pending'` status, an "Edit" icon is available.
   - Clicking Edit populates the form with existing data and sets hidden field `s_no`.
   - Teacher modifies dates or description and clicks Submit.
   - System updates the record where `status = 'pending'` and resets `send_date` to current timestamp.

### Business Rules
- **BR-058 (Future Start Date Requirement):** The start date of a leave application must strictly be greater than the current calendar date ($start\_date > today$). Backdated leaves are forbidden.
- **BR-059 (Default Pending Status):** All newly submitted leave applications must be assigned `status = 'pending'`.
- **BR-060 (Pending Mutation Restriction):** Teachers can only update or resubmit a leave application while its status is `'pending'`. Once approved or rejected by an administrator, the application is locked.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Leave Type (`leave-type`) | Category of absence | Yes | String | Dropdown: `Casual Leave`, `Medical Leave`, `Maternity Leave`, `Marriage Leave`, `Paternity Leave`, `Other Leave` | Mandatory selection. | `Medical Leave` |
| Leave Description (`leave-desc`) | Detailed reason for leave | Yes | String | Plaintext / Multiline | Max 255 characters; cannot be blank. | `Scheduled dental surgery recovery.` |
| Start Date (`start-date`) | First day of absence | Yes | Date String | `YYYY-MM-DD` | Must be strictly greater than today's date. | `2026-11-25` |
| End Date (`end-date`) | Last day of absence | Yes | Date String | `YYYY-MM-DD` | Valid calendar date $\ge$ Start Date. | `2026-11-28` |

### Acceptance Criteria
- **AC-088: Successfully Submit Future-Dated Leave Application**
  - **Scenario:** Teacher submits a valid medical leave application with a future start date.
  - **Conditions:** Current date is `2026-11-19`; Start Date is `2026-11-25`, End Date is `2026-11-28`.
  - **Expected Behavior:** System validates date and inserts record with `status = 'pending'`.
  - **Expected Outcome:** System returns `"success"`; leave appears in history with yellow "pending" badge.
- **AC-089: Rejection on Backdated or Current-Date Start Date**
  - **Scenario:** Teacher attempts to submit leave starting today or in the past.
  - **Conditions:** Today is `2026-11-19`; user selects Start Date `2026-11-19` or `2026-11-15`.
  - **Expected Behavior:** System detects `today >= startDate`.
  - **Expected Outcome:** Submission rejected with message `"Start date must be greater than today!"`; no record inserted.
- **AC-090: Successfully Edit Pending Leave Application**
  - **Scenario:** Teacher updates the description of a pending leave request.
  - **Conditions:** Leave application has `status = 'pending'`.
  - **Expected Behavior:** System executes UPDATE on `leaves` where `s_no` matches and `status = 'pending'`.
  - **Expected Outcome:** System returns `{"status":"updated","message":"Leave application updated successfully!"}`; updated description appears in list.
- **AC-091: Validation on Missing Mandatory Inputs**
  - **Scenario:** Teacher submits leave form with empty description or unselected leave type.
  - **Conditions:** Description left blank.
  - **Expected Behavior:** Client-side HTML5 validation halts submission.
  - **Expected Outcome:** Form not submitted; user prompted to complete required fields.

### Test Data Requirements
- Teacher Account: `teacher@gmail.com`
- Valid Future Start Date: 5 days from today
- Invalid Start Date: Today's date or yesterday's date
- Type: `Casual Leave`, Reason: `Family function in hometown`

### Dependencies & Isolation
- **Dependencies:** Active Teacher session.
- **Testing in Isolation:** Open `/teacher_panel/leaves.php` and submit/edit leave requests directly.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Can be tested completely independently by any teacher. |
| **Negotiable** | Yes | Specifies leave workflow and date boundary rules without prescribing SQL syntax. |
| **Valuable** | Yes | Core employee self-service capability for faculty absence management. |
| **Estimable** | Yes | Concrete inputs, clear date validation, and defined state transitions. |
| **Small** | Yes | Strictly addresses teacher leave application submission and editing. |
| **Testable** | Yes | Date rejections, pending status badges, and database records are verifiable. |


---

## Story ID: US-021
- **Title:** Administrative Leave Review, Approval Decisioning and Leave History Auditing
- **Module:** Staff Leave Management
- **Priority:** High
- **User Role:** Administrator (`admin`)
- **Story Type:** Functional / Workflow Approval

### User Story Statement
As an Administrator,  
I want to review all submitted teacher leave applications, inspect leave reasons and dates, and make approve or reject decisions,  
So that staff absences are formally authorized and accurate institutional leave records are maintained.

### Business Context
Administrative management must review faculty leave requests to arrange substitute teacher coverage. Administrators require a centralized dashboard to inspect pending requests, review teacher reasons, and approve or reject applications with immediate database status updates.

### Scope
- **In Scope:** Administrative leave dashboard (`admin_panel/dashboard.php`, `getAllLeavesForAdmin.php`, `fetchLeaveDetails.php`); displaying leave cards with Teacher Photo, Name, Subject, Duration, and Dates; decision buttons ("Accept" / "Reject"); updating `leaves.status` to `'approved'` or `'rejected'` (`changeLeaveStatus.php`); leave statistics summary cards (Pending, Approved, Rejected counts via `fetchLeaveCardsData.php`).
- **Out of Scope:** Multi-tiered hierarchical approvals (single admin decision implemented).

### Preconditions
1. User must be authenticated as an `admin`.
2. At least one leave application must exist in `leaves` table.

### Detailed Functional Description
1. Administrator navigates to Dashboard or Leaves view (`admin_panel/dashboard.php`).
2. The page renders high-level summary cards (`fetchLeaveCardsData.php`) showing Total Applications, Pending Count, Approved Count, and Rejected Count.
3. System loads leave application cards (`getAllLeavesForAdmin.php`):
   - Each card displays: Teacher Profile Photo, Teacher Name, Assigned Subject, Dates (Start Date to End Date), Number of Days, Reason text, and Action buttons.
4. **Approval Action:**
   - Administrator clicks `"Accept"` (Approve) button.
   - System invokes `changeLeaveStatus.php` with `s_no` and `status = 'approved'`.
   - Executes: `UPDATE leaves SET status = 'approved' WHERE s_no = ?`.
   - Returns `{"status":"success","message":"Approved successfully!"}`.
   - The card status badge updates to green `"Approved"`.
5. **Rejection Action:**
   - Administrator clicks `"Reject"` button.
   - System invokes `changeLeaveStatus.php` with `s_no` and `status = 'rejected'`.
   - Executes: `UPDATE leaves SET status = 'rejected' WHERE s_no = ?`.
   - Returns `{"status":"success","message":"Rejected successfully!"}`.
   - The card status badge updates to red `"Rejected"`.

### Business Rules
- **BR-061 (Permitted Status Transitions):** Application status must strictly transition from `'pending'` to either `'approved'` or `'rejected'`. Arbitrary status strings are rejected with `"Invalid status!"`.
- **BR-062 (Administrative Exclusivity):** Only Administrators have authority to update leave application statuses.
- **BR-063 (Immediate Teacher Visibility):** Status changes made by the administrator must reflect immediately in the teacher's leave history view.

### Field Specifications
| Field Name | Description | Mandatory | Data Type | Accepted Format / Values | Validation Rules | Example |
|:---|:---|:---|:---|:---|:---|:---|
| Leave Record ID (`s_no`) | Unique record ID of leave request | Yes | Integer | Valid primary key in `leaves` | Must exist in `leaves`. | `12` |
| Decision Status (`status`) | Approved or Rejected decision | Yes | String | Strictly `'approved'` or `'rejected'` | Valid status string. | `approved` |

### Acceptance Criteria
- **AC-092: Approve Pending Teacher Leave Application**
  - **Scenario:** Administrator approves a pending leave request.
  - **Conditions:** Leave `s_no = 12` has `status = 'pending'`.
  - **Expected Behavior:** System executes `UPDATE leaves SET status = 'approved' WHERE s_no = 12`.
  - **Expected Outcome:** System returns `Approved successfully!`; UI updates card to green "Approved"; teacher portal shows "approved".
- **AC-093: Reject Pending Teacher Leave Application**
  - **Scenario:** Administrator rejects a leave request.
  - **Conditions:** Leave `s_no = 13` has `status = 'pending'`.
  - **Expected Behavior:** System updates status to `'rejected'`.
  - **Expected Outcome:** System returns `Rejected successfully!`; UI card updates to red "Rejected".
- **AC-094: Reject Invalid Status Parameter**
  - **Scenario:** Request submitted with unsupported status value (e.g. `'cancelled'`).
  - **Conditions:** Status value is not `'approved'` or `'rejected'`.
  - **Expected Behavior:** Backend rejects invalid status value.
  - **Expected Outcome:** System returns `{"status":"ERROR","message":"Invalid status!"}`; database remains unchanged.
- **AC-095: Accurate Leave Summary Statistics**
  - **Scenario:** Administrator views dashboard leave count metrics.
  - **Conditions:** Database has 2 Pending, 3 Approved, and 1 Rejected leave.
  - **Expected Behavior:** System tallies counts by status group.
  - **Expected Outcome:** Metrics cards display: Pending: 2, Approved: 3, Rejected: 1.

### Test Data Requirements
- Pending Leave Record: `s_no = 12` (Sender: `T1718791191`, Type: `Medical Leave`)
- Admin Account: `admin@gmail.com`

### Dependencies & Isolation
- **Dependencies:** At least one leave application submitted via US-020 (or seed record `s_no = 12`).
- **Testing in Isolation:** Open `/admin_panel/dashboard.php`, review pending leave cards, click "Accept" or "Reject", and verify database update.

### INVEST Self-Assessment
| INVEST Principle | Satisfied? | Explanation |
|:---|:---:|:---|
| **Independent** | Yes | Can be tested using seed leave records or fresh applications from US-020. |
| **Negotiable** | Yes | Focuses on approval decision workflow and audit statistics. |
| **Valuable** | Yes | Necessary administrative oversight for school personnel management. |
| **Estimable** | Yes | Simple state mutation (Pending $\rightarrow$ Approved / Rejected) with metrics aggregation. |
| **Small** | Yes | Strictly covers administrative leave review and decisioning. |
| **Testable** | Yes | Status changes and summary counters are visually and programmatically verifiable. |

