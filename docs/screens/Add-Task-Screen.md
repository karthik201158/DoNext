# DoNext — Add Task Screen Requirements

## 1. Purpose

The Add Task screen allows users to create a new Task and organise it under a Journey.

Users should be able to create a Task quickly without filling unnecessary information.

The screen should be simple, clean and easy to understand.

## 2. Design Reference

Use the first Add Task screen design from the DoNext UI reference collage.

- Maintain the same visual style.
- Use a clean white background.
- Use blue as the primary accent colour.
- Use rounded input fields and buttons.
- Avoid unnecessary visual elements.
- Follow Android Material Design principles.

Reference image:

`screenshots/add-task.png`

## 3. Screen Fields

### 3.1 Task Title

- Required field.
- User enters the Task name.
- Show a suitable placeholder.
- Do not allow saving an empty Task title.
- Trim unnecessary spaces before saving.

### 3.2 Description

- Optional field.
- Allows users to provide additional information about the Task.
- Support multiple lines.
- Do not require a description to save a Task.

### 3.3 Assign to Journey

- Allows users to select which Journey the Task belongs to.
- Display all existing Journeys.
- Include **Other Tasks** as a default option.
- Other Tasks represents independent Tasks that do not belong to a user-created Journey.
- If the user does not explicitly select another Journey, assign the Task to Other Tasks.
- A Task must always belong to either a user-created Journey or Other Tasks.

### 3.4 Date

- Optional field.
- Allow users to select a date.
- Display the selected date clearly.
- If Add to Today's Plan is enabled, automatically populate today's date.
- Allow users to change the automatically populated date.
- If Add to Today's Plan is disabled, do not automatically assign today's date.
- The user can still manually select a date when Today's Plan is disabled.

### 3.5 Time

- Optional field.
- Allow users to select a time.
- Display the selected time clearly.
- Do not automatically populate a time when today's plan is enabled.
- A Task can have a date without a time.
- A Task can also have a time only if the user explicitly selects one.

### 3.6 Add to Today's Plan

- Provide a toggle or checkbox.
- Enabled by default when creating a new Task.
- When enabled, automatically populate today's date if no date has been selected.
- If the user changes the date manually, preserve the selected date.
- When disabled, do not automatically assign today's date.
- Do not clear a date or time that the user manually selected.

## 4. Actions

### Save Task

When the user taps Save Task:

1. Validate the Task title.
2. Use Other Tasks if no Journey was selected.
3. Save the Task information.
4. Save the selected Journey association.
5. Save the optional date and time.
6. Save whether the Task is included in Today's Plan.
7. Return to the previous screen after successful saving.

Do not save if the Task title is empty.

### Cancel

- Return to the previous screen.
- Do not save the Task.
- If there are unsaved changes, consider asking the user to confirm before discarding them.

## 5. Expected Behaviour Examples

### Example 1 — Normal Task

User enters:

- Title: Prepare project documentation
- Description: Review existing requirements
- Journey: Work

Expected result:

- Task belongs to Work.
- No date or time is required.

### Example 2 — Today's Task

User enters:

- Title: Complete interview preparation
- Add to Today's Plan: ON

Expected result:

- Today's date is automatically selected.
- Time remains empty unless the user selects one.
- Task appears in My Day.

### Example 3 — Future Task

User enters:

- Title: Buy a new laptop
- Date: A future date
- Time: Empty
- Add to Today's Plan: OFF

Expected result:

- Task is saved with the selected future date.
- It is not included in Today's Plan.

### Example 4 — Independent Task

User enters:

- Title: Pay electricity bill
- Journey: Other Tasks

Expected result:

- Task belongs to Other Tasks.
- It should be displayed under Other Tasks wherever Journey Tasks are grouped.

## 6. Data Requirements

A Task should support the following information:

| Field | Required | Description |
|---|---|---|
| Task ID | Yes | Unique identifier |
| Title | Yes | Task name |
| Description | No | Additional details |
| Journey ID | Yes | Selected Journey or Other Tasks identifier |
| Scheduled Date | No | Selected date |
| Scheduled Time | No | Selected time |
| Included in Today's Plan | Yes | Whether the Task is planned for today |
| Completed | Yes | Completion status |
| Created At | Yes | Creation timestamp |
| Updated At | Yes | Last update timestamp |

Use the existing application data model if one has already been implemented. Do not create duplicate models.

## 7. Validation and Edge Cases

- Task title cannot be empty.
- Description can be empty.
- Date can be empty.
- Time can be empty.
- Journey selection cannot be left without a valid association; use Other Tasks by default.
- Do not automatically overwrite a manually selected date.
- Do not automatically assign a time.
- Prevent duplicate saves caused by repeated taps.
- Handle database errors without losing the user's entered information.

## 8. UI and UX Guidelines

- Keep the screen simple and uncluttered.
- Use clear field labels.
- Use suitable keyboard types.
- Use a date picker for Date.
- Use a time picker for Time.
- Make Save Task easy to find.
- Keep Cancel available.
- Ensure the screen works on different Android screen sizes.
- Follow the existing DoNext theme and component styles.

## 9. Development Scope

For this screen:

- Implement the Android UI using Jetpack Compose.
- Follow the agreed KMP architecture.
- Use the existing local database and data layer.
- Do not introduce backend APIs.
- Do not introduce Firebase or cloud services.
- Do not add AI functionality to this screen yet.
- Do not modify unrelated screens.

## 10. Acceptance Criteria

The screen is complete when:

- A user can create a Task with only a title.
- A user can add an optional description.
- A user can assign a Task to a Journey.
- A user can assign a Task to Other Tasks.
- A user can select an optional date.
- A user can select an optional time.
- Today's date is automatically selected when Add to Today's Plan is enabled and no date has been selected.
- The user can change the automatically selected date.
- Time remains optional.
- The Task is saved locally.
- The Task appears in the correct Journey or Other Tasks section.
- The Task appears in My Day when included in Today's Plan.
- The screen handles validation and database errors properly.

## 11. Instructions for Codex

Before implementing this screen:

1. Read `DoNext-Development-Plan.md`.
2. Read this complete `Add-Task-Screen.md`.
3. Inspect the existing project and implemented screens.
4. Follow the existing architecture and coding conventions.
5. Reuse existing components and data models wherever appropriate.
6. Implement only the Add Task screen and its required functionality.
7. Do not modify unrelated screens.
8. Run the relevant build and tests.
9. Report the files created or modified and the test results.

If any requirement conflicts with the existing architecture or another approved requirement, ask before making changes.

**Important:** This document is the source of truth for the Add Task screen. Future modifications to this screen should update this document as well.