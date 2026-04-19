public class ShortcodeParser {

    public boolean isShortcode(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }

        if (input.contains(" ")) {
            return false;
        }

        if (input.startsWith("/") || input.startsWith(".")) {
            return false;
        }

        return input.matches("[a-zA-Z0-9_\\-]+");
    }
}