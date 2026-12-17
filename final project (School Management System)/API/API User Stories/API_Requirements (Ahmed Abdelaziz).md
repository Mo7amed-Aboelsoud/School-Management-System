# API Requirements - Ahmed Abdelaziz

Base URL: `{{baseUrl}}` = https://school-management-system.xo.je
Login first with `User Login` (admin@gmail.com / teacher@gmail.com / student@gmail.com / owner@gmail.com, password `123`); Postman keeps the session cookie.


## Search & Filter Students by Class/Section/Name
- **Method / URL:** `POST {{baseUrl}}/assets/fetchStudents.php`

Queries students filtered by class (`as`), section (`a`), and optional name (`name`), returning a JSON array of HTML `<tr>` strings.

**Auth:** None enforced server-side (Intended: admin, teacher)
**Roles:** admin, teacher
**Notes:** Note unusual JSON keys: `as` = class, `a` = section.

**Body (JSON):**
```json
{
  "name": "",
  "as": "12c",
  "a": "A"
}
```

**Documented responses (expected behaviour):**

- **200 OK - Students found** -> `[   "<tr><td>&nbsp;&nbsp;1.&nbsp;&nbsp;</td><td>S1718791292</td><td class=\"user\">...</td></tr>" ]`
- **200 OK - No matching students** -> `[   "No_Record" ]`
- **200 OK - Invalid method** -> `[   "Error" ]`

## Get Student Overall Attendance Percentage
- **Method / URL:** `POST {{baseUrl}}/student_panel/fetchAttendencePercentage.php`

Calculates overall `present` and `absent` percentages for the logged-in student across all distinct working days in `attendence`.

**Auth:** Required ($_SESSION['uid'])
**Roles:** student
**Notes:** Feeds the Google Pie Chart on `student_panel/index.php`.


**Documented responses (expected behaviour):**

- **200 OK - Calculated** -> `{   "status": "success",   "present": 100,   "absent": 0 }`
- **200 OK - Non-POST request** -> `{   "status": "Error",   "message": "Something went wrong!" }`
