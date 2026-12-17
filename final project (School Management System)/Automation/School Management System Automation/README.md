# School_Automation (version 2)

Selenium + TestNG + Page Object Model, for the PHP School Management System.
12 scenarios. Each one passes through 2 or 3 screens and, most of them, through 2 or 3 roles (Admin, Teacher, Student, Owner).

## How to run
1. Start the site (Laragon): `http://school-management-system.test`. For another address: `mvn test -DbaseUrl=http://your-address`
2. Reload Maven in IntelliJ, then run `testng.xml` (or `mvn test`).
3. Report: `test-output/ResultsReport.html`. A failed test also has a screenshot in `test-output/screenshots/`.

## Rules of the project
- Every test creates its own data (names start with `AutoTest_`) and deletes it at the end, even when a check fails (`try / finally`).
  No test depends on data that someone else may delete.
- Scenarios never submit attendance, marks or payments, because those cannot be deleted from the site.
- `LoginPage.open()` deletes the cookies, so a scenario can log in with a second role in the same browser.

## Scenarios
| # | Owner | Scenario | Screens | Locators |
|---|-------|----------|---------|----------|
| S01 | Mohamed Aboelsoud | Teacher posts a notice, the Student sees it, the Teacher deletes it | LoginPage > TeacherNoticeBoardPage > StudentHomePage | new, to verify |
| S02 | Mohamed Aboelsoud | Teacher uploads a note, the Student finds it in Workspace, the Teacher deletes it | LoginPage > TeacherNotesPage > StudentWorkspacePage | new, to verify |
| S03 | Mohamed Ali | Wrong password, logout guard, a Teacher cannot open the Admin panel | LoginPage > TeacherDashboardPage > Admin panel | existing + site behaviour |
| S04 | Mohamed Ali | Owner sends a notice, the Student sees it, the Owner deletes it | LoginPage > OwnerNoticePage > StudentHomePage | new, to verify |
| S05 | Ahmed Abdelaziz | Student kumar is the same for Teacher, Owner and Admin | TeacherStudentPage > OwnerStudentListPage > AdminStudentPage | mostly existing |
| S06 | Ahmed Abdelaziz | Attendance list roll number = the ID on the Student's page | LoginPage > TeacherAttendancePage > StudentHomePage | existing |
| S07 | Ahmed Salama | Same periods for the Teacher and the Student on the same day | LoginPage > TeacherTimeTablePage > StudentTimeTablePage | existing |
| S08 | Ahmed Salama | Teacher profile = the teacher in the Owner's list | TeacherDashboardPage > TeacherSettingsPage > OwnerTeacherListPage | mostly existing |
| S09 | Menna | Subjects of the Upload Notes window = Admin's Subjects | LoginPage > AdminSubjectsPage > TeacherNotesPage | upload window is new |
| S10 | Menna | Owner totals = rows of the Students and Teachers lists | OwnerHomePage > OwnerStudentListPage > OwnerTeacherListPage | existing |
| S11 | Rowaida | Syllabus subjects: Teacher = Student | LoginPage > TeacherSyllabusPage > StudentHomePage | mostly existing |
| S12 | Rowaida | Teacher submits a leave, sees it, deletes it | LoginPage > TeacherDashboardPage > TeacherLeavesPage | new, to verify |

## Problems from the first version that are already fixed
- Red SLF4J warning: `slf4j-simple` is in `pom.xml` (one `</dependencies>` only).
- `Cannot locate option with value: A`: the Section options have no `value`. `selectFlexible` uses the value, or the visible text if there is no value.
- `Expected Today's Timetable, Actual Monday`: `getDayName()` waits for a real day name.
- Workspace search with no data: S02 creates the note it searches for.
- The CDP version warning (Chrome 158 vs 155) is harmless and goes away with the next Selenium release.
