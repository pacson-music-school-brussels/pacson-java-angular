# Database schema

Purpose: facts about every table, column, rule and relation. The reasons behind decisions are in `docs/adr/`. Booking and money flows are in `docs/business-rules.md`.

Last updated: 2026-12-28. Status: design only, no SQL yet. Diagrams are in Figma (crow's foot notation). 19 tables. `verification_code` is deferred to Phase 2 and is not part of this design.

Lines marked **[PENDING]** are proposed and not yet confirmed by the team.

## How to read this page

- `PK` = primary key, the column that identifies one row. All PK ids are `long`, NOT NULL, generated identity (the database numbers the rows 1, 2, 3...).
- `FK` = foreign key, a column that points to the PK of another table. Example: `session.room_id = 3` points to room C.
- CHECK = a rule the database tests on every insert and update. Example: `ends_at > starts_at`.
- Unique = no two rows may share the value. A partial unique only applies to rows that match a condition.
- Crow's foot: `1` exactly one, `0..1` zero or one, `0..N` zero or many, `1..N` one or many. Example: `account 1 ---- 0..N student` means every student has exactly one account, and an account has zero, one or many students.
- Two-state columns are a boolean named `active`.
- Spelling in code and data: `subject`, `enrollment`, `CANCELED`.
- Stripe ids are text (`varchar(255)`), not `long`.
- Rows with money or history are never deleted. People are anonymised (personal data replaced) instead.
- Where a rule lives: the database enforces what is invalid by definition (keys, uniqueness, single-row CHECKs, exclusion constraints). The service enforces rules that depend on settings, time or other rows (notice periods, refund windows, unlock). Rules that two requests could break at the same moment also need a lock or a unique constraint.
- In this page, N = `themes_per_subject` and M = `lessons_per_theme` (both in `school_setting`, 4 and 4 for now).

## The layers

| Layer             | Tables                                                                             | Meaning                                    |
| ----------------- | ---------------------------------------------------------------------------------- | ------------------------------------------ |
| People and config | account, student, teacher, school_setting, audit_log                               | Who uses the app, global settings, history |
| Catalogue         | subject, theme, teacher_subject, room                                              | What the school offers. No dates           |
| Calendar          | weekly_availability, time_off, theme_run, session, enrollment, consultation_review | Who is where, and when                     |
| Money             | payment, refund, voucher, stripe_event                                             | Who paid for what                          |

## Timestamp policy

| Columns                                        | Tables                                                                                                   |
| ---------------------------------------------- | -------------------------------------------------------------------------------------------------------- |
| created_at + updated_at                        | account, student, weekly_availability, session, theme_run                                                |
| created_at only                                | time_off, enrollment, payment (plus `paid_at`), refund, voucher (plus `expires_at`), consultation_review |
| none (admin-only edits, recorded in audit_log) | teacher, teacher_subject, subject, theme, room                                                           |
| special                                        | school_setting (`updated_at`), audit_log (`created_at`), stripe_event (`processed_at`)                   |

Rule: a row gets `updated_at` if a customer or teacher can edit it, or if its status changes and no dedicated timestamp records the change. Rows changed only by the system keep `created_at` plus their own time columns. If only the admin edits a row, `audit_log` records the change.

## People and config

### account

- PK id (long, NOT NULL)
- email (varchar(254), NOT NULL)
- email_verified_at (TIMESTAMPTZ, nullable, set when verified)
- password_hash (varchar(100), nullable)
- first_name (varchar(100), NOT NULL)
- last_name (varchar(100), NOT NULL)
- telephone (varchar(30), nullable)
- photo_url (varchar(500), nullable)
- role (varchar(20), NOT NULL, STUDENT/TEACHER/ADMIN)
- active (boolean, NOT NULL, default true)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)
- last_login_at (TIMESTAMPTZ, nullable)
- anonymized_at (TIMESTAMPTZ, nullable)
- privacy_policy_accepted_at (TIMESTAMPTZ, nullable)
- privacy_policy_version (varchar(30), nullable)

RULES

- Unique on `lower(email)`: Anna@x.be and anna@x.be are the same address. Alternative without a special index: the service lowercases the email before saving and a plain unique does the rest **[PENDING]**.
- CHECK role in (STUDENT, TEACHER, ADMIN). There is no SYSTEM account: jobs and seeds use a null actor.
- Registration always creates a STUDENT. The role is never read from the request. TEACHER accounts are created by the admin, and the first ADMIN by the seeder.
- CHECK `role <> 'STUDENT' OR (privacy_policy_accepted_at IS NOT NULL AND privacy_policy_version IS NOT NULL)`. Teachers and admins accept the policy at first login. The service blocks them until they do.
- CHECK `anonymized_at IS NOT NULL OR telephone IS NOT NULL`. Telephone is required for every account, except an anonymised one.
- Login is email + password. Only a BCrypt hash is stored in `password_hash` (60 characters, the column has room for more). The plain password is never stored or logged.
- `password_hash` is NULL for a teacher created by the admin until a password is set, and NULL after anonymisation. A NULL hash cannot log in.
- Password length is 8 to 72 characters, checked in the service on the plain password (BCrypt reads only the first 72 bytes) **[PENDING]**.
- The token after login is a JWT, valid 14 days, not stored in the database **[PENDING]**.
- `photo_url` is the user's profile picture, shown in the app like on social networks. The database stores only the link or path, never the image.
- Where the image file lives (a folder in a Docker volume, or cloud storage) is **[PENDING]** until the team decides on deployment.
- Photos are not shown on session participant lists. Children have no photo.
- Anonymising sets `photo_url` to NULL and deletes the file.
- The first ADMIN is created by a Java seeder at startup from `ADMIN_EMAIL` and `ADMIN_PHONE`, only if no admin exists. How the first admin gets a password is OPEN.
- Can a STUDENT log in before the email is verified? OPEN. Phase 1: `email_verified_at` stays NULL and login does not check it **[PENDING]**.
- Anonymising: names replaced, telephone null, `password_hash` null, email replaced by a unique placeholder, `anonymized_at` set. The row is never deleted.
- Example: Anna (account 1, STUDENT), Marc (account 2, STUDENT), Eva (account 3, TEACHER), Steffi (account 4, ADMIN).

### student

- PK id (long, NOT NULL)
- FK account_id (long, NOT NULL)
- first_name (varchar(100), NOT NULL)
- last_name (varchar(100), NOT NULL)
- student_type (varchar(20), NOT NULL, ADULT/CHILD)
- active (boolean, NOT NULL, default true)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)
- anonymized_at (TIMESTAMPTZ, nullable)

RELATION

- `account 1 ---- 0..N student`. Every student belongs to exactly one account, the parent's or the adult's own. A child has no account of its own and never logs in.

RULES

- CHECK student_type in (ADULT, CHILD).
- Unique (account_id) WHERE student_type = 'ADULT'. It has no `active` condition, so an inactive ADULT still blocks a second one. Example: Anna has student 1 (ADULT, inactive). She cannot add student 7 (ADULT). She reactivates student 1.
- Index (account_id).
- Service: the account must have role STUDENT and be active.
- The ADULT row is created automatically with the STUDENT account, in the same transaction. A parent who does not attend still gets one.
- The public "add student" endpoint creates a CHILD only, with `firstName` and `lastName`. The type is never sent by the client.
- The account id comes from the logged-in user (a temporary header until Phase 2), never from the request body.
- Names are always filled. For an ADULT they are copied from the account, and `syncAdultNames` updates them in the same transaction as an account name change. The database cannot check that they stay equal. A CHILD has its own names.
- Deactivating a student goes through enrollment: cancel the future enrollments, refund where eligible, then set `active = false`, all in one transaction. Other children are not touched.
- An inactive student can only be reactivated, never replaced.
- A CHILD never becomes an ADULT. Example: Lea (CHILD, on Marc's account 2) turns 18. Marc sets her inactive. She registers her own account 5, which creates her own ADULT row (student 9).
- No date of birth and no age group are stored.
- No cascading delete. Students are anonymised (`anonymized_at`).
- Example: student 1 = Anna (account 1, ADULT). Student 2 = Lea (account 2, CHILD). Marc attends nothing, but his account holds an ADULT row too.

### teacher

- PK id (long, NOT NULL)
- FK account_id (long, NOT NULL, unique)
- bio (text, nullable)
- profile_consent_at (TIMESTAMPTZ, nullable)
- active (boolean, NOT NULL, default true)

RELATION

- `account 1 ---- 0..1 teacher`. A teacher's name, email, phone and photo are on the account.

RULES

- Unique (account_id) already gives its index.
- Created and edited by the admin only. Changes go to audit_log (TEACHER_CREATED, TEACHER_UPDATED, TEACHER_DISABLED).
- Service: the linked account must have `role = TEACHER`.
- Service: a teacher cannot be disabled while they are the last primary of an active subject.
- `profile_consent_at` is the consent for showing the bio and the account photo publicly.
- Example: Eva (account 3) is teacher 1.

### school_setting

- PK id (long, NOT NULL)
- setting_key (varchar(100), NOT NULL, unique)
- setting_value (int, NOT NULL, >= 0)
- description (text, nullable)
- updated_at (TIMESTAMPTZ, NOT NULL)
- FK updated_by_account_id (long, nullable, null = seeded or system job)

RULES

- Unique (setting_key).
- Values are whole numbers: minutes, hours, days, months, counts, and prices in cents. Range checks (for example `slot_step_minutes > 0`) are in the service.
- A Java startup seeder inserts the keys that are missing. It never overwrites an existing value. An unknown or missing key stops the application at startup.
- Keys: slot_step_minutes, booking_min_notice_hours, hold_minutes, consultation_duration_minutes, group_duration_minutes, cancel_hours_consultation, theme_refund_days_before_first_lesson, voucher_validity_months, consultation_price_cents, theme_price_cents, theme_bundle_price_cents, themes_per_subject, lessons_per_theme.
- Seeded values: slot_step_minutes = 15, consultation_duration_minutes = 60, group_duration_minutes = 90, theme_price_cents = 18500, theme_bundle_price_cents = 65500, themes_per_subject = 4, lessons_per_theme = 4, booking_min_notice_hours = 48, cancel_hours_consultation = 48, theme_refund_days_before_first_lesson = 7, hold_minutes = about 15. consultation_price_cents and voucher_validity_months: UNKNOWN.
- `themes_per_subject` (N) and `lessons_per_theme` (M) must be >= 1 (checked in the service).
- A new value of N or M applies only to subjects and runs created afterwards. Existing subjects, themes, runs and sessions keep the count they were created with. Example: Steffi sets `lessons_per_theme` = 5. Piano run 14 (created with 4 lessons) stays at 4. A run created tomorrow gets 5 sessions.
- `theme_bundle_price_cents` is the price of a bundle (N different themes). It is not recalculated when `themes_per_subject` changes: the admin changes both together (two audit_log rows, SETTING_CHANGE and PRICE_CHANGE).
- Every change writes an audit_log row (PRICE_CHANGE for prices, SETTING_CHANGE for the rest).
- Prices are settings, not columns on subject or theme. Every payment keeps the amounts actually charged.

### audit_log

- PK id (long, NOT NULL)
- FK actor_account_id (long, nullable, null = system job)
- action (varchar(50), NOT NULL)
- entity_type (varchar(50), NOT NULL)
- entity_id (long, NOT NULL)
- details (varchar(500), nullable, for example "theme_price_cents 18500 -> 19000", never medical) **[PENDING]**
- reason (varchar(500), nullable, never medical)
- created_at (TIMESTAMPTZ, NOT NULL)

RULES

- Insert only: no update, no delete.
- Index (entity_type, entity_id): "what happened to this booking or this refund".
- Written for every admin override, every setting or price change, every refund or voucher created by an admin, and every admin edit of subject, theme, teacher, teacher_subject (including PRIMARY_CHANGE), room and theme_run (create, cancel, confirmation by exception).
- This table is the only history of "who did it". Other tables do not store the actor.
- Actions: BOOKING_OVERRIDE, PRICE_CHANGE, SETTING_CHANGE, PRIMARY_CHANGE, SUBJECT_UPDATE, THEME_UPDATE, TEACHER_CREATED, TEACHER_UPDATED, TEACHER_DISABLED, ROOM_UPDATE, RUN_CANCELED, RUN_CONFIRMED_OVERRIDE, REFUND_CREATED, VOUCHER_CREATED. TIME_OFF_DELETED is optional **[PENDING]**.
- Example: Steffi (account 4) refunds Anna's late theme as a voucher: one row, action BOOKING_OVERRIDE, entity_type REFUND, entity_id = the refund id, actor 4.

## Catalogue

### room

- PK id (long, NOT NULL)
- name (varchar(50), NOT NULL, unique; A, B, C for now)
- priority (int, NOT NULL, unique; A=1, B=2, C=3)
- active (boolean, NOT NULL, default true)

RELATION

- `room 0..1 ---- 0..N subject`. A subject may require one room. A room may be required by many subjects, or by none.
- `room 1 ---- 0..N session`. Every session takes place in exactly one room.

RULES

- Unique (name). Unique (priority).
- Free rooms are tried in priority order. Inactive rooms are skipped.
- If a subject has no required room, `RoomAssignmentPolicy` tries the active rooms in priority order. Example: Piano on Tuesday 18:00 with room A busy gets room B (priority 2).
- Adding room D = one new row with priority 4. No code change.
- No capacity column for now. The maximum size of a run is `theme_run.max_students`.
- Rooms A, B and C are inserted by a Java startup seeder, like the settings **[PENDING]**.
- Service: a room cannot be deactivated while it has future sessions that are not CANCELED **[PENDING]**.
- Example: room 1 = A, room 2 = B, room 3 = C.

### subject

- PK id (long, NOT NULL)
- name (varchar(100), NOT NULL, unique)
- description (text, nullable)
- FK required_room_id (long, nullable, null = any room by priority)
- active (boolean, NOT NULL, default true)

RELATION

- `room 0..1 ---- 0..N subject`. A subject requires one room or none (any room).
- `subject 1 ---- 1..N theme`. N = `themes_per_subject` (4 for now), checked in the service.
- `subject 1 ---- 1..N teacher_subject`. At least one teacher, exactly one of them PRIMARY (checked in the service).
- `subject 1 ---- 0..N session`. Every session belongs to one subject.

RULES

- Unique (name).
- A subject is created complete: its N themes (`themes_per_subject`) and its PRIMARY teacher are saved in the same transaction. There are no draft subjects without a teacher.
- A subject is never deleted. Sessions, enrollments and payments refer to it through `session.subject_id`, and the database refuses to delete a subject that has sessions. To hide a subject from booking, the admin sets `active = false`.
- Service: an ACTIVE subject must have exactly one PRIMARY teacher in teacher_subject.
- Service: a subject cannot be deactivated while it has future sessions that are not CANCELED. The admin cancels the runs first **[PENDING]**.
- Service: if `required_room_id` is set, every session of the subject uses that room.
- `RoomAssignmentPolicy` reads this column. If the required room is busy or inactive, the booking fails. There is no fallback to another room. The policy never contains subject names such as "Drums".
- Index (required_room_id).
- Example: Drums = room 3 (C). Production = room 1 (A). Piano = null (any room).
- Rooms for the current subjects: C only for Drums, Vocals, Violin and Electric guitar. A only for Production. All others use A, then B, then C.

### theme

- PK id (long, NOT NULL)
- FK subject_id (long, NOT NULL)
- position (int, NOT NULL, >= 1)
- name (varchar(100), NOT NULL)
- description (text, nullable)
- active (boolean, NOT NULL, default true)

RELATION

- `subject 1 ---- 1..N theme`. Every theme belongs to one subject. N = `themes_per_subject`.
- `theme 1 ---- 0..N theme_run`. A theme has many editions over time.

RULES

- Unique (subject_id, position). CHECK position >= 1. The unique also serves as the index on `subject_id`.
- "Exactly `themes_per_subject` themes per subject, with positions 1 to N" is checked in the service when the subject is created. The upper limit is not a database CHECK, because N is a setting.
- A theme belongs to the subject, not to a teacher. A new primary teacher teaches the existing themes.
- Admin edits write audit_log (THEME_UPDATE).
- Example: Piano (subject 1) has themes 1 to 4. Theme 2 has a run in January (run 14) and again in May (run 22).

### teacher_subject

- PK id (long, NOT NULL)
- FK teacher_id (long, NOT NULL)
- FK subject_id (long, NOT NULL)
- role (varchar(10), NOT NULL, PRIMARY/BACKUP)
- teacher_video_url (varchar(500), nullable)

RELATION

- `teacher 1 ---- 0..N teacher_subject`. A teacher can teach many subjects.
- `subject 1 ---- 1..N teacher_subject`. A subject has one primary and any number of backups.

RULES

- Unique (teacher_id, subject_id): a teacher has one role per subject.
- CHECK role in (PRIMARY, BACKUP).
- Partial unique (subject_id) WHERE role = 'PRIMARY': at most one primary per subject. It cannot force "at least one", because an empty subject has no rows to check. The service rejects removing or demoting the last primary of an active subject, and the admin screen flags any subject without one.
- CHECK `role <> 'PRIMARY' OR teacher_video_url IS NOT NULL`: a primary always has a video. A backup's video is optional but recommended, so promotion is instant.
- A teacher can be PRIMARY of several subjects, each with its own video, and BACKUP of others.
- Index (subject_id), which serves both primaries and backups. (teacher_id) is the first column of the unique.
- Changing the primary is one transaction, in this order: set the new teacher's video, demote the old primary to BACKUP, then promote the new one. Demote first, because only one primary may exist.
- The primary is read at booking time and stored in `session.teacher_id`. Sessions already booked with the old primary keep that teacher.
- The check that a session's teacher teaches its subject is done in the service, not by a composite foreign key.
- The booking page shows only subjects that are active and have an active primary with a video. The admin screen flags: an active subject without a primary, a primary whose account is inactive, a primary without a video.
- Admin edits write audit_log (including PRIMARY_CHANGE).
- Example: Piano has Eva (PRIMARY, with video) and Louis (BACKUP). Louis is also PRIMARY of Drums, with his own video.

## Calendar

### weekly_availability

- PK id (long, NOT NULL)
- FK teacher_id (long, NOT NULL)
- day_of_week (int, NOT NULL, 1-7, ISO: Monday = 1)
- start_time (TIME, NOT NULL, Brussels local time)
- end_time (TIME, NOT NULL)
- valid_from (DATE, NOT NULL)
- valid_until (DATE, nullable, null = no end)
- active (boolean, NOT NULL, default true)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RELATION

- `teacher 1 ---- 0..N weekly_availability`. A teacher has many windows.

RULES

- CHECK day_of_week between 1 and 7. CHECK end_time > start_time. CHECK valid_until >= valid_from when set.
- Two windows of the same teacher must not overlap (same weekday, overlapping times, overlapping valid periods). Checked in the service for now. An exclusion constraint may follow.
- Several windows per day are fine (Saturday 09:00-12:00 and 14:00-18:00).
- A one-off opening has valid_from = valid_until.
- Plain TIME in Brussels time, so "Tuesday 14:00" stays 14:00 when the clocks change.
- To change a schedule, close the old window with `valid_until` and add a new one. `active = false` hides a window without deleting it.
- Free slots are calculated, never stored: windows valid on that date, minus time_off, minus sessions, cut on `slot_step_minutes` (school_setting). The length comes from school_setting.
- A window has no type and belongs to the teacher, not to a subject.
- Teachers edit their own windows. The admin is notified.
- Index (teacher_id, day_of_week).
- Example: Eva (teacher 1) is available every Tuesday 14:00-18:00 from 2027-01-05, with no end date.

### time_off

- PK id (long, NOT NULL)
- FK teacher_id (long, NOT NULL)
- starts_at (TIMESTAMPTZ, NOT NULL)
- ends_at (TIMESTAMPTZ, NOT NULL)
- note (varchar(500), nullable, non-medical only)
- created_at (TIMESTAMPTZ, NOT NULL)

RELATION

- `teacher 1 ---- 0..N time_off`.

RULES

- CHECK ends_at > starts_at.
- The note is visible to the admin and the teacher, never to students. The screen shows a placeholder saying so. There is no reason field (GDPR).
- Hard delete is allowed (no financial value). There is no edit: a change is a delete and a new row.
- The database does not block a time off that overlaps booked sessions. The service finds the clashing sessions and notifies the admin and the backup teachers of the subjects where this teacher is primary. The admin override flow handles the students.
- A time off removes the overlapping time from free slots immediately.
- Index (teacher_id, starts_at).
- Example: Eva blocks 2027-02-02 14:00-18:00 (a Tuesday) for a day off.

### theme_run

- PK id (long, NOT NULL)
- FK theme_id (long, NOT NULL)
- min_students (int, NOT NULL, default 10, flexible)
- max_students (int, nullable)
- status (varchar(20), NOT NULL, OPEN/CONFIRMED/RUNNING/COMPLETED/CANCELED)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RELATION

- `theme 1 ---- 0..N theme_run`. A run is one edition of a theme.
- `theme_run 0..1 ---- 1..N session`. M = `lessons_per_theme` (4 for now) GROUP_LESSON sessions, one per lesson number. A first consultation has no run.

RULES

- CHECK min_students >= 1. CHECK max_students >= min_students when set.
- `max_students` is nullable: NULL means no limit, and the capacity check is skipped. There is no room capacity column, so the admin is responsible for setting a number that fits the room.
- A run has no dates. Its dates are its M sessions (`lessons_per_theme`).
- Status flow: OPEN, then CONFIRMED, then RUNNING, then COMPLETED. CANCELED is possible from OPEN or CONFIRMED.
- CONFIRMED is set automatically when the number of BOOKED enrollments on lesson 1 reaches `min_students`. The count ignores PENDING_PAYMENT holds. The service does this right after confirming a booking, inside the same transaction and under the lock on the `theme_run` row.
- The admin can also set CONFIRMED by hand when a run goes ahead with fewer students, as an exception. This writes audit_log (RUN_CONFIRMED_OVERRIDE).
- RUNNING is set when lesson 1 starts, and COMPLETED after the last lesson (lesson M) ends, by a job.
- A CONFIRMED run stays CONFIRMED when students cancel and the count falls below `min_students`. The service then notifies the admin once, when the count crosses below `min_students`, and the admin decides: let the run go on, or cancel it. The channel (an email, or a flag on the admin screen) is **[PENDING]**.
- An OPEN run that has not reached `min_students` by the deadline is the admin's decision: cancel it, or confirm it by exception.
- The status does not decide refunds. Refunds use the number of days in `school_setting`.
- Cancelling a run: the service sets its sessions and enrollments to CANCELED and refunds every payment in full (reason RUN_CANCELED), even after the 7-day deadline. Writes audit_log (RUN_CANCELED).
- Index (theme_id, status).
- Example: run 14 = Piano theme 2, min 10, max 12. Nine students are BOOKED, and Anna's payment is confirmed by Stripe: that is the 10th BOOKED row on lesson 1, so the run becomes CONFIRMED.

### session

- PK id (long, NOT NULL)
- FK teacher_id (long, NOT NULL)
- FK subject_id (long, NOT NULL)
- FK room_id (long, NOT NULL)
- FK theme_run_id (long, nullable)
- lesson_number (int, nullable, >= 1, NULL for a first consultation)
- session_type (varchar(20), NOT NULL, GROUP_LESSON/FIRST_CONSULTATION)
- starts_at (TIMESTAMPTZ, NOT NULL)
- ends_at (TIMESTAMPTZ, NOT NULL)
- status (varchar(20), NOT NULL, SCHEDULED/COMPLETED/CANCELED)
- created_at (TIMESTAMPTZ, NOT NULL)
- updated_at (TIMESTAMPTZ, NOT NULL)

RELATION

- `teacher 1 ---- 0..N session`, `subject 1 ---- 0..N session`, `room 1 ---- 0..N session`.
- `theme_run 0..1 ---- 1..N session`. M = `lessons_per_theme`. A first consultation has no run.
- `session 1 ---- 0..N enrollment`. A first consultation has one seat, a group lesson has many.

RULES

- Unique (theme_run_id, lesson_number). Rows with NULL never clash, so first consultations are free.
- CHECK ends_at > starts_at. CHECK lesson_number >= 1 when set. The upper limit is not a database CHECK, because M is a setting.
- CHECK session_type in (GROUP_LESSON, FIRST_CONSULTATION). CHECK status in (SCHEDULED, COMPLETED, CANCELED).
- CHECK GROUP_LESSON requires theme_run_id and lesson_number NOT NULL. FIRST_CONSULTATION requires both NULL.
- Exclusion constraints (extension `btree_gist`, created by hand once), ignoring rows with status CANCELED (`WHERE status <> 'CANCELED'`): teacher_id + tstzrange(starts_at, ends_at), and room_id + tstzrange(starts_at, ends_at). They make a double booking of a teacher or a room impossible.
- Indexes: (teacher_id, starts_at), (subject_id). The unique already serves lookups by theme_run_id. Room and teacher ranges are covered by the exclusion constraints.
- Service: the teacher must teach the subject (`existsByTeacherIdAndSubjectId` on teacher_subject).
- Service: a GROUP_LESSON's subject = the subject of the run's theme, and its teacher = the subject's PRIMARY at creation. A run has exactly `lessons_per_theme` lessons, numbered 1 to M, in date order.
- Service: a FIRST_CONSULTATION is created at booking, inside the booking transaction, with the subject's PRIMARY and `consultation_duration_minutes`. It has one seat: at most one non-CANCELED enrollment. If the booking is canceled or the hold expires, the session is set to CANCELED and the slot is free again.
- Service: room = `subject.required_room_id` if set, otherwise the first free ACTIVE room by `room.priority`.
- Service: the duration is read from school_setting when the session is created (`group_duration_minutes` or `consultation_duration_minutes`) and stored in `ends_at`.
- Service: a replacement teacher must be a BACKUP of that subject and free at that time. Without a backup, the admin moves the dates and the students stay. For a first consultation the session is CANCELED instead, the student is refunded (TEACHER_SICK) and can rebook.
- Service: slots earlier than `booking_min_notice_hours` are not offered.
- A job sets a session to COMPLETED after `ends_at`.
- Moving a lesson changes the dates only. Cancelling sets CANCELED. A single group lesson is never canceled alone, only the whole run.
- Example: session 51 = Piano lesson 1 of run 14, Wednesday 2027-01-20 18:00-19:30, teacher Eva, room A. Session 80 = first consultation in Drums, 60 minutes, room C, theme_run_id and lesson_number both NULL.

### enrollment

- PK id (long, NOT NULL)
- FK session_id (long, NOT NULL)
- FK student_id (long, NOT NULL)
- FK payment_id (long, nullable)
- status (varchar(20), NOT NULL, PENDING_PAYMENT/BOOKED/CANCELED)
- hold_expires_at (TIMESTAMPTZ, nullable)
- canceled_at (TIMESTAMPTZ, nullable)
- created_at (TIMESTAMPTZ, NOT NULL)

RELATION

- `session 1 ---- 0..N enrollment`, `student 1 ---- 0..N enrollment`.
- `payment 0..1 ---- 0..N enrollment`. A first consultation has one row, a theme M rows (`lessons_per_theme`, 4 now), a bundle N x M rows (16 now), all on the same payment. Admin bookings and bookings before Phase 3 have no payment.
- `enrollment 1 ---- 0..1 consultation_review`.

RULES

- Partial unique (session_id, student_id) WHERE status in (PENDING_PAYMENT, BOOKED). It also blocks Anna buying run 14 twice.
- CHECK hold_expires_at NOT NULL when status = PENDING_PAYMENT. CHECK canceled_at NOT NULL when status = CANCELED.
- CHECK payment_id NOT NULL when status = PENDING_PAYMENT.
- Besides the admin, nothing is booked without payment. `payment_id` is NULL only for admin bookings and for bookings created before payments exist (Phase 3).
- One row per student per session: 1 for a first consultation, M for a theme, N x M for a bundle (4 and 16 now). The rows of one payment are created, confirmed and canceled in one transaction.
- No student can have two non-CANCELED enrollments on overlapping sessions. The check is per student, not per account: a parent can have a lesson while a child has another. The calendar hides busy times for the chosen student. The booking repeats the check under a lock on the student row.
- A deactivated student cannot be booked.
- Refund is all or nothing: cancelling a booking cancels all rows with the same `payment_id` and refunds the payment. Cancelling an enrollment with no payment creates no refund. Partial refunds exist only as an admin override, as a voucher, with an audit_log row.
- Refund eligibility: theme or bundle, until `theme_refund_days_before_first_lesson` days before the earliest lesson of the payment. First consultation, until `cancel_hours_consultation` hours before it. A run canceled by the school is always refunded in full.
- A theme's share (only needed for admin overrides) = (`amount_cents` + `voucher_discount_cents`) / number of themes in the payment. The remainder goes to the highest `theme_run_id`. It is never stored.
- Capacity (`max_students`) = rows on lesson 1 of the run in PENDING_PAYMENT or BOOKED, counted under a lock on the `theme_run` row, so two students cannot take the last seat together. A run without `max_students` has no limit.
- CANCELED covers student cancellation, expired holds and cancelled runs. The refund row gives the reason.
- Unlock = a consultation_review exists for this student and subject (enrollment, then `session.subject_id`).
- Indexes: (session_id), (student_id), (payment_id), and partial (hold_expires_at) WHERE status = PENDING_PAYMENT, for the cleanup job. PostgreSQL does not index foreign keys by itself.
- Example: Anna's theme = enrollments 60 to 63 (sessions 1 to 4 of run 14, payment 101, BOOKED). Marc's bundle for Lea = 16 rows on payment 102.

### consultation_review

- PK id (long, NOT NULL)
- FK enrollment_id (long, NOT NULL, unique)
- FK teacher_id (long, NOT NULL, the author)
- review_text (text, NOT NULL)
- created_at (TIMESTAMPTZ, NOT NULL)

RELATION

- `enrollment 1 ---- 0..1 consultation_review`, `teacher 1 ---- 0..N consultation_review`.

RULES

- Unique (enrollment_id): one review per consultation.
- Service: the enrollment is not CANCELED, its session is FIRST_CONSULTATION and COMPLETED, and `teacher_id` = `session.teacher_id`.
- `teacher_id` always equals `session.teacher_id`. It is kept so that "my reviews" is a one-table query.
- A review is never edited. A correction is an admin override with an audit_log row.
- Unlock = a review exists for this student and subject (via enrollment, then `session.subject_id`).
- Whether the student or the parent can read the review text is OPEN (open-questions.md).
- Deleted on erasure. The enrollment row stays and is anonymised through the student.
- Index (teacher_id).
- Example: Anna's first consultation in Piano is enrollment 12 on session 30. Eva writes review 1 for enrollment 12. Anna can now buy Piano themes.

## Money

These four tables are created in Phase 3 (Stripe). Until then, `enrollment.payment_id` stays NULL.

### payment

- PK id (long, NOT NULL)
- FK payer_account_id (long, NOT NULL, the parent or the adult who pays)
- FK voucher_id (long, nullable, the voucher used)
- payment_type (varchar(30), NOT NULL, CONSULTATION/THEME/THEME_BUNDLE)
- amount_cents (int, NOT NULL, >= 0, what Stripe charges)
- voucher_discount_cents (int, NOT NULL, default 0, >= 0)
- currency (varchar(3), NOT NULL, default 'EUR') **[PENDING]**
- status (varchar(30), NOT NULL, PENDING/PAID/FAILED/EXPIRED/PARTIALLY_REFUNDED/REFUNDED)
- stripe_checkout_session_id (varchar(255), nullable, unique)
- stripe_payment_intent_id (varchar(255), nullable, unique)
- created_at (TIMESTAMPTZ, NOT NULL)
- paid_at (TIMESTAMPTZ, nullable)

RELATION

- `account 1 ---- 0..N payment`. The payer is the account, not the student. Marc pays for Lea.
- `voucher 0..1 ---- 0..N payment`. A payment uses at most one voucher.
- `payment 0..1 ---- 0..N enrollment`. A payment buys at least one enrollment row: 1 for a first consultation, M for a theme, N x M for a bundle (4 and 16 now).
- `payment 1 ---- 0..N refund`.

RULES

- Unique (stripe_checkout_session_id). Unique (stripe_payment_intent_id). Stripe ids are text, not `long`.
- CHECK payment_type in (CONSULTATION, THEME, THEME_BUNDLE). A THEME payment covers 1 theme, a THEME_BUNDLE covers N different themes (`themes_per_subject`, service check).
- CHECK status in (PENDING, PAID, FAILED, EXPIRED, PARTIALLY_REFUNDED, REFUNDED).
- CHECK status in (PAID, PARTIALLY_REFUNDED, REFUNDED) requires paid_at NOT NULL.
- CHECK `voucher_id IS NULL` if and only if `voucher_discount_cents = 0`.
- CHECK amount_cents = 0 requires voucher_id NOT NULL.
- Discount = the smaller of the voucher's remaining amount and the total due. Stripe's minimum charge in EUR is 0.50: if the card part would be 1 to 49 cents, the service lowers the discount so the card pays at least 50 cents **[PENDING]**. Example: total 18500, voucher 18480 would leave 20 cents. The discount becomes 18000, the card pays 500, and 480 stays on the voucher. If the card part is 0, Stripe is skipped and the payment is PAID in the same transaction.
- Created PENDING in the same transaction as the enrollments (PENDING_PAYMENT, hold). When the hold passes (`hold_minutes`), a job sets the payment EXPIRED and the enrollments CANCELED, and restores `voucher.remaining_amount_cents`. The same happens on FAILED.
- Only the Stripe webhook sets PAID. The success page never does.
- PARTIALLY_REFUNDED and REFUNDED come from the sum of SUCCEEDED refunds only. PARTIALLY_REFUNDED can only happen after an admin override.
- Nothing outside the payment package calls Stripe.
- Indexes: (payer_account_id), (voucher_id), (status, created_at) for the cleanup job.
- Example: payment 101 = Anna, THEME, 18500, PAID. Payment 102 = Marc, THEME_BUNDLE, 65500, PAID, for Lea.

### refund

- PK id (long, NOT NULL)
- FK payment_id (long, NOT NULL)
- refund_method (varchar(20), NOT NULL, STRIPE/VOUCHER)
- amount_cents (int, NOT NULL, > 0)
- reason (varchar(30), NOT NULL, CUSTOMER_CANCEL/TEACHER_SICK/RUN_CANCELED/PAYMENT_AFTER_EXPIRY/ADMIN_OVERRIDE)
- status (varchar(20), NOT NULL, SUCCEEDED/PENDING/FAILED)
- stripe_refund_id (varchar(255), nullable, unique)
- FK issued_voucher_id (long, nullable, unique, the voucher created by this refund)
- created_at (TIMESTAMPTZ, NOT NULL)

RELATION

- `payment 1 ---- 0..N refund`.
- `refund 0..1 ---- 0..1 voucher`. A refund in voucher form issues one voucher.

RULES

- CHECK refund_method in (STRIPE, VOUCHER). CHECK STRIPE requires issued_voucher_id NULL. VOUCHER requires issued_voucher_id NOT NULL and stripe_refund_id NULL.
- Refunds are all or nothing. A normal refund covers the whole payment: all its enrollments are CANCELED in the same transaction. The card part (`amount_cents`) goes back through Stripe, or as a voucher if the admin setting says so. The voucher part (`voucher_discount_cents`) always comes back as a new voucher. So one cancellation can create two refund rows. Example: payment 18500 with voucher discount 16375 and card 2125 gives a STRIPE refund of 2125 and a VOUCHER refund of 16375.
- Which form is the default for the card part, card or voucher, is OPEN (open-questions.md).
- Partial refunds exist only as an admin override: any amount, always as a VOUCHER, reason ADMIN_OVERRIDE, no enrollment is canceled by it.
- Service: the sum of SUCCEEDED and PENDING refunds per payment <= `amount_cents` + `voucher_discount_cents`.
- Service: the sum of STRIPE refunds per payment <= `amount_cents`. The part paid with a voucher can only come back as a new voucher.
- Voucher refunds are SUCCEEDED immediately.
- An admin-created refund writes an audit_log row (REFUND_CREATED or BOOKING_OVERRIDE, entity REFUND, refund id). That row is the history. The refund table stores no actor.
- Refund eligibility is decided by the policies, not by this table: theme or bundle until `theme_refund_days_before_first_lesson` days before the earliest lesson, first consultation until `cancel_hours_consultation` hours before. A run canceled by the school is always refunded in full.
- Index (payment_id).
- Example: Steffi refunds Anna's late theme: refund 5 (18500, VOUCHER, ADMIN_OVERRIDE, SUCCEEDED), a voucher issued by it, and an audit row with actor Steffi.

### voucher

- PK id (long, NOT NULL)
- code (varchar(30), NOT NULL, unique)
- FK account_id (long, nullable, null = usable by anyone)
- initial_amount_cents (int, NOT NULL, > 0)
- remaining_amount_cents (int, NOT NULL, >= 0)
- status (varchar(20), NOT NULL, ACTIVE/USED/EXPIRED/CANCELED)
- expires_at (TIMESTAMPTZ, NOT NULL)
- created_at (TIMESTAMPTZ, NOT NULL)

RELATION

- `account 0..1 ---- 0..N voucher`. The owner, or nobody.
- `voucher 0..1 ---- 0..N payment`. A voucher can be used in several payments until its remaining amount is 0.

RULES

- Unique (code). CHECK remaining_amount_cents <= initial_amount_cents. CHECK status in (ACTIVE, USED, EXPIRED, CANCELED).
- A voucher is created by a refund in voucher form (owner = the payer account, expiry from `voucher_validity_months`), or by the admin (goodwill or gift, optional owner, audit_log VOUCHER_CREATED). Students cannot create vouchers.
- One voucher per payment. The rest is paid by card.
- The remaining amount is deducted at checkout, under a pessimistic lock on the voucher row (no double spend), and restored if the payment expires or fails.
- USED when remaining = 0. EXPIRED is set by a daily job.
- A voucher with an owner can only be used when `payment.payer_account_id` = `voucher.account_id`. A voucher without an owner needs its code.
- GDPR: when an account is anonymised, the admin refunds the remaining credit manually (audit_log, ADMIN_OVERRIDE), then the voucher is set CANCELED **[PENDING]**.
- Index (account_id).
- Examples (theme at 18500): voucher 16375 gives discount 16375, card 2125, remaining 0, USED. Voucher 20000 gives discount 18500, card 0, remaining 1500, ACTIVE. Voucher 18480 gives discount 18000, card 500, remaining 480, ACTIVE.

### stripe_event

- PK id (long, NOT NULL)
- stripe_event_id (varchar(255), NOT NULL, unique)
- event_type (varchar(100), NOT NULL)
- processed_at (TIMESTAMPTZ, NOT NULL)

RELATION

- No relations: a standalone log of the webhook messages already handled.

RULES

- Unique (stripe_event_id).
- The row is inserted first, in the same transaction as the booking confirmation. A duplicate delivery hits the unique key and is skipped, so the handler is safe to run twice. Stripe retries failed deliveries for up to three days.
- Which event types the app handles, and what changes in our database for each, is OPEN (open-questions.md).
- Example: `evt_1Pxyz...` of type `checkout.session.completed`, processed on 2027-01-10 at 10:03.
