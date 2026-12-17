# API Requirements - Mohamed Ali

Base URL: `{{baseUrl}}` = https://school-management-system.xo.je
Login first with `User Login` (admin@gmail.com / teacher@gmail.com / student@gmail.com / owner@gmail.com, password `123`); Postman keeps the session cookie.


## Logout (Admin & Teacher Panels JSON)
- **Method / URL:** `POST {{baseUrl}}/assets/logout.php`

Unsets and destroys the active PHP session and returns a JSON confirmation response.

**Auth:** Session Cookie (PHPSESSID)
**Roles:** admin, teacher
**Notes:** Called via XMLHttpRequest from `assets/js/logout.js` in Admin and Teacher portals.


**Documented responses (expected behaviour):**

- **200 OK - Session destroyed** -> `{   "status": "success",   "message": "Logout successful" }`

## Get Dashboard Summary Counts
- **Method / URL:** `POST {{baseUrl}}/assets/getDashboardCardNums.php`

Returns total counts of students, teachers, notices, and uploaded notes (`classCount` key maps to `COUNT(*) FROM notes`).

**Auth:** Required ($_SESSION['uid'])
**Roles:** admin, teacher
**Notes:** Quirk: `classCount` actually queries `SELECT COUNT(*) FROM notes` in `assets/getDashboardCardNums.php`.


**Documented responses (expected behaviour):**

- **200 OK - Authenticated** -> `{   "status": "success",   "studentCount": 1,   "teacherCount": 1,   "noticeCount": 3,   "classCount": 1 }`
- **200 OK - Unauthenticated** -> `{   "status": "Error",   "message": "Something went wrong, user not found." }`
