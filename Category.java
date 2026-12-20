/**
 * Which part of life a task belongs to.
 *
 * <p>Categories let the list be filtered down to just study work,
 * just health, and so on. {@code GENERAL} is the default when the
 * user does not pick one.</p>
 */
public enum Category {

    GENERAL("General"),
    STUDY("Study"),
    WORK("Work"),
    PERSONAL("Personal"),
    HEALTH("Health");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /**
     * Parses user input such as "2", "s" or "study" (any case).
     * Returns null when the input does not name a category, so the
     * caller can ask again instead of guessing.
     */
    public static Category fromInput(String input) {
        if (input == null) {
            return null;
        }
        return switch (input.trim().toLowerCase()) {
            case "1", "g", "general" -> GENERAL;
            case "2", "s", "study" -> STUDY;
            case "3", "w", "work" -> WORK;
            case "4", "p", "personal" -> PERSONAL;
            case "5", "h", "health" -> HEALTH;
            default -> null;
        };
    }

    /** Menu text listing every category with its number. */
    public static String menuText() {
        StringBuilder sb = new StringBuilder();
        Category[] values = values();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(i + 1).append(' ').append(values[i].label);
        }
        return sb.toString();
    }
}
