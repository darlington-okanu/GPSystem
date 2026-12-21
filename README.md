# GP System

A desktop GP surgery management system in Java (Swing), built as a university software architecture project. It manages patients, clinicians, appointments, prescriptions, referrals and facilities for a GP practice, with role-based access for Admin, GP and Nurse users.

## What it does

- **Role-based login** — Admin, GP and Nurse accounts, each opening its own workspace (AdminFrame / GPFrame / NurseFrame).
- **Patient records** — register and manage patients (the CSV data included is fictional sample data created for the coursework).
- **Appointments** — book, view and manage appointments linking patients, clinicians and facilities.
- **Prescriptions and referrals** — create and track prescriptions and onward referrals.
- **Facilities and clinicians** — manage practice rooms/facilities and clinical staff.

## Architecture

Layered design, as documented in the included *Software Arch Report*:

```
src/
  auth/     user accounts and roles
  model/    Patient, Clinician, Appointment, Prescription, Referral, Facility
  service/  one service class per area (business logic + CSV persistence)
  ui/       Swing frames and table models
data/       CSV files used as the data store
```

Data is persisted to CSV files in `data/` — no database or external services. Developed iteratively with Git (see `git-log-iterative-development.png`).

## Demo logins

| Role  | Username | Password |
|-------|----------|----------|
| Admin | admin    | admin123 |
| GP    | gp       | gp123    |
| Nurse | nurse    | nurse123 |

## Running it

Open the project in Eclipse (project files included) or compile from the project root:

```
javac -d bin $(find src -name "*.java")
java -cp bin ui.App
```

University coursework project, 2025.
