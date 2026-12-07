# DoNext – Today's Tasks Home Screen Widget

## 1. Purpose

Allow users to see their planned tasks directly on their Android mobile home screen without opening the DoNext app.

The widget should help users remember their pending tasks and encourage them to complete them.

## 2. Widget Overview

Create an Android Home Screen Widget for DoNext.

The widget should follow the existing DoNext app design:
- Simple and clean UI.
- Easy to read.
- Minimal use of colours.
- No unnecessary information.
- Consistent with the My Day screen.

## 3. Widget Content

Display the following information:

### Header
- App name: DoNext.
- Heading: Today's Tasks.
- Current local date.
- Daily progress: Completed Tasks / Total Tasks.

Example: `2 of 5 completed`

### Task List

Display Tasks from the existing My Day list.

Each Task should show:
- Task title.
- Completion status using a checkbox.
- Priority, if selected.
- Overdue status, if applicable.

Examples:
- Prepare project documentation
- Buy groceries
- Review design changes

For overdue Tasks, display labels such as:
- Overdue by 1 day
- Overdue by 2 days

Completed Tasks should appear visually different and should not show overdue status.

## 4. Task Display Rules

The widget must follow the same Task filtering rules as the My Day screen.

- Display incomplete Tasks planned for today.
- Also display incomplete Tasks from previous days that are overdue.
- Do not display Tasks with future deadline dates.
- Do not display Tasks that are not included in Today's Plan.
- Completed Tasks should follow the same visibility rules as My Day.

Do not create separate filtering or overdue calculation logic for the widget.

Reuse the existing My Day business logic wherever possible.

## 5. Widget Interaction

### Complete a Task
- Users should be able to mark a Task as completed directly from the widget.
- Update the existing Task completion status in the local database.
- The widget should refresh after the update.
- The My Day screen should show the updated status when the app is opened.

### Open DoNext
- Tapping the widget header should open the DoNext app.
- Tapping a Task should open the My Day screen.
- If practical, tapping a Task should open or focus that Task within My Day.

### View All
- If more Tasks exist than the widget can display, show a `View All` option.
- Tapping it should open the My Day screen.

## 6. Widget Sizes and Layout

Support Android widget resizing.

### Small Widget
- Show the Today's Tasks heading.
- Show completion progress.
- Show a limited number of Tasks based on available space.

### Medium Widget
- Show the heading and completion progress.
- Show more Tasks than the small widget.
- Show overdue labels when space allows.

### Large Widget
- Show the heading and completion progress.
- Show as many Tasks as reasonably fit.
- Show overdue labels and priority where space allows.
- Show `View All` when additional Tasks are available.

The widget must adapt its layout to the available space without clipping or overlapping content.

## 7. Data and Refresh Behaviour

- Use the existing local SQLDelight database.
- Do not introduce a backend, REST API, Firebase or cloud database.
- Do not duplicate Task or Journey data.
- Use the existing Task completion and My Day business logic.
- Refresh the widget when:
    - A Task is added to Today's Plan.
    - A Task is completed.
    - A Task is deleted.
    - A Task deadline is changed.
    - A Task is moved into or out of Today's Plan.
    - The local date changes.

The widget should also refresh when DoNext is opened, so it can show the latest available data.

Handle empty and loading states appropriately.

### Empty State

When there are no Tasks to display:

**Nothing planned for today**

Add a Task to start planning your day.

Tapping the empty widget should open DoNext.

## 8. Technical Requirements

- Android Home Screen Widget only for the initial implementation.
- Use the existing Kotlin Multiplatform project structure.
- Use Android's supported widget implementation approach, such as Jetpack Glance, if compatible with the existing project.
- Read data from the existing local SQLDelight database.
- Reuse shared business logic for My Day filtering and overdue calculations.
- Keep Android-specific widget code in the Android platform module.
- Follow the existing Clean Architecture and MVI principles where applicable.
- Keep the implementation lightweight and avoid unnecessary dependencies.

## 9. Out of Scope

Do not implement:
- iOS widgets.
- Backend or cloud sync.
- Login or registration.
- New Task management features.
- New notification functionality.
- A separate database for widget data.
- AI functionality inside the widget.

## 10. Acceptance Criteria

The feature is complete when:

1. Users can add the DoNext widget to their Android home screen.
2. The widget displays the same eligible Tasks as My Day.
3. Task titles and completion progress are displayed correctly.
4. Overdue Tasks show the correct overdue days.
5. Users can complete Tasks directly from the widget.
6. Changes made in the app are reflected in the widget.
7. Changes made in the widget are reflected in the app.
8. Small, medium and large widget sizes work correctly.
9. Empty state works correctly.
10. The widget continues to work using local data without an internet connection.