PlanIt — Java Swing To-Do & Task Manager

PlanIt is a modern, responsive, and visually polished desktop To-Do List application built entirely in Java Swing. It features local database persistence, task categorization, priority-level badging, full-text dynamic search, smart sorting, and an intuitive live dashboard tracking task completion statistics.

Key Features

✨ Modern UI Design: Crafted using standard Java Swing components layered with custom flat-palette color tokens, rounded card designs, and dynamic UI states.

💾 Automatic Persistence: All tasks are automatically written to a local serialized file (tasks.dat) on changes (adding, toggling, or deleting).

📊 Real-time Dashboard: Interactive top-header panel boasting dynamic text statistics and an animated progress bar indicating your completion percentage.

🔍 Instant Search & Filter:

Filter tasks by Status (All, Active, Completed) or Category (Work, Personal, Shopping, etc.).

Search dynamically with continuous key-listener support.

↕️ Smart Sorting: Re-arrange your task workspace on-the-fly by Creation Date, Due Date, or Priority weight.

⚡ Modal Task Creator: Simple, user-friendly form dialog equipped with date parsing validation and fields for titles, custom descriptions, priorities, categories, and due dates.

Technical Specifications

Language: Java 8 (or higher)

GUI Toolkit: Java Swing & AWT

Look and Feel: Native OS system-matching layout wrapper (UIManager.getSystemLookAndFeelClassName())

Storage Layer: Local Object Serialization (ObjectOutputStream & ObjectInputStream)

Theme Palette:

Slate Blue: #2C3E50 (Primary Header)

Bright Blue: #3498DB (Accent/Buttons)

Emerald Green: #2ECC71 (Success/Completion)

Alizarin Red: #E74C3C (High Priority/Deletion)

Sunflower Yellow: #F1C40F (Medium Priority)

Light Grey: #F5F6FA (Window Background)

Setup & Running the Application

Prerequisites

Make sure you have the Java Development Kit (JDK 8 or higher) installed on your system. You can verify this by running:

java -version


Installation & Execution

Save the Source Code:
Ensure you have the ToDoApp.java file in your active workspace directory.

Compile the Code:
Open your terminal/command prompt, navigate to the folder containing ToDoApp.java, and run:

javac ToDoApp.java


Run the Application:
Execute the compiled class file:

java ToDoApp


Application Structure Explained

The code is contained entirely in ToDoApp.java to make it modular and easy to manage in standalone execution environments.

ToDoApp (Main Class): Configures the core system frame, main layout panels, action listeners, dialog builders, and filter routines.

Task: The serializable model class managing task metadata. It keeps track of unique UUIDs, creation timestamps, user completion flags, and details like titles, categories, priorities, and deadlines.

I/O Engine: Methods saveTasks() and loadTasks() handle reading and writing to the local tasks.dat binary file. If no previous session file is detected, it automatically populates the dashboard with onboarding mock-up tasks.

License

This project is open-source and free to adapt, modify, and build upon. Happy planning! 🚀
