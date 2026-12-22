import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * One task in the task manager.
 *
 * <p>A task has a stable numeric id, a title, an optional description,
 * a category, a priority, an optional due date, a creation time and a
 * completion flag. The title is validated in the constructor, so a
 * blank task can never enter the list.</p>
 */
public class Task {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
    private static final DateTimeFormatter DUE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final int id;
    private String title;
    private String description;
    private Category category;
    private Priority priority;
    private LocalDate dueDate;
    private final LocalDateTime createdAt;
    private boolean completed;
    private LocalDateTime completedAt;

    public Task(int id, String title, String description) {
        this(id, title, description, Category.GENERAL, Priority.MEDIUM, null,
                LocalDateTime.now(), false, null);
    }

    public Task(int id, String title, String description,
                Priority priority, LocalDate dueDate) {
        this(id, title, description, Category.GENERAL, priority, dueDate,
                LocalDateTime.now(), false, null);
    }

    public Task(int id, String title, String description,
                Category category, Priority priority, LocalDate dueDate) {
        this(id, title, description, category, priority, dueDate,
                LocalDateTime.now(), false, null);
    }

    public Task(int id, String title, String description,
                LocalDateTime createdAt, boolean completed, LocalDateTime completedAt) {
        this(id, title, description, Category.GENERAL, Priority.MEDIUM, null,
                createdAt, completed, completedAt);
    }

    public Task(int id, String title, String description,
                Priority priority, LocalDate dueDate,
                LocalDateTime createdAt, boolean completed, LocalDateTime completedAt) {
        this(id, title, description, Category.GENERAL, priority, dueDate,
                createdAt, completed, completedAt);
    }

    public Task(int id, String title, String description,
                Category category, Priority priority, LocalDate dueDate,
                LocalDateTime createdAt, boolean completed, LocalDateTime completedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("Task id must be positive.");
        }
        this.id = id;
        setTitle(title);
        setDescription(description);
        setCategory(category);
        setPriority(priority);
        this.dueDate = dueDate;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.completed = completed;
        this.completedAt = completed ? completedAt : null;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = InputValidator.requireTitle(title);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = InputValidator.requireDescription(description);
    }

    /**
     * Replaces the editable fields in one step (Day 5 edit flow).
     * Every new value is validated before anything changes, so a
     * rejected edit leaves the task exactly as it was instead of
     * half-updated. The id, creation time and completion state are
     * not editable and stay untouched.
     */
    public void update(String title, String description, Category category,
                       Priority priority, LocalDate dueDate) {
        String checkedTitle = InputValidator.requireTitle(title);
        String checkedDescription = InputValidator.requireDescription(description);
        this.title = checkedTitle;
        this.description = checkedDescription;
        setCategory(category);
        setPriority(priority);
        this.dueDate = dueDate;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category == null ? Category.GENERAL : category;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority == null ? Priority.MEDIUM : priority;
    }

    /** The due date, or null when the task has no deadline. */
    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isCompleted() {
        return completed;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    /** True when the task is still open and its due date has passed. */
    public boolean isOverdue() {
        return isOverdueOn(LocalDate.now());
    }

    /** Overdue check against a given day, which keeps it easy to test. */
    public boolean isOverdueOn(LocalDate today) {
        return !completed && dueDate != null && dueDate.isBefore(today);
    }

    /** True when the task is still open and due today. */
    public boolean isDueToday() {
        return !completed && LocalDate.now().equals(dueDate);
    }

    /** Marks the task done. Returns false if it was already completed. */
    public boolean markCompleted() {
        if (completed) {
            return false;
        }
        completed = true;
        completedAt = LocalDateTime.now();
        return true;
    }

    /** Reopens a completed task. Returns false if it was already open. */
    public boolean reopen() {
        if (!completed) {
            return false;
        }
        completed = false;
        completedAt = null;
        return true;
    }

    /**
     * True when the keyword appears (any case) in the title, the
     * description or the category name. A blank keyword matches
     * nothing, so an empty search never dumps the whole list.
     */
    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return false;
        }
        String needle = keyword.trim().toLowerCase();
        return title.toLowerCase().contains(needle)
                || description.toLowerCase().contains(needle)
                || category.label().toLowerCase().contains(needle);
    }

    public String statusLabel() {
        if (completed) {
            return "Done";
        }
        return isOverdue() ? "Overdue" : "Pending";
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(completed ? "[x] " : "[ ] ")
          .append('#').append(id).append(' ').append(title)
          .append("  (").append(statusLabel())
          .append(" | ").append(category.label())
          .append(" | ").append(priority.label()).append(" priority)");
        if (!description.isEmpty()) {
            sb.append("\n      ").append(description);
        }
        sb.append("\n      Created: ").append(createdAt.format(DISPLAY_FORMAT));
        if (dueDate != null) {
            sb.append(" | Due: ").append(dueDate.format(DUE_FORMAT));
            if (isOverdue()) {
                sb.append(" (overdue)");
            } else if (isDueToday()) {
                sb.append(" (due today)");
            }
        }
        if (completed && completedAt != null) {
            sb.append(" | Completed: ").append(completedAt.format(DISPLAY_FORMAT));
        }
        return sb.toString();
    }
}
