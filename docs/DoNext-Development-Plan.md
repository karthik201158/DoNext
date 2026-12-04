# DoNext — Development Plan

**Vision:** Think less. Accomplish more.

**Goal:** Help people plan clearly, organise their work and complete their important tasks.

**Development approach:** Android first. Develop one screen at a time. iOS later.

---

# 1. Product Overview

DoNext is a simple productivity application that helps users:

- Organise their work using Journeys and Tasks.
- Plan what they want to complete today.
- Understand unclear Tasks with optional AI assistance.
- Stay on track with daily reminders.

## 1.1 Important Terminology

- **Journey:** Something a user wants to achieve over time. A Journey contains multiple Tasks.
- **Task:** An individual action the user needs to complete.
- **My Day:** The screen where users see and manage today's planned Tasks.
- **Other Tasks:** Tasks that do not belong to any Journey.

## 1.2 Product Principles

- Keep the application simple and easy to understand.
- Avoid unnecessary features and complicated screens.
- Manual Task and Journey creation should be the primary approach.
- AI assistance should be optional.
- Users should remain in control of their Tasks.
- Core functionality must work without AI.
- Minimise typing and unnecessary user interactions.

---

# 2. Technology Stack

| Area | Technology |
|---|---|
| Programming language | Kotlin |
| Architecture | Kotlin Multiplatform (KMP) |
| Android UI | Jetpack Compose |
| Future iOS UI | SwiftUI |
| Local database | SQLDelight |
| Dependency injection | Koin |
| Async operations | Kotlin Coroutines + Flow |
| Android navigation | Compose Navigation |
| Future iOS navigation | Native SwiftUI Navigation |
| Version control | Git + GitHub |
| IDE | Android Studio |
| AI coding agent | OpenAI Codex |

## 2.1 Architecture Decisions

- Android is the first platform.
- Keep shared business logic and data code suitable for future iOS support.
- Use Jetpack Compose for Android UI.
- Use SwiftUI for iOS UI when iOS development starts.
- Use SQLDelight for local data storage.
- Support offline usage.
- Keep UI, business logic and data access separate.

## 2.2 Strict Local-Only Rules

The initial version must be fully local-only.

Do not introduce:

- Spring Boot backend.
- Backend servers.
- REST APIs.
- Firebase.
- Cloud databases.
- Login or registration.
- Cloud synchronisation.
- External AI API calls without explicit approval.

Do not introduce additional technologies or dependencies without discussing the need first.

---

# 3. Development Roadmap

Development will happen in small stages.

Complete, run and test each stage before moving to the next stage.

## Stage 0 — Initial Project Setup

**Goal:** Create the basic Android application and configure the agreed technology stack.

Tasks:

- Create the KMP project structure.
- Configure the Android application.
- Set up shared Kotlin code.
- Configure Jetpack Compose.
- Configure SQLDelight.
- Configure Koin.
- Configure Kotlin Coroutines and Flow.
- Set up Compose Navigation.
- Create the basic application entry point.
- Create a simple application theme.
- Configure the Android launcher.
- Initialise Git.

**Expected result:**

- Project builds successfully.
- Application launches on an Android device or emulator.
- Initial screen displays the DoNext name and slogan.
- Project structure is ready for future KMP expansion.

**Important:** Do not implement actual application screens in this stage.

## Stage 1 — My Day Screen

**Goal:** Build the initial My Day screen using sample data.

Requirements:

- Screen heading: **Complete Today's Plan**.
- Display today's planned Tasks.
- Group Tasks under their Journey names.
- Display independent Tasks under Other Tasks.
- Show a checkbox beside each Task.
- Provide Add Task and Add Journey actions.
- Add bottom navigation:
    - My Day
    - Journeys
    - Settings
- Keep the screen simple and uncluttered.

**Expected result:** My Day screen UI working with sample data.

## Stage 2 — Journeys Screen

**Goal:** Allow users to view and manage their Journeys.

Requirements:

- Display all Journeys.
- Create a new Journey.
- Open a Journey to view its Tasks.
- Edit a Journey.
- Delete a Journey.
- Show useful completion information where appropriate.
- Keep the screen clean and easy to navigate.

**Expected result:** Users can view and manage their Journeys.

## Stage 3 — Task Management

**Goal:** Allow users to manage Tasks manually.

Requirements:

- Add a Task.
- Edit a Task.
- Delete a Task.
- Add an optional description.
- Assign a Task to an existing Journey.
- Allow independent Tasks under Other Tasks.
- Open a Task to view or update its details.
- Save Task information locally.

**Expected result:** Complete manual Task management.

## Stage 4 — Local Database Integration

**Goal:** Store application data permanently on the device.

Requirements:

- Create Journey and Task database tables using SQLDelight.
- Implement local database operations.
- Connect the UI with the data layer.
- Keep database code separate from UI code.
- Handle empty and error states.
- Ensure data remains available after closing and reopening the app.

**Expected result:** Journey and Task data persists locally.

## Stage 5 — My Day Functionality

**Goal:** Make daily planning and Task completion work.

Requirements:

- Allow users to add Tasks to today's plan.
- Display planned Tasks grouped by Journey.
- Display Other Tasks separately.
- Mark Tasks complete or incomplete.
- Save daily planning and completion information locally.
- Clearly display remaining Tasks.

**Expected result:** Users can plan their day, complete Tasks and see their saved progress.

## Stage 6 — Settings and Notifications

**Goal:** Allow users to configure app preferences and daily reminders.

Requirements:

- Create the Settings screen.
- Allow users to enable or disable daily reminders.
- Allow users to choose morning or evening.
- Allow users to select a reminder time.
- Tapping a notification should open My Day.
- Use local Android notifications.
- Save notification preferences locally.

**Expected result:** Daily reminders work without a backend server.

## Stage 7 — AI Features

**Goal:** Help users understand unclear Tasks and organise them better.

### AI Task Analysis Settings

Provide two modes:

1. **Manual Analysis**
    - Default mode.
    - AI analyses a Task only when the user clicks Use AI to analyse.

2. **Automatic Analysis**
    - AI analyses Tasks automatically when they are added or updated.
    - Users must explicitly enable this mode.

### AI Task Analysis Behaviour

AI should:

- Understand the intended outcome of a Task.
- Identify unclear details.
- Identify missing information.
- Identify dependencies and blockers.
- Suggest smaller steps for large Tasks.
- Ask clarification questions only when necessary.
- Show proposed improvements to the user.
- Wait for user approval before changing Tasks.

**Important rules:**

- AI must remain optional.
- Manual Task management must always work without AI.
- Never silently modify user Tasks.
- Do not assume external AI services are free.
- Discuss AI provider, cost, privacy and usage limits before integrating an external AI service.
- Do not send user data externally without explicit approval.

**Expected result:** Optional AI assistance for Task clarification and planning.

## Stage 8 — Final Testing and Refinement

**Goal:** Prepare the Android application for its initial release.

Checklist:

- Test all screens.
- Test Journey creation, editing and deletion.
- Test Task creation, editing and deletion.
- Test My Day planning.
- Test Task completion.
- Test local data persistence.
- Test offline functionality.
- Test notification scheduling.
- Fix crashes and UI issues.
- Check performance.
- Check text sizes and touch targets.
- Remove unused code.
- Update project documentation.

**Expected result:** A stable initial Android version of DoNext.

iOS development will be handled later.

---

# 4. Screen-by-Screen Development Process

For every screen, follow this development process:

1. Finalise the screen requirements.
2. Prepare or review the screenshot/reference design.
3. Share the requirements and screenshot with Codex.
4. Ask Codex to implement only the current screen.
5. Run the application.
6. Compare the implementation with the reference.
7. Fix issues and test functionality.
8. Commit the working code to Git.
9. Move to the next screen.

**Important:** Do not ask Codex to develop the entire application in one prompt.

We will control the development step by step.

---

# 5. Screenshot References

Maintain a separate folder for screen reference images.

Folder structure:

```text
DoNext/
│
├── DoNext-Development-Plan.md
│
└── screenshots/
    ├── DoNext-UI-Roadmap-Reference.png
    ├── my-day.png
    ├── journeys.png
    ├── journey-details.png
    ├── add-task.png
    ├── add-journey.png
    ├── settings.png
    └── task-analysis.png
```

These images are visual references, not final UI specifications.

The written requirements are the source of truth for application functionality.

We will prepare and finalise individual screen designs before implementing each screen.

---

# 6. Instructions for Codex

Before implementing anything:

- Read the complete development plan.
- Inspect the existing project before changing files.
- Work only on the stage requested by the user.
- Do not implement future stages early.
- Do not introduce unapproved features or dependencies.
- Follow the agreed technology stack.
- Preserve the terms Journey, Task, My Day and Other Tasks.
- Keep the implementation simple and maintainable.
- Avoid unnecessary abstractions.
- Explain important implementation decisions.
- Run the relevant build and tests.
- Report what was implemented and how to run it.
- Ask questions if requirements are unclear.
- Do not overwrite existing work without checking it first.

---

# 7. First Task for Codex

Start with **Stage 0 — Initial Project Setup**.

The first implementation request should be:

1. Read this complete development plan.
2. Inspect the current project folder.
3. Propose the KMP project structure.
4. Explain where shared code and Android-specific code will live.
5. Configure the agreed dependencies required for initial setup.
6. Create the basic Android application entry point.
7. Create a simple initial screen displaying DoNext and its slogan.
8. Build and run the Android application.
9. Explain the files created and how to run the project.

Do not implement:

- My Day screen.
- Journeys screen.
- Task management.
- Settings.
- Notifications.
- AI features.
- iOS UI.

Stop after completing the initial Android project setup and wait for approval before moving to Stage 1.

---

# 8. Future Decisions

The following decisions can be made later:

- Final UI design for each screen.
- Additional Journey and Task fields.
- AI provider and integration approach.
- AI usage limits and costs.
- iOS implementation.
- App publishing and distribution.

---

# 9. Main Development Principle

**Build one small part, test it, and then move forward.**

The priority is to build a simple, reliable and useful application rather than adding many features quickly.