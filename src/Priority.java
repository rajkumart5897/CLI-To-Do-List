/**
 * Priority level for a Task. Ordinal order (HIGH < MEDIUM < LOW < NONE)
 * doubles as the natural sort order ("highest priority first").
 */
public enum Priority {
    HIGH,
    MEDIUM,
    LOW,
    NONE;

    /**
     * Parses a user-supplied string (case-insensitive, a few common aliases)
     * into a Priority.
     *
     * @throws IllegalArgumentException if the text isn't a recognized priority
     */
    public static Priority fromString(String text) {
        if (text == null || text.isBlank()) {
            return NONE;
        }
        switch (text.trim().toLowerCase()) {
            case "high":
            case "h":
            case "1":
                return HIGH;
            case "medium":
            case "med":
            case "m":
            case "2":
                return MEDIUM;
            case "low":
            case "l":
            case "3":
                return LOW;
            case "none":
            case "n":
            case "0":
                return NONE;
            default:
                throw new IllegalArgumentException(
                        "Unknown priority '" + text + "'. Use one of: high, medium, low, none.");
        }
    }

    public String display() {
        switch (this) {
            case HIGH: return "High";
            case MEDIUM: return "Medium";
            case LOW: return "Low";
            default: return "-";
        }
    }
}
