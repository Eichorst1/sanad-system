# Sanad Home Care Services (Project 25)

**Course:** C-SW312 Introduction to Software Engineering (Fall 2026)  
**Client:** Sanad Home Care Services

## Overview

Sanad is an independent living support system for elderly people living alone in Cairo while their families live in other cities or abroad. It combines non-camera home sensors (motion, door, and fall detection), an Egyptian Arabic smart speaker, field caregivers, and a family dashboard to monitor daily routines, escalate alerts, manage scheduled home visits, and handle subscriptions and caregiver payroll.

## Team

| Name | ID | Role |
| --- | --- | --- |
| Mohamed Elkersh | 24-101277 | Team Leader |
| Moataz Wael | 24-101094 | Team Member |
| Abdelrahman Maged | 24-101540 | Team Member |
| Omar Mohamed | 24-101139 | Team Member |
| Ismail Ayman | 24-101244 | Team Member |

## Repository Structure

- `Deliverable_1/` -> System vision, stakeholder analysis, elicitation plans, and workflow activity diagrams.
- `Deliverable_2/` -> User stories, acceptance criteria, INVEST evaluation, event decomposition, and UML use case diagram.
- `Deliverable_3/` -> Domain modeling, behavioral UML diagrams, and requirements specification.
- `Deliverable_4/` -> UI identification, menu design, storyboards, and UI screens.
- `Database/` -> Database design documents and the supplemental SQL Server database application in `Database/Deliverable_2/`.

## Run the Supplemental Database GUI

1. Install Python with Tk support, Microsoft ODBC Driver 18 for SQL Server, and the Python packages:
   `python -m pip install customtkinter pyodbc`
   Use `py -3` on Windows or `python3` on macOS/Linux if `python` is unavailable.
2. Execute `Database/Deliverable_2/sanad_db.sql` once on your SQL Server to create `SanadDB` and its sample data.
3. Configure `SANAD_DB_SERVER`, `SANAD_DB_NAME`, `SANAD_DB_USER`, and `SANAD_DB_PASSWORD` for your connection. The app defaults to `localhost` and `SanadDB`; set both login variables for SQL authentication. Keep credentials out of the repository.
4. From the repository root, run `python Database/Deliverable_2/sanad_gui.py`.
5. Select **4. Care & Billing Report**, click **Generate Live Report**, then use **Export Report (.txt)** to save a copy.

## Here's our JIRA to track ourselves professionally of course: [https://sanad-project25.atlassian.net/jira/software/projects/KAN/list]
