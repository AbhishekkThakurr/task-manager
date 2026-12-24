import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Console task manager (Week 6 project, Day 7 — complete).
 *
 * <p>Day 1: add a task, list tasks (all / pending / completed),
 * mark a task complete, reopen it, and see a small pending-vs-done
 * summary in the menu header.</p>
 *
 * <p>Day 2 adds a priority (Low / Medium / High) and an optional due
 * date to every task, plus an overdue view.</p>
 *
 * <p>Day 3 adds a category to every task, keyword search across the
 * title / description / category, a by-category view with counts,
 * and a sorted view (due date, priority or newest first).</p>
 *
 * <p>Day 4 adds CSV storage: tasks load from {@code tasks.csv} on
 * startup, save automatically after every change, and can also be
 * saved or reloaded by hand from the menu.</p>
 *
 * <p>Day 5 adds editing and deleting tasks (delete asks for an
 * explicit yes first), stronger input validation through
 * {@link InputValidator} — blank or over-long titles are re-asked
 * at the prompt instead of failing after every field — and a menu
 * grouped into Manage / View / File.</p>
 *
 * <p>Day 6 adds a productivity summary (option 16): completion
 * rate with a progress bar, tasks finished today and this week
 * (Monday to Sunday), a per-category breakdown, pending counts by
 * priority, and the deadlines coming up in the next seven days.
 * The numbers are computed in {@link TaskStats}; this class only
 * prints them. Exit stays on option 15, so no number already
 * learned changes.</p>
 *
 * <p>Day 7 is the final polish: on the very first run, when no
 * {@code tasks.csv} exists yet, the app starts from the ten sample
 * tasks in {@link SampleData} (dates relative to today, so the
 * overdue, due-today and summary views all have something to show)
 * and saves them to {@code tasks.csv} straight away. Once that file
 * exists it is the only source of truth — an empty file stays empty,
 * so deleting every task never brings the samples back.</p>
 */
public class TaskApp {

    private static final Path DATA_FILE = Path.of("tasks.csv");

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public static void main(String[] args) {
        new TaskApp().run();
    }

    private void run() {
        System.out.println("===== Task Manager =====");
        loadInitialTasks();
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = readLine(scanner);
                if (choice == null) {
                    break; // input ended (EOF) — exit cleanly
                }
                switch (choice.trim()) {
                    case "1" -> addTask(scanner);
                    case "2" -> listTasks(null);
                    case "3" -> listTasks(Boolean.FALSE);
                    case "4" -> listTasks(Boolean.TRUE);
                    case "5" -> completeTask(scanner);
                    case "6" -> reopenTask(scanner);
                    case "7" -> listOverdue();
                    case "8" -> searchTasks(scanner);
                    case "9" -> listByCategory(scanner);
                    case "10" -> listSorted(scanner);
                    case "11" -> saveTasks(true);
                    case "12" -> loadTasks(true);
                    case "13" -> editTask(scanner);
                    case "14" -> deleteTask(scanner);
                    case "16" -> showSummary();
                    case "15" -> {
                        running = false;
                        System.out.println("Goodbye! Stay on top of your tasks.");
                    }
                    default -> System.out.println("Please choose an option from 1 to 16.");
                }
            }
        }
    }

    private void printMenu() {
        long pending = tasks.stream().filter(t -> !t.isCompleted()).count();
        long done = tasks.size() - pending;
        long overdue = tasks.stream().filter(Task::isOverdue).count();
        System.out.println();
        System.out.println("Tasks: " + tasks.size() + " total | "
                + pending + " pending | " + done + " done | "
                + overdue + " overdue");
        System.out.println("-- Manage --");
        System.out.println("1. Add a task");
        System.out.println("5. Mark a task complete");
        System.out.println("6. Reopen a completed task");
        System.out.println("13. Edit a task");
        System.out.println("14. Delete a task");
        System.out.println("-- View --");
        System.out.println("2. List all tasks");
        System.out.println("3. List pending tasks");
        System.out.println("4. List completed tasks");
        System.out.println("7. List overdue tasks");
        System.out.println("8. Search tasks by keyword");
        System.out.println("9. List tasks by category");
        System.out.println("10. List tasks sorted (due date / priority / newest)");
        System.out.println("16. Productivity summary");
        System.out.println("-- File --");
        System.out.println("11. Save tasks to tasks.csv");
        System.out.println("12. Load tasks from tasks.csv");
        System.out.println("15. Exit");
        System.out.print("Choose an option: ");
    }

    private void addTask(Scanner scanner) {
        String title = readTitle(scanner, null);
        if (title == null) {
            return;
        }
        String description = readDescription(scanner, null);
        if (description == null) {
            return;
        }
        Category category = readCategory(scanner);
        if (category == null) {
            return;
        }
        Priority priority = readPriority(scanner);
        if (priority == null) {
            return;
        }
        LocalDate dueDate;
        try {
            dueDate = readDueDate(scanner);
        } catch (EndOfInput e) {
            return;
        }
        try {
            Task task = new Task(nextId, title, description, category, priority, dueDate);
            tasks.add(task);
            nextId++;
            System.out.println("Added task #" + task.getId() + ": " + task.getTitle()
                    + " [" + task.getCategory().label() + "]");
            saveTasks(false);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add task: " + e.getMessage());
        }
    }


    /** Asks for a category; blank means General, null means input ended. */
    private Category readCategory(Scanner scanner) {
        while (true) {
            System.out.print("Category - " + Category.menuText()
                    + " (press Enter for General): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            if (input.isBlank()) {
                return Category.GENERAL;
            }
            Category category = Category.fromInput(input);
            if (category != null) {
                return category;
            }
            System.out.println("Please enter a number from 1 to "
                    + Category.values().length + ", or a category name.");
        }
    }

    /** Keyword search across title, description and category name. */
    private void searchTasks(Scanner scanner) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks yet. Add one with option 1.");
            return;
        }
        System.out.print("Search keyword: ");
        String keyword = readLine(scanner);
        if (keyword == null) {
            return;
        }
        if (keyword.isBlank()) {
            System.out.println("Please type a keyword to search for.");
            return;
        }
        List<Task> matches = new ArrayList<>();
        for (Task task : tasks) {
            if (task.matchesKeyword(keyword)) {
                matches.add(task);
            }
        }
        printTasks("Search results for \"" + keyword.trim() + "\"", matches,
                "No task matches that keyword.");
    }

    /** Shows the count per category, then lists the chosen one. */
    private void listByCategory(Scanner scanner) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks yet. Add one with option 1.");
            return;
        }
        System.out.println();
        System.out.println("Tasks by category:");
        for (Category category : Category.values()) {
            long count = tasks.stream()
                    .filter(t -> t.getCategory() == category).count();
            System.out.println("  " + category.label() + ": " + count);
        }
        Category chosen = readCategory(scanner);
        if (chosen == null) {
            return;
        }
        List<Task> shown = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getCategory() == chosen) {
                shown.add(task);
            }
        }
        printTasks(chosen.label() + " tasks", shown,
                "No tasks in this category yet.");
    }

    /** Lists every task in the order the user picks. */
    private void listSorted(Scanner scanner) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks yet. Add one with option 1.");
            return;
        }
        TaskSort sort = readSort(scanner);
        if (sort == null) {
            return;
        }
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(sort.comparator());
        printTasks("All tasks - " + sort.label(), sorted, "No tasks yet.");
    }

    /** Asks for a sort order; blank means due date, null means input ended. */
    private TaskSort readSort(Scanner scanner) {
        while (true) {
            System.out.print("Sort by - 1 Due date, 2 Priority, 3 Newest "
                    + "(press Enter for Due date): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            if (input.isBlank()) {
                return TaskSort.DUE_DATE;
            }
            TaskSort sort = TaskSort.fromInput(input);
            if (sort != null) {
                return sort;
            }
            System.out.println("Please enter 1, 2, 3, due, priority or newest.");
        }
    }

    /** Prints a headed list, or the empty message when there is none. */
    private void printTasks(String heading, List<Task> shown, String emptyMessage) {
        System.out.println();
        System.out.println("-- " + heading + " (" + shown.size() + ") --");
        if (shown.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Task task : shown) {
            System.out.println(task);
        }
    }

    /** Asks for a priority; blank means Medium, null means input ended. */
    private Priority readPriority(Scanner scanner) {
        while (true) {
            System.out.print("Priority - 1 Low, 2 Medium, 3 High "
                    + "(press Enter for Medium): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            if (input.isBlank()) {
                return Priority.MEDIUM;
            }
            Priority priority = Priority.fromInput(input);
            if (priority != null) {
                return priority;
            }
            System.out.println("Please enter 1, 2, 3, low, medium or high.");
        }
    }

    /** Asks for an optional due date in yyyy-MM-dd form. */
    private LocalDate readDueDate(Scanner scanner) {
        while (true) {
            System.out.print("Due date yyyy-MM-dd (press Enter for none): ");
            String input = readLine(scanner);
            if (input == null) {
                throw new EndOfInput();
            }
            if (input.isBlank()) {
                return null;
            }
            LocalDate parsed = InputValidator.parseDueDate(input);
            if (parsed != null) {
                return parsed;
            }
            System.out.println("That is not a valid date. "
                    + "Use yyyy-MM-dd, for example 2026-12-30.");
        }
    }

    /** Open tasks whose due date has passed, oldest deadline first. */
    private void listOverdue() {
        List<Task> overdue = new ArrayList<>();
        for (Task task : tasks) {
            if (task.isOverdue()) {
                overdue.add(task);
            }
        }
        overdue.sort(Comparator.comparing(Task::getDueDate)
                .thenComparing(Comparator.comparingInt(
                        (Task t) -> t.getPriority().weight()).reversed()));
        System.out.println();
        System.out.println("-- Overdue tasks (" + overdue.size() + ") --");
        if (overdue.isEmpty()) {
            System.out.println("Nothing overdue. Well done!");
            return;
        }
        for (Task task : overdue) {
            System.out.println(task);
        }
    }

    /** Signals that input ended in the middle of adding a task. */
    private static class EndOfInput extends RuntimeException {
    }

    /** @param completedFilter null = all, FALSE = pending only, TRUE = done only */
    private void listTasks(Boolean completedFilter) {
        List<Task> shown = new ArrayList<>();
        for (Task task : tasks) {
            if (completedFilter == null || task.isCompleted() == completedFilter) {
                shown.add(task);
            }
        }
        String heading = completedFilter == null ? "All tasks"
                : completedFilter ? "Completed tasks" : "Pending tasks";
        System.out.println();
        System.out.println("-- " + heading + " (" + shown.size() + ") --");
        if (shown.isEmpty()) {
            System.out.println(completedFilter == null
                    ? "No tasks yet. Add one with option 1."
                    : "Nothing here yet.");
            return;
        }
        for (Task task : shown) {
            System.out.println(task);
        }
    }

    private void completeTask(Scanner scanner) {
        Task task = pickTask(scanner, "complete");
        if (task == null) {
            return;
        }
        if (task.markCompleted()) {
            System.out.println("Done: #" + task.getId() + " " + task.getTitle());
            saveTasks(false);
        } else {
            System.out.println("Task #" + task.getId() + " is already completed.");
        }
    }

    private void reopenTask(Scanner scanner) {
        Task task = pickTask(scanner, "reopen");
        if (task == null) {
            return;
        }
        if (task.reopen()) {
            System.out.println("Reopened: #" + task.getId() + " " + task.getTitle());
            saveTasks(false);
        } else {
            System.out.println("Task #" + task.getId() + " is not completed yet.");
        }
    }

    private Task pickTask(Scanner scanner, String action) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks yet. Add one with option 1.");
            return null;
        }
        listTasks(null);
        System.out.print("Enter the task id to " + action
                + " (press Enter to cancel): ");
        String input = readLine(scanner);
        if (input == null || input.isBlank()) {
            return null;
        }
        int id = InputValidator.parseTaskId(input);
        if (id < 0) {
            System.out.println("That is not a valid task id. "
                    + "Enter the positive number shown before the title.");
            return null;
        }
        for (Task task : tasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        System.out.println("No task with id #" + id + ".");
        return null;
    }

    /**
     * Asks for a title until it passes validation. When
     * {@code current} is given (edit flow), pressing Enter keeps it.
     * Returns null only when input ends.
     */
    private String readTitle(Scanner scanner, String current) {
        while (true) {
            System.out.print(current == null ? "Task title: "
                    : "New title (press Enter to keep \"" + current + "\"): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            if (current != null && input.isBlank()) {
                return current;
            }
            String error = InputValidator.titleError(input);
            if (error == null) {
                return input.trim();
            }
            System.out.println(error + " Please try again.");
        }
    }

    /**
     * Asks for a description until it fits the limit. In the edit
     * flow Enter keeps the current text and "-" clears it.
     */
    private String readDescription(Scanner scanner, String current) {
        while (true) {
            System.out.print(current == null
                    ? "Description (press Enter to skip): "
                    : "New description (press Enter to keep, - to clear): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            if (current != null && input.isBlank()) {
                return current;
            }
            if (current != null && input.trim().equals("-")) {
                return "";
            }
            String error = InputValidator.descriptionError(input);
            if (error == null) {
                return input.trim();
            }
            System.out.println(error + " Please try again.");
        }
    }

    /**
     * Edits one task field by field. Enter keeps the current value
     * at every prompt, "none" clears the due date, and nothing is
     * changed until every answer is in — {@code Task.update}
     * validates the whole set before applying it.
     */
    private void editTask(Scanner scanner) {
        Task task = pickTask(scanner, "edit");
        if (task == null) {
            return;
        }
        System.out.println("Editing #" + task.getId() + ": " + task.getTitle());
        String title = readTitle(scanner, task.getTitle());
        if (title == null) {
            return;
        }
        String description = readDescription(scanner, task.getDescription());
        if (description == null) {
            return;
        }
        Category category = readCategoryKeeping(scanner, task.getCategory());
        if (category == null) {
            return;
        }
        Priority priority = readPriorityKeeping(scanner, task.getPriority());
        if (priority == null) {
            return;
        }
        LocalDate dueDate;
        try {
            dueDate = readDueDateKeeping(scanner, task.getDueDate());
        } catch (EndOfInput e) {
            return;
        }
        try {
            task.update(title, description, category, priority, dueDate);
            System.out.println("Updated task #" + task.getId() + ": "
                    + task.getTitle() + " [" + task.getCategory().label() + "]");
            saveTasks(false);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not edit task: " + e.getMessage());
        }
    }

    /** Category prompt for editing: Enter keeps the current one. */
    private Category readCategoryKeeping(Scanner scanner, Category current) {
        while (true) {
            System.out.print("Category - " + Category.menuText()
                    + " (press Enter to keep " + current.label() + "): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            if (input.isBlank()) {
                return current;
            }
            Category category = Category.fromInput(input);
            if (category != null) {
                return category;
            }
            System.out.println("Please enter a number from 1 to "
                    + Category.values().length + ", or a category name.");
        }
    }

    /** Priority prompt for editing: Enter keeps the current one. */
    private Priority readPriorityKeeping(Scanner scanner, Priority current) {
        while (true) {
            System.out.print("Priority - 1 Low, 2 Medium, 3 High "
                    + "(press Enter to keep " + current.label() + "): ");
            String input = readLine(scanner);
            if (input == null) {
                return null;
            }
            if (input.isBlank()) {
                return current;
            }
            Priority priority = Priority.fromInput(input);
            if (priority != null) {
                return priority;
            }
            System.out.println("Please enter 1, 2, 3, low, medium or high.");
        }
    }

    /**
     * Due-date prompt for editing: Enter keeps the current date,
     * "none" (or "-") clears it, otherwise yyyy-MM-dd sets a new one.
     */
    private LocalDate readDueDateKeeping(Scanner scanner, LocalDate current) {
        while (true) {
            System.out.print("Due date yyyy-MM-dd (press Enter to keep "
                    + (current == null ? "none" : current)
                    + ", type none to clear): ");
            String input = readLine(scanner);
            if (input == null) {
                throw new EndOfInput();
            }
            if (input.isBlank()) {
                return current;
            }
            String answer = input.trim().toLowerCase();
            if (answer.equals("none") || answer.equals("-")) {
                return null;
            }
            LocalDate parsed = InputValidator.parseDueDate(input);
            if (parsed != null) {
                return parsed;
            }
            System.out.println("That is not a valid date. "
                    + "Use yyyy-MM-dd, for example 2026-12-30.");
        }
    }

    /**
     * Deletes one task after an explicit yes. Pressing Enter (or
     * anything that is not y/yes) cancels, and the deleted id is
     * never reused because nextId only ever moves forward.
     */
    private void deleteTask(Scanner scanner) {
        Task task = pickTask(scanner, "delete");
        if (task == null) {
            return;
        }
        System.out.println(task);
        System.out.print("Delete task #" + task.getId() + " \""
                + task.getTitle() + "\"? Type yes to confirm: ");
        String answer = readLine(scanner);
        if (!InputValidator.isYes(answer)) {
            System.out.println("Delete cancelled. Task #" + task.getId()
                    + " was kept.");
            return;
        }
        tasks.remove(task);
        System.out.println("Deleted task #" + task.getId() + ": "
                + task.getTitle());
        saveTasks(false);
    }

    /**
     * Productivity summary (Day 6): completion rate, work finished
     * today and this week, where the pending tasks sit, and the
     * deadlines due in the next seven days.
     */
    private void showSummary() {
        LocalDate today = LocalDate.now();
        TaskStats.Summary summary = TaskStats.summarize(tasks, today);
        System.out.println();
        System.out.println("-- Productivity summary --");
        if (summary.total() == 0) {
            System.out.println("No tasks yet. Add one with option 1, "
                    + "then check back here.");
            return;
        }
        System.out.printf("Completion: %s %.1f%% (%d of %d done, %d pending)%n",
                TaskStats.progressBar(summary.completionRatePercent()),
                summary.completionRatePercent(),
                summary.done(), summary.total(), summary.pending());
        System.out.println("Done today: " + summary.doneToday()
                + " | Done this week (" + summary.weekStart()
                + " to " + summary.weekEnd() + "): "
                + summary.doneThisWeek());
        System.out.println("Due today: " + summary.dueToday()
                + " | Overdue: " + summary.overdue());
        System.out.println("Pending by priority: High "
                + TaskStats.pendingWithPriority(tasks, Priority.HIGH)
                + ", Medium "
                + TaskStats.pendingWithPriority(tasks, Priority.MEDIUM)
                + ", Low "
                + TaskStats.pendingWithPriority(tasks, Priority.LOW));
        System.out.println("By category (done / total):");
        for (TaskStats.CategoryStat stat : summary.byCategory()) {
            System.out.println("  " + stat.category().label() + ": "
                    + stat.done() + " / " + stat.total());
        }
        System.out.println("Upcoming deadlines (next "
                + TaskStats.UPCOMING_DAYS + " days): "
                + summary.upcoming().size());
        if (summary.upcoming().isEmpty()) {
            System.out.println("  Nothing due in the next "
                    + TaskStats.UPCOMING_DAYS + " days.");
        }
        for (Task task : summary.upcoming()) {
            System.out.println("  " + task.getDueDate() + "  #"
                    + task.getId() + " " + task.getTitle()
                    + " [" + task.getCategory().label()
                    + " | " + task.getPriority().label() + " priority]"
                    + (task.getDueDate().equals(today) ? " (due today)" : ""));
        }
    }

    /**
     * Saves every task to tasks.csv. Automatic saves stay quiet on
     * success; a failed save always says so, so work is never lost
     * silently.
     */
    private void saveTasks(boolean announce) {
        try {
            TaskCsv.save(DATA_FILE, tasks);
            if (announce) {
                System.out.println("Saved " + tasks.size() + " task(s) to "
                        + DATA_FILE + ".");
            }
        } catch (IOException e) {
            System.out.println("Could not save tasks: " + e.getMessage());
        }
    }

    /**
     * Startup load. With no tasks.csv yet (first run) the sample
     * list is loaded and saved, so a new user sees every view
     * working immediately; with a file present — even an empty
     * one — the file alone decides what loads.
     */
    private void loadInitialTasks() {
        if (Files.exists(DATA_FILE)) {
            loadTasks(false);
            return;
        }
        tasks.clear();
        tasks.addAll(SampleData.create(LocalDate.now()));
        nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
        System.out.println("No " + DATA_FILE + " yet, so " + tasks.size()
                + " sample task(s) were loaded to get you started.");
        saveTasks(false);
    }

    /**
     * Replaces the in-memory list with the tasks in tasks.csv and
     * moves nextId past the highest loaded id, so new tasks never
     * reuse an old id.
     */
    private void loadTasks(boolean announce) {
        try {
            TaskCsv.LoadResult result = TaskCsv.load(DATA_FILE);
            tasks.clear();
            tasks.addAll(result.tasks());
            nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
            if (announce || !tasks.isEmpty()) {
                System.out.println("Loaded " + tasks.size() + " task(s) from "
                        + DATA_FILE + ".");
            }
            if (result.skippedLines() > 0) {
                System.out.println("Skipped " + result.skippedLines()
                        + " malformed line(s) in " + DATA_FILE + ".");
            }
        } catch (IOException e) {
            System.out.println("Could not load tasks: " + e.getMessage());
        }
    }

    /** Returns the next line, or null when the input has ended. */
    private String readLine(Scanner scanner) {
        try {
            return scanner.nextLine();
        } catch (NoSuchElementException e) {
            return null;
        }
    }
}
