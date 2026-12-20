import java.util.Comparator;

/**
 * The ways the task list can be ordered.
 *
 * <p>Each order is a {@link Comparator} with sensible tie-breakers,
 * so equal tasks never shuffle around between runs:</p>
 * <ul>
 *   <li>Due date — earliest deadline first, tasks with no due date
 *       last, then higher priority first.</li>
 *   <li>Priority — High before Medium before Low, then earliest
 *       deadline first.</li>
 *   <li>Newest — most recently created first.</li>
 * </ul>
 */
public enum TaskSort {

    DUE_DATE("Due date (earliest first)"),
    PRIORITY("Priority (highest first)"),
    NEWEST("Newest first");

    private final String label;

    TaskSort(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public Comparator<Task> comparator() {
        return switch (this) {
            case DUE_DATE -> Comparator
                    .comparing(Task::getDueDate,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(priorityDescending())
                    .thenComparingInt(Task::getId);
            case PRIORITY -> priorityDescending()
                    .thenComparing(Task::getDueDate,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparingInt(Task::getId);
            case NEWEST -> Comparator
                    .comparing(Task::getCreatedAt).reversed()
                    .thenComparing(Comparator.comparingInt(Task::getId).reversed());
        };
    }

    private static Comparator<Task> priorityDescending() {
        return Comparator.comparingInt(
                (Task t) -> t.getPriority().weight()).reversed();
    }

    /**
     * Parses user input such as "1", "due", "priority" or "newest"
     * (any case). Returns null when the input names no order, so the
     * caller can ask again instead of guessing.
     */
    public static TaskSort fromInput(String input) {
        if (input == null) {
            return null;
        }
        return switch (input.trim().toLowerCase()) {
            case "1", "d", "due", "due date", "deadline" -> DUE_DATE;
            case "2", "p", "priority" -> PRIORITY;
            case "3", "n", "new", "newest" -> NEWEST;
            default -> null;
        };
    }
}
