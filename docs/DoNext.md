

[**Why We Are Building This App	1**](#why-we-are-building-this-app)

[**Tech Stack	1**](#tech-stack)

[Development tools	1](#development-tools)

[**What We Are Building	2**](#what-we-are-building)

[Journeys	2](#journeys)

[Tasks	2](#tasks)

[**Notifications	2**](#notifications)

[**Screens	2**](#screens)

[My Day Screen	2](#my-day-screen)

[Journey Screen	2](#journey-screen)

[**Instructions for the AI Coding Agent	3**](#instructions-for-the-ai-coding-agent)

# **Why We Are Building This App** {#why-we-are-building-this-app}

People often struggle to complete the things they plan to do.  
Common problems include:

* People forget tasks or important things they need to do.  
* Some tasks are not clear. People may not know exactly where to start. We use AI to make unclear to clear and if any clarification needed then AI need to ask user and clarify it to make unclear tasks to clear tasks.

# **Tech Stack** {#tech-stack}

Programming Language: Kotlin(KMP)  
UI: Jetpack Compose(Android), Swift UI(IOS)  
Database: SQLDelight  
Dependency Injection: Koin  
Async operations: Kotlin Coroutines \+ Flow   
Navigation: Compose Navigation (Android), native SwiftUI navigation 
Architecture: MVVM + Clean Architecture

## **Development tools** {#development-tools}

Source control: Github  
AI coding agent: Codex

# **What We Are Building** {#what-we-are-building}

## **Journeys** {#journeys}

### **Tasks** {#tasks}

# **Notifications** {#notifications}

1. We need to notify the user every day, night or morning to plan for todays task.

# **Screens** {#screens}

The initial app should have three main bottom-navigation tabs:  
\-   My Day  
\-   Journeys  
\-   Settings

##  **My Day Screen** {#my-day-screen}

Purpose: Help users see and complete the tasks they planned for today.  
Main heading: Complete Today's Plan  
Functionality:

1. Show the tasks planned for today.  
2. Group tasks under their Journey name.  
3. Show independent tasks under the default Other Tasks section.  
4. Allow users to mark a task as complete using a checkbox.  
5. Allow users to open a task to see or update its details.  
6. Provide an Add Task action.  
7. Provide an Add Journey action.  
8. Keep the screen clean and focused on the current day's work.

##  **Journey Screen** {#journey-screen}

Purpose: Let users create and manage their longer-term Journeys and tasks.  
Functionality:

1. Show all Journeys.  
2. Allow users to create a Journey.  
3. Allow users to open a Journey and see its tasks.  
4. Allow users to add tasks to an existing Journey at any time.  
5. Allow users to edit or delete a Journey or task.  
6. Show task completion status where useful.

# **Instructions for the AI Coding Agent** {#instructions-for-the-ai-coding-agent}

1. Read this document fully.  
2. Do not change the agreed terminology: use Journey, Task, My Day, Other Tasks.  
3. Android first; iOS later.  
4. Don't assume anything if anything needs clarification, ask it.  
5. It is local version only so we dont need any backend apis like that. App must work offline.

**Dependencies**

1. Install KMP plugin from the marketplace inside Android studio.

