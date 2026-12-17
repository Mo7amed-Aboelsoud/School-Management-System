# API Requirements - Mohamed Aboelsoud

Base URL: `{{baseUrl}}` = https://school-management-system.xo.je
Login first with `User Login` (admin@gmail.com / teacher@gmail.com / student@gmail.com / owner@gmail.com, password `123`); Postman keeps the session cookie.


## User Login (Unified Role Authentication)
- **Method / URL:** `POST {{baseUrl}}/login-backend.php`

Authenticates any system user by email and password against bcrypt hashes in the `users` table, initializes `$_SESSION['uid']`, and returns the user's role for frontend portal routing.

**Auth:** Public (Issues PHPSESSID session cookie)
**Roles:** admin, teacher, student, owner
**Notes:** Sets `Set-Cookie: PHPSESSID=...`. Save cookies (`-c cookies.txt` in cURL) to authenticate subsequent requests. Returns `role` as one of `admin`, `teacher`, `student`, or `owner`.

**Parameters (form-urlencoded):**
- `email` (e.g. `admin@gmail.com`): Registered user email address.
- `password` (e.g. `123`): Plaintext password verified via password_verify(). Default for new teachers/students is DDMMYYYY DOB.

**Documented responses (expected behaviour):**

- **200 OK - Valid credentials** -> `{   "status": "success",   "role": "admin" }`
- **200 OK - Wrong password or unregistered email** -> `{   "status": "error",   "message": "Invalid email or password!" }`
- **200 OK - Missing email or password field** -> `{   "status": "error",   "message": "Both fields are required" }`
- **200 OK - Database connection or statement failure** -> `{   "status": "error",   "message": "Database connection error" }`
- **404 Not Found - Request sent using GET method** -> `(Empty body, HTTP 404 status)`

## Publish New Notice
- **Method / URL:** `POST {{baseUrl}}/assets/createNotice.php`

Creates an institutional notice with title, optional body, importance priority (`1`, `2`, `3`), and optional file attachment up to 200 MB stored in `noticeUploads/`.

**Auth:** Required ($_SESSION['uid'])
**Roles:** admin, teacher
**Notes:** Attachment limit is `200 * 1024 * 1024` bytes (200 MB).

**Parameters (form-data):**
- `title` (text, e.g. `Annual Sports Day`): Notice headline (max 100 chars).
- `body` (text, e.g. `Events start at 9 AM.`): Notice body text (max 1000 chars).
- `disks` (text, e.g. `2`): Importance priority: `1` (Low/Green), `2` (Normal/Yellow), `3` (Urgent/Red).
- `file` (file, e.g. ``): Optional attachment (max 200 MB).

**Documented responses (expected behaviour):**

- **200 OK - Notice created** -> `success`
- **200 OK - Attachment > 200 MB** -> `File is too large, allowed limit is 200 MB`
- **200 OK - DB error** -> `Unable to create notice!`
- **200 OK - Non-POST request** -> `Invalid request!`
