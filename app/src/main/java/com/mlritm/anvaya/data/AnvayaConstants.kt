package com.mlritm.anvaya.data

object AnvayaConstants {
    const val BASE_URL = "https://anvaya.pg.mlritm.ac.in"
    const val HOST = "anvaya.pg.mlritm.ac.in"

    const val LOGIN_URL = "$BASE_URL/index.php"
    const val FORGOT_PASSWORD_URL = "$BASE_URL/forgot_password.php"
    const val DASHBOARD_URL = "$BASE_URL/student/dashboard.php"
    const val LOGO_URL = "$BASE_URL/assets/images/logo-MLRITM.png"

    // Verified live HTTP-200 student endpoints
    const val ATTENDANCE_URL = "$BASE_URL/student/attendance.php"
    const val BIOMETRIC_URL = "$BASE_URL/student/biometric_attendance.php"
    const val TIMETABLE_URL = "$BASE_URL/student/student_timetable.php"
    const val SUBJECTS_URL = "$BASE_URL/student/subjects.php"
    const val INTERNAL_MARKS_URL = "$BASE_URL/student/internal_marks.php"
    const val NOTIFICATIONS_URL = "$BASE_URL/student/notifications.php"
    const val PROFILE_URL = "$BASE_URL/student/profile.php"
    const val FEE_PAYMENTS_URL = "$BASE_URL/student/fee_payments.php"
    const val SEE_REGISTRATIONS_URL = "$BASE_URL/student/see_registrations.php"
    const val EXAM_HALL_TICKET_URL = "$BASE_URL/student/exam_hall_ticket.php"
    const val COURSE_REGISTRATION_URL = "$BASE_URL/student/course_registration.php"
    const val CERTIFICATES_URL = "$BASE_URL/student/certificates.php"
    const val CERTIFICATE_REQUESTS_URL = "$BASE_URL/student/certificate_requests.php"
    const val LOR_REQUEST_URL = "$BASE_URL/student/stu_lor_request.php"
    const val CIE_MCQ_URL = "$BASE_URL/student/student_cie_mcq.php"
    const val CHANGE_PASSWORD_URL = "$BASE_URL/student/change_password.php"

    // Verified public endpoints
    const val WORD_OF_DAY_URL = "$BASE_URL/daily_learning/word_of_the_day.php"
    const val QUESTION_OF_DAY_URL = "$BASE_URL/daily_learning/question_of_the_day.php"
    const val HAPPY_HABIT_URL = "$BASE_URL/daily_learning/happy_habit_of_the_day.php"

    // Paths observed in portal sidebar that currently return HTTP 404
    val DEAD_PORTAL_PATHS = setOf(
        "/student/results.php",
        "/student/fees.php",
        "/student/fee_receipts.php",
        "/student/hall_ticket.php"
    )

    const val COLLEGE_FULL_NAME = "Marri Laxman Reddy Institute of Technology and Management"
    const val COLLEGE_TOP_TITLE = "MARRI LAXMAN REDDY"
    const val COLLEGE_SUBTITLE = "INSTITUTE OF TECHNOLOGY AND MANAGEMENT"
    const val COLLEGE_ADDRESS = "Dundigal, Hyderabad, Telangana - 500043"
    const val COLLEGE_EMAIL = "info@mlritm.ac.in"
    const val EAPCET_CODE = "MLRS"

    const val SOCIAL_FACEBOOK = "https://www.facebook.com/share/1ARCKynArv/"
    const val SOCIAL_LINKEDIN = "https://www.linkedin.com/in/mlritmofficial/recent-activity/all/"
    const val SOCIAL_YOUTUBE = "https://youtube.com/@mlritm2009"
    const val SOCIAL_X = "https://x.com/MLRITMOfficial"
    const val SOCIAL_INSTAGRAM = "https://www.instagram.com/mlritmofficial"

    const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36 AnvayaApp/1.0"

    const val PREFS_NAME = "anvaya_prefs"
    const val KEY_SAVED_USER_ID = "saved_user_id"

    const val CONNECT_TIMEOUT_SECONDS = 20L
    const val READ_TIMEOUT_SECONDS = 25L
    const val WRITE_TIMEOUT_SECONDS = 20L
}
