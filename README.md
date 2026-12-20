# Task Manager

A console-based Java app for keeping a daily to-do list — add tasks, see what is pending and what is done, and mark tasks complete as you finish them.

**Status: Week 6 project, in progress (Day 3 of 7 done).**

## Features (so far)
- Add a task with a title and an optional description; every task gets a stable numeric id and a creation timestamp
- List all tasks, only the pending ones, or only the completed ones
- Mark a task complete (the completion time is recorded) or reopen it if it was closed by mistake
- The menu header always shows the total / pending / done / overdue counts
- Every task has a priority — Low, Medium or High (Medium if you just press Enter); `1`/`2`/`3` and `low`/`medium`/`high` are all accepted, anything else asks again
- Optional due date in `yyyy-MM-dd` form, with a clear retry message for invalid dates
- Overdue view (menu option 7): open tasks past their due date, oldest deadline first; the menu header also shows the overdue count, and a task due today is labelled "due today"
- Every task has a category — General, Study, Work, Personal or Health (General if you just press Enter); numbers and names are both accepted, anything else asks again
- Search by keyword (menu option 8): case-insensitive match across the title, description and category name
- By-category view (menu option 9): shows the count in every category first, then lists the one you pick
- Sorted view (menu option 10): by due date (earliest first, no due date last), by priority (High first) or newest first, with tie-breakers so the order is stable
- Blank titles are rejected in the `Task` constructor, so an empty task can never enter the list
- If input ends at the menu, the app exits cleanly instead of crashing

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Task model, add / list tasks, mark complete and reopen ✅ |
| 2 | Priorities (Low / Medium / High) and due dates, with an overdue view ✅ |
| 3 | Categories, search by keyword, and sorting (due date / priority / newest) ✅ |
| 4 | Save and load tasks from a CSV file |
| 5 | Edit and delete tasks, stronger input validation, cleaner menu |
| 6 | Productivity summary: completion rate, tasks done today / this week, upcoming deadlines |
| 7 | Final polish, sample task list, complete README |

## Concepts used
Classes and objects, enums (`Priority` with a label and a sorting weight, `Category`, and `TaskSort` — each parsed from `1`/`low`-style input), `ArrayList`, switch expressions, `Scanner` input with end-of-input handling, `LocalDate` / `LocalDateTime` with `DateTimeFormatter` for display, `Comparator` chains with `nullsLast` and tie-breakers for the overdue and sorted views, case-insensitive keyword matching on the `Task` itself, streams for the pending/done/overdue and per-category counts, and validation (positive id, non-blank title) inside the `Task` constructor so invalid tasks cannot be created.

## How to run
```bash
javac Task.java Priority.java Category.java TaskSort.java TaskApp.java
java TaskApp
```

## Example session
```text
===== Task Manager =====

Tasks: 0 total | 0 pending | 0 done | 0 overdue
1. Add a task
2. List all tasks
3. List pending tasks
4. List completed tasks
5. Mark a task complete
6. Reopen a completed task
7. List overdue tasks
8. Search tasks by keyword
9. List tasks by category
10. List tasks sorted (due date / priority / newest)
11. Exit
Choose an option: 1
Task title: Revise Cyber Security notes
Description (press Enter to skip): Sessions 1-45, focus on cryptography
Category - 1 General, 2 Study, 3 Work, 4 Personal, 5 Health (press Enter for General): study
Priority - 1 Low, 2 Medium, 3 High (press Enter for Medium): 3
Due date yyyy-MM-dd (press Enter for none): 2026-12-21
Added task #1: Revise Cyber Security notes [Study]
```
