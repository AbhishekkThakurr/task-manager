import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * One task in the task manager.
 *
 * <p>A task has a stable numeric id, a title, an optional description,
 * a creation time and a completion flag. The title is validated in the
 * constructor, so a blank task can never enter the list.</p>
 */
public class Task {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final int id;
    private String title;
    private String description;
    private final LocalDateTime createdAt;
    private boolean completed;
    private LocalDateTime completedAt;

    public Task(int id, String title, String description) {
        this(id, title, description, LocalDateTime.now(), false, null);
    }

    public Task(int id, String title, String description,
                LocalDateTime createdAt, boolean completed, LocalDateTime completedAt) {
        if (id <= 0) {
            throw new IllegalArgumentException("Task id must be positive.");
        }
        this.id = id;
        setTitle(title);
        setDescription(description);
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
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title must not be blank.");
        }
        this.title = title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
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

    public String statusLabel() {
        return completed ? "Done" : "Pending";
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(completed ? "[x] " : "[ ] ")
          .append('#').append(id).append(' ').append(title)
          .append("  (").append(statusLabel()).append(')');
        if (!description.isEmpty()) {
            sb.append("\n      ").append(description);
        }
        sb.append("\n      Created: ").append(createdAt.format(DISPLAY_FORMAT));
        if (completed && completedAt != null) {
            sb.append(" | Completed: ").append(completedAt.format(DISPLAY_FORMAT));
        }
        return sb.toString();
    }
}
