# Task Manager

A console-based Java app for keeping a daily to-do list — add tasks, see what is pending and what is done, and mark tasks complete as you finish them.

**Status: Week 6 project, in progress (Day 1 of 7 done).**

## Features (so far)
- Add a task with a title and an optional description; every task gets a stable numeric id and a creation timestamp
- List all tasks, only the pending ones, or only the completed ones
- Mark a task complete (the completion time is recorded) or reopen it if it was closed by mistake
- The menu header always shows the total / pending / done counts
- Blank titles are rejected in the `Task` constructor, so an empty task can never enter the list
- If input ends at the menu, the app exits cleanly instead of crashing

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Task model, add / list tasks, mark complete and reopen ✅ |
| 2 | Priorities (Low / Medium / High) and due dates, with an overdue view |
| 3 | Categories, search by keyword, and sorting (due date / priority / newest) |
| 4 | Save and load tasks from a CSV file |
| 5 | Edit and delete tasks, stronger input validation, cleaner menu |
| 6 | Productivity summary: completion rate, tasks done today / this week, upcoming deadlines |
| 7 | Final polish, sample task list, complete README |

## Concepts used
Classes and objects, `ArrayList`, switch expressions, `Scanner` input with end-of-input handling, `LocalDateTime` with a `DateTimeFormatter` for display, streams for the pending/done counts, and validation (positive id, non-blank title) inside the `Task` constructor so invalid tasks cannot be created.

## How to run
```bash
javac Task.java TaskApp.java
java TaskApp
```

## Example session
```text
===== Task Manager =====

Tasks: 0 total | 0 pending | 0 done
1. Add a task
2. List all tasks
3. List pending tasks
4. List completed tasks
5. Mark a task complete
6. Reopen a completed task
7. Exit
Choose an option: 1
Task title: Revise Cyber Security notes
Description (press Enter to skip): Sessions 1-45, focus on cryptography
Added task #1: Revise Cyber Security notes
```
