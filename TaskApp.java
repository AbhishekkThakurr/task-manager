import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Console task manager (Week 6 project, Day 1).
 *
 * <p>Day 1 scope: add a task, list tasks (all / pending / completed),
 * mark a task complete, reopen it, and see a small pending-vs-done
 * summary in the menu header. Priorities, due dates, categories,
 * CSV storage and statistics arrive on later days of the build plan.</p>
 */
public class TaskApp {

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public static void main(String[] args) {
        new TaskApp().run();
    }

    private void run() {
        System.out.println("===== Task Manager =====");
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
                    case "7" -> {
                        running = false;
                        System.out.println("Goodbye! Stay on top of your tasks.");
                    }
                    default -> System.out.println("Please choose an option from 1 to 7.");
                }
            }
        }
    }

    private void printMenu() {
        long pending = tasks.stream().filter(t -> !t.isCompleted()).count();
        long done = tasks.size() - pending;
        System.out.println();
        System.out.println("Tasks: " + tasks.size() + " total | "
                + pending + " pending | " + done + " done");
        System.out.println("1. Add a task");
        System.out.println("2. List all tasks");
        System.out.println("3. List pending tasks");
        System.out.println("4. List completed tasks");
        System.out.println("5. Mark a task complete");
        System.out.println("6. Reopen a completed task");
        System.out.println("7. Exit");
        System.out.print("Choose an option: ");
    }

    private void addTask(Scanner scanner) {
        System.out.print("Task title: ");
        String title = readLine(scanner);
        if (title == null) {
            return;
        }
        System.out.print("Description (press Enter to skip): ");
        String description = readLine(scanner);
        if (description == null) {
            return;
        }
        try {
            Task task = new Task(nextId, title, description);
            tasks.add(task);
            nextId++;
            System.out.println("Added task #" + task.getId() + ": " + task.getTitle());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add task: " + e.getMessage());
        }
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
        System.out.print("Enter the task id to " + action + ": ");
        String input = readLine(scanner);
        if (input == null) {
            return null;
        }
        int id;
        try {
            id = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println("That is not a valid task id.");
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

    /** Returns the next line, or null when the input has ended. */
    private String readLine(Scanner scanner) {
        try {
            return scanner.nextLine();
        } catch (NoSuchElementException e) {
            return null;
        }
    }
}
