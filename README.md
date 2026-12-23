# Task Manager

A console-based Java app for keeping a daily to-do list — add tasks, see what is pending and what is done, and mark tasks complete as you finish them.

**Status: Week 6 project, in progress (Day 6 of 7 done).**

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
- Tasks persist in `tasks.csv`: loaded automatically on startup and saved automatically after every add / complete / reopen, with manual save (option 11) and reload (option 12) in the menu
- CSV fields containing commas or quotes are quoted with doubled inner quotes, so titles like `Read "Clean Code", chapter 1` round-trip unchanged; a malformed line is skipped with a warning instead of crashing the load
- Blank titles are rejected in the `Task` constructor, so an empty task can never enter the list
- If input ends at the menu, the app exits cleanly instead of crashing
- Edit a task (menu option 13): press Enter at any prompt to keep the current value, `-` clears the description and `none` clears the due date; the whole edit is validated before anything changes, so a rejected edit never leaves a task half-updated
- Delete a task (menu option 14): shows the task and deletes only on an explicit `yes` — pressing Enter cancels; a deleted id is never reused
- Stronger validation through `InputValidator`, shared by the prompts and the `Task` model: titles up to 120 characters and descriptions up to 500, blank or over-long input is re-asked at the prompt with the exact reason, task ids must be positive whole numbers (Enter cancels the pick), and due dates must be real calendar dates
- The menu is grouped into Manage / View / File, with the original option numbers kept so nothing already learned changes
- Productivity summary (menu option 16, exit stays on 15): completion rate with a ten-block progress bar, tasks done today and this week (Monday to Sunday), due-today and overdue counts, pending tasks by priority, done/total per category, and upcoming deadlines due in the next 7 days (earliest first, higher priority first on a shared date); an empty list gets a friendly message instead of zeroes

## Build plan for the week
| Day | Work |
| --- | --- |
| 1 | Project setup, Task model, add / list tasks, mark complete and reopen ✅ |
| 2 | Priorities (Low / Medium / High) and due dates, with an overdue view ✅ |
| 3 | Categories, search by keyword, and sorting (due date / priority / newest) ✅ |
| 4 | Save and load tasks from a CSV file ✅ |
| 5 | Edit and delete tasks, stronger input validation, cleaner menu ✅ |
| 6 | Productivity summary: completion rate, tasks done today / this week, upcoming deadlines ✅ |
| 7 | Final polish, sample task list, complete README |

## Concepts used
Classes and objects, enums (`Priority` with a label and a sorting weight, `Category`, and `TaskSort` — each parsed from `1`/`low`-style input), `ArrayList`, switch expressions, `Scanner` input with end-of-input handling, `LocalDate` / `LocalDateTime` with `DateTimeFormatter` for display, `Comparator` chains with `nullsLast` and tie-breakers for the overdue and sorted views, case-insensitive keyword matching on the `Task` itself, streams for the pending/done/overdue and per-category counts, file I/O with `Files`/`Path` and a hand-written CSV reader/writer (quoted fields, doubled quotes, malformed-line skipping, a `record` for the load result), validation shared between the prompts and the model through `InputValidator` (positive id, non-blank title, title/description length limits, strict date and yes/no parsing), an atomic `Task.update` that validates every edited field before applying any of them, and `TaskStats` — pure calculations over the task list and a given date (completion rate, done today / this Monday-to-Sunday week, upcoming deadlines in the next 7 days) returning a `record` summary, so the numbers can be checked without running the menu.

## How to run
```bash
javac InputValidator.java Task.java Priority.java Category.java TaskSort.java TaskCsv.java TaskStats.java TaskApp.java
java TaskApp
```

## Example session
```text
===== Task Manager =====

Tasks: 0 total | 0 pending | 0 done | 0 overdue
-- Manage --
1. Add a task
5. Mark a task complete
6. Reopen a completed task
13. Edit a task
14. Delete a task
-- View --
2. List all tasks
3. List pending tasks
4. List completed tasks
7. List overdue tasks
8. Search tasks by keyword
9. List tasks by category
10. List tasks sorted (due date / priority / newest)
16. Productivity summary
-- File --
11. Save tasks to tasks.csv
12. Load tasks from tasks.csv
15. Exit
Choose an option: 1
Task title: Revise Cyber Security notes
Description (press Enter to skip): Sessions 1-45, focus on cryptography
Category - 1 General, 2 Study, 3 Work, 4 Personal, 5 Health (press Enter for General): study
Priority - 1 Low, 2 Medium, 3 High (press Enter for Medium): 3
Due date yyyy-MM-dd (press Enter for none): 2026-12-21
Added task #1: Revise Cyber Security notes [Study]
```
