import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Built-in sample task list (Week 6 project, Day 7).
 *
 * <p>Ten everyday student tasks spread across every category and
 * priority, so each view has something to show on the very first
 * run: one task is overdue, two are due today, several fall inside
 * the next seven days, one has no due date at all, and two are
 * already completed (one of them today) so the productivity
 * summary starts with real numbers instead of zeroes.</p>
 *
 * <p>Every date is relative to the {@code today} passed in, never
 * hard-coded, so the sample list looks the same whenever the app
 * is first run. {@link TaskApp} loads this list only when no
 * {@code tasks.csv} exists yet, then saves it to that file; from
 * then on the file is the source of truth and deleting every task
 * stays deleted.</p>
 */
public final class SampleData {

    private SampleData() {
        // Utility class — no instances.
    }

    /** Returns a fresh, mutable copy of the sample tasks for {@code today}. */
    public static List<Task> create(LocalDate today) {
        List<Task> tasks = new ArrayList<>();

        tasks.add(pending(1, "Revise Java collections notes",
                "ArrayList, HashSet and HashMap with one example each",
                Category.STUDY, Priority.HIGH, today, today.minusDays(2)));
        tasks.add(pending(2, "Finish DBMS assignment",
                "Normalisation questions 1 to 5",
                Category.STUDY, Priority.HIGH, today.plusDays(2),
                today.minusDays(1)));
        tasks.add(pending(3, "Push weekly project update",
                "Commit today's feature and refresh the README",
                Category.WORK, Priority.MEDIUM, today.plusDays(1), today));
        tasks.add(pending(4, "Morning walk for 20 minutes", "",
                Category.HEALTH, Priority.LOW, today, today.minusDays(3)));
        tasks.add(pending(5, "Buy a new notebook",
                "Ruled, 200 pages, for Discrete Structures",
                Category.PERSONAL, Priority.LOW, null, today.minusDays(1)));
        tasks.add(pending(6, "Call home", "",
                Category.PERSONAL, Priority.MEDIUM, today.plusDays(3),
                today));
        tasks.add(pending(7, "Read \"Clean Code\", chapter 1",
                "Note down three naming rules to follow",
                Category.STUDY, Priority.MEDIUM, today.plusDays(5),
                today.minusDays(2)));
        tasks.add(completed(8, "Plan today's study session",
                "Two hours: Java first, then DBMS revision",
                Category.GENERAL, Priority.MEDIUM, today,
                today.minusDays(1), today.atTime(9, 0)));
        tasks.add(pending(9, "Submit lab record",
                "Front End Engineering lab file, signed pages only",
                Category.STUDY, Priority.HIGH, today.minusDays(1),
                today.minusDays(4)));
        tasks.add(completed(10, "Drink 3 litres of water", "",
                Category.HEALTH, Priority.MEDIUM, today.minusDays(1),
                today.minusDays(2), today.minusDays(1).atTime(21, 30)));

        return tasks;
    }

    private static Task pending(int id, String title, String description,
                                Category category, Priority priority,
                                LocalDate dueDate, LocalDate createdOn) {
        return new Task(id, title, description, category, priority, dueDate,
                createdOn.atTime(10, 0), false, null);
    }

    private static Task completed(int id, String title, String description,
                                  Category category, Priority priority,
                                  LocalDate dueDate, LocalDate createdOn,
                                  LocalDateTime completedAt) {
        return new Task(id, title, description, category, priority, dueDate,
                createdOn.atTime(10, 0), true, completedAt);
    }
}
