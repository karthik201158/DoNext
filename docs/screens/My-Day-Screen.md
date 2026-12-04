# DoNext — My Day Screen Requirements

## 1. Screen Overview

**Screen Name:** My Day

**Main Heading:** Complete Today's Plan

**Purpose:**

The My Day screen helps users see all the tasks they have planned for today and complete them one by one.

Users should be able to understand what they need to do today without confusion.

This is the main screen users see when they open DoNext.

## 2. Design Reference

**Screenshot:** `screens/my-day/screenshots/my-day.png`

Follow the approved screenshot for the overall UI design.

Design principles:
- Simple and clean UI.
- Easy to understand for all age groups.
- Avoid unnecessary information.
- Clear distinction between incomplete and completed tasks.
- Keep the most important actions easy to access.
- Maintain consistent design with the Add Task screen.

If the screenshot and this document differ in functionality, follow this document.

## 3. Screen Layout

### 3.1 Header

Display:
- Main heading: `Complete Today's Plan`
- Today's date in a readable format.

The date should be based on the device's local date.

### 3.2 Task List

Display all tasks included in Today's Plan.

Tasks must be grouped under their respective Journey names.

Example:

**Prepare for Interview**
- [ ] Study Java collections
- [ ] Revise Spring Boot
- [x] Review REST API concepts

**Build DoNext App**
- [ ] Complete Add Task screen
- [ ] Review My Day screen

**Other Tasks**
- [ ] Buy groceries
- [ ] Pay electricity bill

Requirements:
- Display the Journey name as a section heading.
- Display tasks belonging to that Journey below its heading.
- Display tasks belonging to the default Journey under `Other Tasks`.
- Show a checkbox beside every task.
- Display the task title clearly.
- Display the assigned time only when available.
- Do not display empty date or time placeholders.
- Keep completed tasks visually different from incomplete tasks.
- Do not show tasks that are not included in Today's Plan.

### 3.3 Task Completion

Users should be able to mark a task as completed or incomplete using its checkbox.

When a task is completed:
- Update its completed status in the local database.
- Visually indicate that it is completed.
- Keep it visible in the list with a completed appearance.

When a completed task is unchecked:
- Change its status back to incomplete.
- Update the local database.
- Update the UI immediately.

Completed tasks must remain completed after restarting the application.

### 3.4 Add Task Action

Provide an `Add Task` action.

When tapped:
- Navigate to the existing Add Task screen.
- Allow the user to create a task.
- After successful saving, return to My Day.
- Refresh the task list automatically.
- Display the new task in the correct Journey section.

The new task should appear in My Day only if it is included in Today's Plan.

### 3.5 Add Journey Action

Provide an `Add Journey` action.

When tapped:
- Open the Journey creation screen when implemented.
- Do not implement the full Journey creation screen as part of this task.
- Keep navigation ready for future integration.

### 3.6 Bottom Navigation

Display three bottom navigation tabs:

1. My Day
2. Journeys
3. Settings

Requirements:
- My Day should be selected by default when the application opens.
- Tapping Journeys should navigate to the Journeys screen when available.
- Tapping Settings should navigate to the Settings screen when available.
- Do not implement the full Journeys or Settings screens as part of this task.

## 4. Task Display Rules

A task should appear in My Day when it is included in Today's Plan according to the Add Task business rules.

Important rules:
- A task can belong to a user-created Journey or Other Tasks.
- Tasks without a selected Journey belong to Other Tasks.
- Group tasks under the correct Journey.
- Do not show tasks from other dates.
- Do not show tasks that were not added to Today's Plan.
- Do not create duplicate task entries.
- Use the device's local date when determining today's plan.

The Add Task screen and My Day screen must follow the same task inclusion rules.

## 5. Empty State

When there are no tasks in Today's Plan:
- Display a simple and friendly empty-state message.
- Explain that the user has not added any tasks to today's plan.
- Show an `Add Task` action.

Example message:

**Nothing planned for today**

Add a task to start planning your day.

Do not show empty Journey sections when there are no tasks under them.

## 6. MVI Architecture Requirements

Follow the agreed architecture:

**KMP + Clean Architecture + MVI**

Use the following flow:

User Action → Intent → ViewModel → Use Case → Repository → Database

The UI should observe state and send user actions as intents.

Suggested intents:
- `LoadTasks`
- `TaskChecked`
- `TaskUnchecked`
- `AddTaskClicked`
- `AddJourneyClicked`

Suggested UI states:
- Loading
- Success
- Empty
- Error

The UI state should contain the information required to render the screen, including the task list grouped by Journey.

Use Kotlin Coroutines and StateFlow for state management.

Keep business logic outside Composable functions.

Reuse existing shared domain and data layers wherever possible.

## 7. Data and Database Requirements

- Use the existing SQLDelight database.
- Reuse the existing Task and Journey models.
- Reuse existing repository interfaces and implementations.
- Use existing task completion and Today's Plan fields.
- Observe database changes so the UI updates automatically.
- Do not create duplicate tables or models.
- Do not introduce unnecessary database migrations.

If the current database structure does not support a required feature, explain the gap before making changes.

## 8. Error Handling

- Handle database loading failures.
- Show a simple error message if tasks cannot be loaded.
- Allow the user to retry loading.
- Handle failures when updating task completion status.
- Do not silently lose user changes.

## 9. UI and UX Guidelines

- Follow the approved screenshot.
- Maintain visual consistency with the Add Task screen.
- Keep the screen simple and uncluttered.
- Use readable fonts and comfortable spacing.
- Make checkboxes easy to tap.
- Support different Android screen sizes.
- Support scrolling when there are many tasks.
- Handle device date changes correctly.
- Avoid unnecessary animations and decorative elements.

## 10. Out of Scope

Do not implement these features as part of the My Day screen:

- Journey creation and editing functionality.
- Journey details screen.
- Task editing functionality.
- Task deletion functionality.
- AI task suggestions.
- Task analytics or progress charts.
- Notifications and reminders.
- Cloud synchronization.
- Login or registration.
- Social or sharing features.

These features can be handled in their respective screens or future development stages.

## 11. Acceptance Criteria

The My Day screen is considered complete when:

- [ ] Main heading displays `Complete Today's Plan`.
- [ ] Today's date is displayed correctly.
- [ ] Today's planned tasks load from the local database.
- [ ] Tasks are grouped under the correct Journey.
- [ ] Tasks without a selected Journey appear under Other Tasks.
- [ ] Only tasks included in Today's Plan are displayed.
- [ ] Task completion works.
- [ ] Task unchecking works.
- [ ] Completion status persists after restarting the app.
- [ ] Add Task navigation works.
- [ ] Newly saved tasks appear automatically when included in Today's Plan.
- [ ] Add Journey navigation is prepared.
- [ ] Bottom navigation displays all three tabs.
- [ ] Empty state works.
- [ ] Loading and error states work.
- [ ] Android build succeeds.

## 12. Future Modification Rules

Whenever the My Day screen needs changes:

1. Update this requirements document first.
2. Update the screenshot reference if the design changes.
3. Give the updated requirements and screenshot to Codex.
4. Ask Codex to implement only the requested changes.
5. Test the screen.
6. Update this document if the final behaviour changes.

This document must remain the main reference for the My Day screen.