import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Shared input rules for the task manager (Day 5).
 *
 * <p>Keeping the rules in one place means the {@code Task} model and
 * the console prompts enforce exactly the same limits: a title the
 * prompt accepts can never be rejected by the constructor, and a
 * title loaded from CSV is checked the same way as a typed one.</p>
 */
public final class InputValidator {

    /** Longest allowed task title, after trimming. */
    public static final int MAX_TITLE_LENGTH = 120;

    /** Longest allowed task description, after trimming. */
    public static final int MAX_DESCRIPTION_LENGTH = 500;

    private InputValidator() {
        // Utility class — no instances.
    }

    /**
     * Returns why this title is unacceptable, or null when it is fine.
     * Returning the reason (instead of a boolean) lets the prompt show
     * the user exactly what to fix and ask again.
     */
    public static String titleError(String title) {
        if (title == null || title.isBlank()) {
            return "Task title must not be blank.";
        }
        if (title.trim().length() > MAX_TITLE_LENGTH) {
            return "Task title must be at most " + MAX_TITLE_LENGTH
                    + " characters (yours is " + title.trim().length() + ").";
        }
        return null;
    }

    /** Same idea for the optional description; blank is allowed. */
    public static String descriptionError(String description) {
        if (description != null
                && description.trim().length() > MAX_DESCRIPTION_LENGTH) {
            return "Description must be at most " + MAX_DESCRIPTION_LENGTH
                    + " characters (yours is "
                    + description.trim().length() + ").";
        }
        return null;
    }

    /** Trims a title, or throws with the same message the prompt shows. */
    public static String requireTitle(String title) {
        String error = titleError(title);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        return title.trim();
    }

    /** Trims a description (null becomes empty), enforcing the limit. */
    public static String requireDescription(String description) {
        String error = descriptionError(description);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        return description == null ? "" : description.trim();
    }

    /**
     * Parses a task id typed at a prompt. Returns the positive id, or
     * -1 when the input is not a whole positive number, so the caller
     * can print one clear message instead of catching exceptions.
     */
    public static int parseTaskId(String input) {
        if (input == null || input.isBlank()) {
            return -1;
        }
        try {
            int id = Integer.parseInt(input.trim());
            return id > 0 ? id : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * True only for an explicit yes ("y" or "yes", any case). Anything
     * else — including just pressing Enter — means no, which is the
     * safe default before deleting a task.
     */
    public static boolean isYes(String input) {
        if (input == null) {
            return false;
        }
        String answer = input.trim().toLowerCase();
        return answer.equals("y") || answer.equals("yes");
    }

    /**
     * Parses a due date in strict yyyy-MM-dd form. Returns the date,
     * or null when the text is not a real calendar date (so
     * 2026-02-30 is rejected, not silently rolled into March).
     */
    public static LocalDate parseDueDate(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(input.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
