import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Productivity numbers for the task list (Day 6).
 *
 * <p>Everything here is a pure calculation over the task list and a
 * given "today", with no printing and no input. Passing the date in
 * (instead of reading the clock inside) keeps the numbers easy to
 * check: the same list and the same date always give the same
 * summary.</p>
 *
 * <p>"This week" means the calendar week from Monday to Sunday that
 * contains today, so a task finished on Monday still counts on
 * Friday, and the count resets on the next Monday.</p>
 */
public final class TaskStats {

    /** How far ahead the upcoming-deadlines list looks, in days. */
    public static final int UPCOMING_DAYS = 7;

    private TaskStats() {
    }

    /** Done / total for one category. */
    public record CategoryStat(Category category, long done, long total) {
    }

    /** Every number the productivity summary shows. */
    public record Summary(
            long total,
            long pending,
            long done,
            long overdue,
            long dueToday,
            long doneToday,
            long doneThisWeek,
            LocalDate weekStart,
            LocalDate weekEnd,
            List<CategoryStat> byCategory,
            List<Task> upcoming) {

        /** Percentage of tasks completed, 0 when there are none. */
        public double completionRatePercent() {
            return total == 0 ? 0.0 : done * 100.0 / total;
        }
    }

    /** Computes the full summary for {@code tasks} as of {@code today}. */
    public static Summary summarize(List<Task> tasks, LocalDate today) {
        long done = tasks.stream().filter(Task::isCompleted).count();
        long overdue = tasks.stream()
                .filter(task -> task.isOverdueOn(today)).count();
        long dueToday = tasks.stream()
                .filter(task -> !task.isCompleted()
                        && today.equals(task.getDueDate()))
                .count();

        LocalDate weekStart = today.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = weekStart.plusDays(6);

        long doneToday = 0;
        long doneThisWeek = 0;
        for (Task task : tasks) {
            if (!task.isCompleted() || task.getCompletedAt() == null) {
                continue;
            }
            LocalDate finishedOn = task.getCompletedAt().toLocalDate();
            if (finishedOn.equals(today)) {
                doneToday++;
            }
            if (!finishedOn.isBefore(weekStart)
                    && !finishedOn.isAfter(weekEnd)) {
                doneThisWeek++;
            }
        }

        List<CategoryStat> byCategory = new ArrayList<>();
        for (Category category : Category.values()) {
            long categoryTotal = tasks.stream()
                    .filter(task -> task.getCategory() == category).count();
            if (categoryTotal == 0) {
                continue;
            }
            long categoryDone = tasks.stream()
                    .filter(task -> task.getCategory() == category
                            && task.isCompleted())
                    .count();
            byCategory.add(new CategoryStat(
                    category, categoryDone, categoryTotal));
        }

        return new Summary(
                tasks.size(),
                tasks.size() - done,
                done,
                overdue,
                dueToday,
                doneToday,
                doneThisWeek,
                weekStart,
                weekEnd,
                List.copyOf(byCategory),
                upcomingDeadlines(tasks, today));
    }

    /**
     * Open tasks due from today up to {@link #UPCOMING_DAYS} days
     * ahead (both ends included), earliest deadline first; tasks
     * sharing a deadline put the higher priority first. Overdue
     * tasks are not "upcoming" — they have their own view.
     */
    public static List<Task> upcomingDeadlines(List<Task> tasks, LocalDate today) {
        LocalDate lastDay = today.plusDays(UPCOMING_DAYS);
        List<Task> upcoming = new ArrayList<>();
        for (Task task : tasks) {
            LocalDate due = task.getDueDate();
            if (!task.isCompleted() && due != null
                    && !due.isBefore(today) && !due.isAfter(lastDay)) {
                upcoming.add(task);
            }
        }
        upcoming.sort(Comparator.comparing(Task::getDueDate)
                .thenComparing(Comparator.comparingInt(
                        (Task task) -> task.getPriority().weight()).reversed())
                .thenComparingInt(Task::getId));
        return List.copyOf(upcoming);
    }

    /** Open tasks at one priority, for the pending breakdown. */
    public static long pendingWithPriority(List<Task> tasks, Priority priority) {
        return tasks.stream()
                .filter(task -> !task.isCompleted()
                        && task.getPriority() == priority)
                .count();
    }

    /**
     * A ten-block progress bar for a percentage, e.g.
     * {@code [#####-----]} for 50%. The filled count rounds to the
     * nearest block, so 95% and above shows a full bar.
     */
    public static String progressBar(double percent) {
        int filled = (int) Math.round(
                Math.max(0.0, Math.min(100.0, percent)) / 10.0);
        return "[" + "#".repeat(filled) + "-".repeat(10 - filled) + "]";
    }
}
