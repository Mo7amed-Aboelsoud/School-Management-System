# API Requirements - Menna

Base URL: `{{baseUrl}}` = https://school-management-system.xo.je
Login first with `User Login` (admin@gmail.com / teacher@gmail.com / student@gmail.com / owner@gmail.com, password `123`); Postman keeps the session cookie.


## Search & List Teachers
- **Method / URL:** `POST {{baseUrl}}/assets/fetchTeachers.php`

Searches teachers by first/last name (supports single word or `first last` space-separated query; empty string returns all teachers) and returns a JSON array of HTML `<tr>` strings.

**Auth:** None enforced server-side (Intended: admin)
**Roles:** admin
**Notes:** Returns a JSON-encoded array of HTML table row strings.

**Parameters (form-urlencoded):**
- `name` (e.g. ``): Teacher name search string (send empty string `""` to list all).

**Documented responses (expected behaviour):**

- **200 OK - Matching teachers found** -> `[   "<tr><td>&nbsp;&nbsp;1.&nbsp;&nbsp;</td><td>T1718791191</td><td class=\"user\">...</td></tr>" ]`
- **200 OK - No matching records** -> `[   "No_Record" ]`
- **200 OK - Missing name parameter** -> `No name`

## List All Teachers (Owner Table Rows)
- **Method / URL:** `POST {{baseUrl}}/owner_panel/fetch-data/fetch-teachers.php`

Returns all teachers as HTML `<tr>` rows with `View More` links to `modal-teacher.php?id=...`.

**Auth:** None
**Roles:** owner
**Notes:** Loaded into `#tb` on `owner_panel/teacher-list.php`.


**Documented responses (expected behaviour):**

- **200 OK - Teachers returned** -> `<tr><th scope='row'>1</th><td>teacher  kumar</td><td>Male</td><td><a href='modal-teacher.php?id=T1718791191'>...</a></td></tr>`
