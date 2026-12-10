# APU Automotive Service Centre System (APU-ASC)

A role-based desktop management application built in **Java (Swing/AWT)** using Object-Oriented Programming (OOP) principles and flat-file (`.txt`) persistence. Developed for **CT038-3-2-OODJ (Object-Oriented Development with Java)** at Asia Pacific University (APU).

---

## Overview

**APU-ASC** replaces manual, paper-based automotive workshop workflows with a centralized desktop system. It enforces role-based access control across four distinct portals—**Manager**, **Counter Staff**, **Technician**, and **Customer**—allowing staff and clients to manage appointments, billing, diagnostics, and operational analytics seamlessly.

### Preview
> *Tip: Replace these placeholders with your actual screenshots once uploaded to an `assets/` folder!*
- **Login & Authentication:** `![Login Screen](assets/login.png)`
- **Manager Dashboard:** `![Manager Dashboard](assets/manager_dashboard.png)`
- **Counter Staff Desk:** `![Counter Staff Dashboard](assets/counter_dashboard.png)`
- **Technician Portal:** `![Technician Dashboard](assets/technician_dashboard.png)`
- **Customer Portal:** `![Customer Dashboard](assets/customer_dashboard.png)`

---

## Key Features & User Roles

| Role | Key Capabilities |
| :--- | :--- |
| **Manager** | • Full CRUD & search/role-filtering for Manager, Counter Staff, and Technician accounts<br>• Force password resets (generates temporary password & triggers mandatory reset on next login)<br>• Configure pricing for Normal Service (1 hr) and Major Service (3 hrs)<br>• **Live Report Engine:** Real-time operational metrics with one-click `.txt` report export<br>• **Dual-Tabbed Feedback Workspace:** View all technician diagnostics and customer ratings separately |
| **Counter Staff** | • Register, update, and delete customer accounts (including vehicle plate numbers)<br>• Book service appointments and assign available technicians<br>• Process payments for completed services and automatically generate receipts |
| **Technician** | • View assigned jobs with a **color-coded status tracker** (Green = Completed, Orange = Assigned)<br>• Mark appointments as `Completed` with confirmation safeguards<br>• Submit diagnostic feedback notes and review personal feedback history |
| **Customer** | • Track personal appointment history and service statuses<br>• View payment history, total spending, and export statements to `.txt`<br>• Leave 1–5 star ratings and comments (with auto-populated staff/appointment lookup) |

---

## Architecture & OOP Implementation

The codebase follows a clean, layered architecture separated into four packages:

```text
APU-ASC/
├── src/
│   ├── model/       # Domain entities (User, Manager, CounterStaff, Technician, Customer, Appointment, Payment, Receipt, Comment, Feedback)
│   ├── logic/       # Business logic, input validation, and role-specific controllers
│   ├── util/        # Centralized FileManager (BufferedReader/Writer) & Session state handler
│   └── ui/          # Java Swing/AWT frames, custom cell renderers, and role dashboards
├── data/            # Flat-file database (users.txt, appointments.txt, payments.txt, prices.txt, etc.)
└── README.md