# DoNext — Journeys Screen Requirements

## 1. Screen Overview

**Screen Name:** Journeys

**Purpose:**

The Journeys screen helps users organise and manage the things they want to achieve over time.

A Journey represents something the user wants to achieve. Each Journey can contain multiple tasks.

Examples:
- Prepare for Interview
- Learn Python
- Build DoNext App
- Improve Communication Skills
- Plan Family Trip

Users should be able to see all their Journeys in one place and open any Journey to view its tasks.

## 2. Design Reference

**Screenshot:** `screens/journeys/screenshots/journeys.png`

Follow the approved screenshot for the overall UI design.

Design principles:
- Simple and clean UI.
- Easy to understand for all age groups.
- Avoid unnecessary information.
- Keep Journey names clearly visible.
- Maintain visual consistency with My Day and Add Task screens.
- Avoid unnecessary charts, graphs and gamification.

If the screenshot and this document differ in functionality, follow this document.

## 3. Screen Layout

### 3.1 Header

Display:

- Screen title: `Journeys`
- A short description explaining that users can organise things they want to achieve.

Suggested description:

`Organise what you want to achieve, one task at a time.`

Keep the header simple.

### 3.2 Journey List

Display all Journeys created by the user.

Each Journey should display:

- Journey name.
- Description, if available.
- Total number of tasks.
- Number of completed tasks.

Example:

**Prepare for Interview**

Get ready for my next technical interview.

3 of 8 tasks completed

**Build DoNext App**

Build and launch my productivity app.

5 of 12 tasks completed

Requirements:

- Display Journeys in a clean list or card layout according to the approved screenshot.
- Make each Journey easy to identify.
- Do not display unnecessary information.
- Do not display empty or misleading values.
- Update task counts when tasks are added, completed or removed.
- Keep the list updated when Journey information changes.

### 3.3 Open Journey

When the user taps a Journey:

- Navigate to the Journey Details screen.
- Display the selected Journey's information and associated tasks.
- Pass the selected Journey identifier.
- Do not implement the complete Journey Details screen as part of this task.

### 3.4 Add Journey Action

Provide an `Add Journey` action.

When tapped:

- Navigate to the Add Journey screen when implemented.
- Allow future integration with Journey creation.
- Do not implement the complete Add Journey screen as part of this task.

### 3.5 Bottom Navigation

Display three bottom navigation tabs:

1. My Day
2. Journeys
3. Settings

Requirements:

- Journeys should be selected when this screen is active.
- Tapping My Day should navigate to My Day.
- Tapping Settings should navigate to Settings when available.
- Reuse the existing bottom navigation component.
- Do not create a duplicate bottom navigation implementation.

## 4. Journey Display Rules

- Display all user-created Journeys.
- Each Journey should have its own unique identifier.
- A Journey can contain multiple tasks.
- A Journey can exist without any tasks.
- Display task counts based on the tasks associated with that Journey.
- Completed task count must reflect the actual completion status.
- Adding a task to a Journey should update its task count.
- Completing a task should update its completed count.
- Do not duplicate Journeys.
- Maintain the existing Journey and Task relationships.

### Other Tasks

`Other Tasks` is the default Journey/section for tasks that are not associated with a user-created Journey.

Requirements:

- Display Other Tasks along with all user-created Journeys when it has 1 or more tasks.
- If Other Tasks has 0 tasks, do not display it in the Journeys screen list.
- Tasks under Other Tasks must continue to work correctly in My Day.

## 5. Empty State

When the user has not created any Journeys:

Display a simple message.

**No Journeys yet**

Create a Journey for something you want to achieve.

Provide an `Add Journey` action.

Do not show sample or dummy Journeys.

## 6. MVI Architecture Requirements

Follow the agreed architecture:

**KMP + Clean Architecture + MVI**

Use the following flow:

User Action → Intent → ViewModel → Use Case → Repository → Database

The UI should observe state and send user actions as intents.

Suggested intents:

- `LoadJourneys`
- `JourneyClicked`
- `AddJourneyClicked`
- `RetryClicked`

Suggested UI states:

- Loading
- Success
- Empty
- Error

The UI state should contain the Journey list and the information required to display each Journey.

Use Kotlin Coroutines and StateFlow for state management.

Keep business logic outside Composable functions.

Reuse existing shared domain and data layers wherever possible.

## 7. Data and Database Requirements

- Use the existing SQLDelight database.
- Reuse the existing Journey and Task models.
- Reuse existing repository interfaces and implementations.
- Retrieve Journeys from the local database.
- Calculate total and completed task counts using the actual associated tasks.
- Observe database changes so the UI updates automatically.
- Do not create duplicate tables or models.
- Do not introduce unnecessary database migrations.

If the current database structure does not support a required feature, explain the gap before making changes.

## 8. Error Handling

- Handle database loading failures.
- Show a simple error message if Journeys cannot be loaded.
- Provide a retry action.
- Handle failures when retrieving task counts.
- Do not silently display incorrect Journey information.

## 9. UI and UX Guidelines

- Follow the approved screenshot.
- Maintain visual consistency with My Day and Add Task.
- Use readable text and comfortable spacing.
- Make Journey cards or list items easy to tap.
- Support scrolling when there are many Journeys.
- Support different Android screen sizes.
- Avoid unnecessary animations.
- Avoid unnecessary decorative elements.
- Keep the screen simple and uncluttered.

## 10. Out of Scope

Do not implement these features as part of the Journeys screen:

- Journey creation functionality.
- Journey editing functionality.
- Full Journey Details screen.
- Task editing functionality.
- Task deletion functionality.
- AI Journey suggestions.
- Analytics or progress charts.
- Notifications and reminders.
- Cloud synchronization.
- Login or registration.
- Social or sharing features.

These features can be handled in their respective screens or future development stages.

## 11. Acceptance Criteria

The Journeys screen is considered complete when:

- [ ] Journeys screen opens successfully.
- [ ] All user-created Journeys load from the local database.
- [ ] Journey names display correctly.
- [ ] Journey descriptions display when available.
- [ ] Total task count displays correctly.
- [ ] Completed task count displays correctly.
- [ ] Task counts update when task data changes.
- [ ] Other Tasks is not displayed as a user-created Journey.
- [ ] Tapping a Journey prepares navigation to Journey Details.
- [ ] Add Journey action is available.
- [ ] Bottom navigation displays all three tabs.
- [ ] Journeys tab is selected.
- [ ] Empty state works.
- [ ] Loading and error states work.
- [ ] Android build succeeds.

## 12. Future Modification Rules

Whenever the Journeys screen needs changes:

1. Update this requirements document first.
2. Update the screenshot reference if the design changes.
3. Give the updated requirements and screenshot to Codex.
4. Ask Codex to implement only the requested changes.
5. Test the screen.
6. Update this document if the final behaviour changes.

This document must remain the main reference for the Journeys screen.