/**
 * How urgent a task is.
 *
 * <p>The weight makes sorting by priority easy later in the week:
 * a higher weight means a more urgent task.</p>
 */
public enum Priority {

    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3);

    private final String label;
    private final int weight;

    Priority(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String label() {
        return label;
    }

    public int weight() {
        return weight;
    }

    /**
     * Parses user input such as "1", "l" or "low" (any case).
     * Returns null when the input does not name a priority, so the
     * caller can ask again instead of guessing.
     */
    public static Priority fromInput(String input) {
        if (input == null) {
            return null;
        }
        return switch (input.trim().toLowerCase()) {
            case "1", "l", "low" -> LOW;
            case "2", "m", "medium", "med" -> MEDIUM;
            case "3", "h", "high" -> HIGH;
            default -> null;
        };
    }
}
