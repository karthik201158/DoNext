# DoNext — Journey Details Screen Requirements

## 1. Purpose

The Journey Details screen allows users to view and manage the Tasks belonging to a particular Journey.

For example:

A user creates a Journey called **Prepare for Java Interview**.

That Journey may contain Tasks such as:

- Revise Java basics.
- Learn Spring Boot.
- Practise REST APIs.
- Prepare interview questions.

When the user taps this Journey from the Journeys screen, this screen displays its details and associated Tasks.

The objective is to help users understand what they need to complete to achieve their Journey.

## 2. Screen Navigation

- Open the Journeys screen.
- User taps a Journey.
- Navigate to the Journey Details screen.
- Pass the selected Journey ID.
- Load the selected Journey and its Tasks from the local database.

When the user presses Back, return to the Journeys screen.

## 3. Screen UI

### A. Header

Display:

- Back button.
- Journey name.
- Journey description, if available.

The Journey name should be the main heading.

### B. Journey Progress

Display:

- Total number of Tasks.
- Number of completed Tasks.
- Number of pending Tasks.

Example:

Total Tasks: 8

Completed: 3

Pending: 5

Keep the progress information simple and easy to understand.

Do not introduce complicated charts or analytics.

### C. Task List

Display all Tasks associated with the selected Journey.

Each Task item should contain:

- Checkbox.
- Task title.
- Optional scheduled date.
- Optional scheduled time.

Task behaviour:

- Users can mark a Task as completed.
- Users can mark a completed Task as pending again.
- Completed Tasks should remain visible but look visually different.
- Task completion status must be saved locally.
- Progress counts must update immediately when a Task is completed or unchecked.

Display both completed and pending Tasks.

Do not show Tasks belonging to other Journeys or Other Tasks.

### D. Add Task

Provide an **Add Task** button.

When the user taps it:

1. Open the existing Add Task screen.
2. Automatically select the current Journey.
3. Pass the selected Journey ID.
4. Allow the user to enter Task details.
5. Save the Task locally.
6. Return to Journey Details.
7. Refresh the Task list and progress counts.

The user should not need to select the Journey again when adding a Task from this screen.

The user can still change the Journey selection if the existing Add Task requirements allow it.

### E. Delete Journey

Provide a Delete (trash) icon in the top-right header for normal Journeys.

1. Do not show the Delete icon when the user opens `Other Tasks`. `Other Tasks` can never be deleted.
2. Tapping the Delete icon shows a confirmation dialog.
   - **Title:** Delete Journey?
   - **Message:** Are you sure you want to delete this Journey and all its Tasks? This action cannot be undone.
   - **Buttons:** Cancel, Delete.
3. Confirming Delete performs a transactional deletion of the Journey and all associated Tasks.
4. After successful deletion, navigate back to the Journeys screen and refresh the list.

## 4. Empty State

If the Journey does not contain any Tasks, display:

**Title:** No Tasks yet

**Description:** Add Tasks to start making progress on this Journey.

Provide an Add Task button.

Do not create dummy Tasks.

## 5. Task Rules

- A Task belongs to one Journey or Other Tasks.
- Display only Tasks associated with the current Journey.
- Tasks should be stored in the existing SQLDelight database.
- Task completion status must persist after closing and reopening the application.
- Newly added Tasks should appear automatically.
- Task counts should always reflect the latest database data.
- Tasks with optional dates and times should display those values when available.
- Do not hide a Task just because it is not included in today's plan. Journey Details must show all Tasks belonging to that Journey.

## 6. MVI Architecture

Implement the screen using MVI with StateFlow.

Suggested user intents:

- LoadJourneyDetails
- TaskChecked
- TaskUnchecked
- AddTaskClicked
- RetryClicked

Suggested UI State:

- Journey details.
- Task list.
- Total Task count.
- Completed Task count.
- Pending Task count.
- Loading status.
- Empty state.
- Error message, if any.

Keep UI rendering separate from business logic.

## 7. Database and Existing Code

Before implementation:

- Inspect the existing Journey model.
- Inspect the existing Task model.
- Inspect SQLDelight tables and queries.
- Inspect existing repositories and use cases.
- Inspect Task completion functionality from My Day.
- Reuse existing database and business logic.

Do not create duplicate tables, models, repositories, or unnecessary migrations.

Use the Journey ID to retrieve the correct Tasks.

Observe database changes using the existing Flow-based approach so the screen updates when Tasks are added or completed.

## 8. Navigation Requirements

- Journey Details must open when a user taps a Journey in the Journeys screen.
- Pass the selected Journey ID.
- Add Task must open the existing Add Task screen.
- Preselect the current Journey when opening Add Task from Journey Details.
- After saving, return to Journey Details.
- Back button must return to Journeys.
- Existing bottom navigation and other screens must continue working as designed.

## 9. UI and UX Guidelines

- Follow the existing DoNext design.
- Keep the screen simple and uncluttered.
- Use consistent colors, typography, spacing, and components.
- Make Task completion easy with a checkbox.
- Show completed Tasks clearly.
- Support scrolling for long Task lists.
- Handle keyboard visibility when adding Tasks.
- Do not introduce unnecessary menus or actions.

## 10. Scope Restrictions

Implement only the Journey Details screen and the functionality required for it.

Do not implement:

- Journey editing.
- Task editing or deletion.
- Subtasks.
- AI functionality.
- Analytics or charts.
- Notifications.
- Backend APIs.
- Login or registration.
- Cloud sync.

Keep the application local-only.

## 11. Acceptance Criteria

The implementation is complete when:

1. Tapping a Journey opens its Journey Details screen.
2. The correct Journey name and description are displayed.
3. Only Tasks belonging to that Journey are displayed.
4. Total, completed, and pending Task counts are correct.
5. Users can complete and uncomplete Tasks.
6. Progress counts update immediately.
7. Task completion is saved in the local database.
8. Add Task opens the existing Add Task screen.
9. The current Journey is preselected in Add Task.
10. Newly saved Tasks appear in Journey Details.
11. Empty state is displayed when there are no Tasks.
12. Back navigation returns to Journeys.
13. Existing screens continue working.
14. Android Debug build succeeds.

## 12. Reference Screenshot

Save the approved Journey Details screen design reference at:

`screens/journey-details/screenshots/journey-details.png`

Use this screenshot when implementing the UI.

## 13. Modification Guidelines

If requirements change in the future:

1. Update this document first.
2. Review the existing implementation.
3. Modify only the affected functionality.
4. Keep this document updated with the final behaviour.

This document is the source of truth for the DoNext Journey Details screen.