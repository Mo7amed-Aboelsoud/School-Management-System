# API Requirements - Ahmed Salama

Base URL: `{{baseUrl}}` = https://school-management-system.xo.je
Login first with `User Login` (admin@gmail.com / teacher@gmail.com / student@gmail.com / owner@gmail.com, password `123`); Postman keeps the session cookie.


## Fetch Class Timetable (Auto-Initializes 8 Slots)
- **Method / URL:** `POST {{baseUrl}}/assets/fetchTimeTable.php`

Fetches the 8-period timetable HTML rows (`table1Message` periods 1-4, `table2Message` periods 5-8) for a `class`, `section`, and `dayOfWeak` (1=Mon..6=Sat, 7=Sun). If no rows exist for that class/section, automatically inserts 8 blank slots and returns `status: "creating"`.

**Auth:** Required ($_SESSION['uid'])
**Roles:** admin, teacher
**Notes:** Note spelling of key in payload: `dayOfWeak`.

**Body (JSON):**
```json
{
  "dayOfWeak": 1,
  "class": "12c",
  "section": "A"
}
```

**Documented responses (expected behaviour):**

- **200 OK - Timetable exists (Mon-Sat)** -> `{   "status": "success",   "table1Message": "<tr class=\"tableRow\">...</tr>",   "table2Message": "<tr class=\"tableRow\">...</tr>",   "day": "working_day",   "editorName": "You",   "editingTime": "19 Jun, 2024" }`
- **200 OK - dayOfWeak == 7 (Sunday)** -> `{   "status": "success",   "table1Message": "",   "table2Message": "",   "day": "sunday",   "editorName": "You",   "editingTime": "19 Jun, 2024" }`
- **200 OK - First access for class/section (auto-created 8 slots)** -> `{   "status": "creating",   "class": "10",   "section": "B" }`
- **200 OK - Missing dayOfWeak or invalid method** -> `{   "status": "Error",   "message": "Something went wrong!" }`

## Get Logged-In Student Weekly Timetable
- **Method / URL:** `POST {{baseUrl}}/student_panel/fetchTimetable.php`

Looks up the logged-in student's `class` and `section`, then returns their full Monday–Saturday timetable grouped by weekday (`mon`..`sat`).

**Auth:** Required ($_SESSION['uid'])
**Roles:** student
**Notes:** Consumed by `student_panel/timeTable.js`.


**Documented responses (expected behaviour):**

- **200 OK - Success** -> `{   "status": "success",   "data": {     "mon": [       {"start_time": "07:00", "subject": "Hindi", "end_time": "08:00"}     ],     "tue": [],     "wed": [],     "thu": [],     "fri": [],     "sat": []   } }`
- **200 OK - Non-POST request** -> `{   "status": "error" }`
