# API Requirements - Rowaida

Base URL: `{{baseUrl}}` = https://school-management-system.xo.je
Login first with `User Login` (admin@gmail.com / teacher@gmail.com / student@gmail.com / owner@gmail.com, password `123`); Postman keeps the session cookie.


## Add Academic Subject
- **Method / URL:** `POST {{baseUrl}}/assets/addSubject.php`

Adds a subject to a class after checking for duplicate `(class, subject_name)` in `subjects`. Generates `subject_id = class + uniqid()`.

**Auth:** None enforced server-side (Intended: admin)
**Roles:** admin
**Notes:** Duplicate check is scoped per `class`.

**Body (JSON):**
```json
{
  "class": "12c",
  "subject": "Economics"
}
```

**Documented responses (expected behaviour):**

- **200 OK - Subject created** -> `success`
- **200 OK - Duplicate subject in same class** -> `This subject already exists!`
- **200 OK - Missing JSON fields** -> `Invalid request`

## List Subjects by Class
- **Method / URL:** `POST {{baseUrl}}/assets/fetchSubjects.php`

Retrieves all subjects for a specific `class` formatted as a JSON array of HTML `<tr>` strings with Edit/Delete buttons.

**Auth:** None
**Roles:** admin, teacher
**Notes:** Returns a JSON array of HTML fragments.

**Parameters (form-urlencoded):**
- `class` (e.g. `12c`): Class identifier.

**Documented responses (expected behaviour):**

- **200 OK - Subjects found** -> `[   " <tr><td class=\'num\'>1.</td><td>Hindi</td>...</tr>" ]`
- **200 OK - No subjects configured for class** -> `[   "No_Record" ]`
- **200 OK - Missing class param** -> `[   "something went wrong!" ]`
