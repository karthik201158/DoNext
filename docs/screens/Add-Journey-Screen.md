# DoNext — Add Journey Screen Requirements

## 1. Screen Overview

**Screen Name:** Add Journey

**Purpose:**

The Add Journey screen allows users to create a Journey representing something they want to achieve over time.

A Journey can contain multiple tasks. Users can add tasks to a Journey when creating it or at any time later.

Examples:
- Prepare for Interview
- Learn Python
- Build DoNext App
- Improve Communication Skills
- Plan Family Trip

The screen should make Journey creation simple and quick.

## 2. Design Reference

**Screenshot:** `screens/add-journey/screenshots/add-journey.png`

Follow the approved screenshot for the overall UI design.

Design principles:
- Simple and clean UI.
- Easy to understand for all age groups.
- Avoid unnecessary fields.
- Make Journey creation quick.
- Maintain visual consistency with Add Task, My Day and Journeys screens.
- Do not introduce unnecessary features.

If the screenshot and this document differ in functionality, follow this document.

## 3. Screen Layout

### 3.1 Header

Display:
- Screen title: `Add Journey`
- A simple back or close action to return to the previous screen.

### 3.2 Journey Name

**Field:** Journey Name

Requirements:
- Required field.
- Allow the user to enter the name of the Journey.
- Display a clear placeholder.

Suggested placeholder:

`What do you want to achieve?`

Examples:
- Prepare for Interview
- Learn Python
- Build DoNext App

Validation:
- Journey name cannot be empty.
- Remove unnecessary leading and trailing spaces before saving.
- Do not allow a Journey containing only spaces.
- Show a simple validation message when the name is missing.

### 3.3 Description

**Field:** Description

Requirements:
- Optional field.
- Allow multiple lines.
- Help users explain what they want to achieve through this Journey.

Suggested placeholder:

`Add a short description (optional)`

Do not make the description mandatory.

## 4. Screen Actions

### 4.1 Save Journey

Provide a clearly visible `Save Journey` button.

When tapped:

1. Validate the Journey name.
2. Trim unnecessary leading and trailing spaces.
3. Create a unique Journey identifier.
4. Save the Journey in the local SQLDelight database.
5. Save the optional description.
6. Return to the previous screen after successful saving.

The newly created Journey must be available in the Journey selector on the Add Task screen.

It must also appear in the Journeys screen.

Prevent duplicate Journey creation caused by repeated Save button taps.

### 4.2 Cancel

Provide a `Cancel` action.

When tapped:
- Return to the previous screen.
- Do not save any entered information.
- Do not modify existing Journeys.

If the user has entered information, show a simple confirmation dialog before discarding it, if this fits the existing design.

## 5. Journey Creation Rules

- A Journey must have a unique identifier.
- Journey name is mandatory.
- Description is optional.
- A newly created Journey initially has no tasks.
- Users can add tasks to the Journey later.
- Users can have multiple Journeys.
- Do not automatically create sample Journeys.
- Do not automatically create tasks when creating a Journey.
- Do not treat Other Tasks as a user-created Journey.

`Other Tasks` is the default Journey/section for tasks that are not associated with a user-created Journey.

It must not be created or modified through this screen.

## 6. MVI Architecture Requirements

Follow the agreed architecture:

**KMP + Clean Architecture + MVI**

Use the following flow:

User Action → Intent → ViewModel → Use Case → Repository → Database

Suggested intents:
- `JourneyNameChanged`
- `DescriptionChanged`
- `SaveJourneyClicked`
- `CancelClicked`

Suggested UI state properties:
- Journey name.
- Description.
- Validation error.
- Saving/loading status.
- Save success or error state.

Use Kotlin Coroutines and StateFlow for state management.

The UI should observe state and send user actions as intents.

Keep business logic outside Composable functions.

Reuse existing shared domain and data layers wherever possible.

## 7. Data and Database Requirements

- Use the existing SQLDelight database.
- Reuse the existing Journey model and table.
- Reuse existing repository interfaces and implementations.
- Save Journey information locally.
- Generate a unique Journey identifier.
- Ensure the newly created Journey can be retrieved by the Journeys screen.
- Ensure the newly created Journey is available in the Add Task Journey selector.
- Do not create duplicate tables or models.
- Do not introduce unnecessary database migrations.

If the current database structure does not support a required feature, explain the gap before making changes.

## 8. Error Handling

- Handle database saving failures.
- Display a simple, understandable error message.
- Keep entered information when saving fails.
- Prevent duplicate saving.
- Allow the user to retry saving.

Do not silently discard the user's entered information.

## 9. UI and UX Guidelines

- Follow the approved screenshot.
- Maintain visual consistency with other DoNext screens.
- Keep the screen simple and uncluttered.
- Use readable fonts and comfortable spacing.
- Make the input fields easy to use.
- Handle keyboard visibility properly.
- Support different Android screen sizes.
- Avoid unnecessary animations.
- Avoid unnecessary dependencies.

## 10. Out of Scope

Do not implement these features as part of the Add Journey screen:

- Journey editing.
- Journey deletion.
- Adding tasks directly during Journey creation.
- Journey Details screen.
- AI Journey creation or suggestions.
- Journey analytics.
- Progress charts.
- Notifications and reminders.
- Cloud synchronization.
- Login or registration.
- Social or sharing features.

These features can be handled in their respective screens or future development stages.

## 11. Acceptance Criteria

The Add Journey screen is considered complete when:

- [ ] Add Journey screen opens successfully.
- [ ] Journey name input works.
- [ ] Description input works.
- [ ] Journey name validation works.
- [ ] Empty or whitespace-only names cannot be saved.
- [ ] Journey can be saved successfully.
- [ ] Unique Journey identifier is generated.
- [ ] Journey information is saved in SQLDelight.
- [ ] Newly created Journey appears in the Journeys screen.
- [ ] Newly created Journey appears in the Add Task Journey selector.
- [ ] Duplicate saving is prevented.
- [ ] Cancel works correctly.
- [ ] Loading and error states work.
- [ ] Android build succeeds.

## 12. Future Modification Rules

Whenever the Add Journey screen needs changes:

1. Update this requirements document first.
2. Update the screenshot reference if the design changes.
3. Give the updated requirements and screenshot to Codex.
4. Ask Codex to implement only the requested changes.
5. Test the screen.
6. Update this document if the final behaviour changes.

This document must remain the main reference for the Add Journey screen.