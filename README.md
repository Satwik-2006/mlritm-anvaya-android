# MLRITM Anvaya Student App (Android)

Native Android application (**Kotlin + Jetpack Compose + Material 3**) connected directly to **https://anvaya.pg.mlritm.ac.in** — zero mock data, zero external servers, zero hardcoded credentials, HTTPS-only.

## Download APK
- **[Download MLRITM-Anvaya.apk (v1.0.0, 18 MB)](https://github.com/Satwik-2006/mlritm-anvaya-android/raw/main/releases/MLRITM-Anvaya.apk)**
- **Compatibility:** Android 7.0+ (`minSdk 24`, `targetSdk 35`, universal ABIs: `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`)
- **SHA-256:** `3d25adb785fd998e3275d6c138aa05ef69a96a3e875b3c15601c600d3189687b`

## Verified Live Portal Endpoints

| Screen / Feature | Live Endpoint | Auth | Notes |
| --- | --- | --- | --- |
| Sign In | `POST /index.php` (`user_id`, `password`, `login`) | No | Direct HTTPS POST with shared `CookieManager` ↔ OkHttp `CookieJar` (`PHPSESSID`), hidden-field forwarding, and WebView login fallback. |
| Forgot Password | `POST /forgot_password.php` (`user_id`) | No | Submits directly and renders the live portal response message. |
| Home Dashboard | `GET /student/dashboard.php` | Yes | Exact `.dashboard-shell` parser (Hero card, active windows, academic snapshot `.detail` items, quick access tiles, verified modules). |
| Attendance | `GET /student/attendance.php` | Yes | Overall attendance hero %, course-wise cards, All/Present/Absent filter, full history table, and clickable PDF class material links. |
| Biometric Logs | `GET /student/biometric_attendance.php` | Yes | Biometric IN/OUT duration & status logs. |
| Timetable & Calendar | `GET /student/student_timetable.php` | Yes | Day-by-day period schedule (`P1..P6` + Lunch, faculty & room), Academic Calendar, and Holidays tables. |
| Internal Marks | `GET /student/internal_marks.php` | Yes | CIE-I / CIE-II (Written /30, Quiz /5, CAT /5, Total /40) and Final Average /40. |
| Subjects | `GET /student/subjects.php` | Yes | Course codes, titles, short codes, faculty names, and regulation. |
| Campus Bulletin | `GET /student/notifications.php` | Yes | Live announcements/circulars with category chips, timestamps, and unread badges. |
| Fee Payments | `GET /student/fee_payments.php` | Yes | Opened in authenticated WebView (`Portal` tab). |
| Exam Hall Tickets | `GET /student/exam_hall_ticket.php` | Yes | Opened in authenticated WebView (`Portal` tab). |
| Campus Placements 2026 | `GET /index.php` (`.news-bar .marquee-content`) | No | Deduplicates the seamless CSS ticker loop; displays total offers, recruiters, top offer, search, and bar chart. |
| Daily Learning | `/daily_learning/{word,question,happy_habit}_of_the_day.php` | No | Interactive monthly calendar with activity dots, steps, and zoomable PACE image cards. |

### Dead Sidebar Links Handled Automatically
During live verification, four links present in the portal sidebar returned **HTTP 404** and are automatically remapped or filtered out by `DashboardParser`:
- `/student/fees.php`, `/student/fee_receipts.php` → `/student/fee_payments.php`
- `/student/hall_ticket.php` → `/student/exam_hall_ticket.php`
- `/student/results.php` → `/student/internal_marks.php`

## Security & Privacy
- `usesCleartextTraffic="false"` and strict `network_security_config.xml` (HTTPS only).
- Passwords are never saved to disk (`SharedPreferences` optionally stores User ID only).
- `allowBackup="false"` and `fullBackupContent="false"`.
- No credentials exist anywhere in the codebase or tests.

## Build & Test
```bash
gradle testDebugUnitTest assembleDebug --no-daemon
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`
