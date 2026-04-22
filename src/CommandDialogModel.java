public class CommandDialogModel {

    private final ShellCommandRunner runner;

    private String input = "";
    private final StringBuilder outputBuffer = new StringBuilder();
    private boolean running = false;
    private String workingDirectory = null;

    private final CommandShortcodeRegistry registry;
    private final ShortcodeParser parser;

    public CommandDialogModel(ShellCommandRunner runner, CommandShortcodeRegistry registry, ShortcodeParser parser) {
        this.runner = runner;
        this.registry = registry;
        this.parser = parser;
    }

    public void setInput(String input) {
        this.input = input == null ? "" : input;
    }

    public String getInput() {
        return input;
    }

    public void setWorkingDirectory(String workingDirectory) {
        this.workingDirectory = workingDirectory;
    }

    public String getWorkingDirectory() {
        return workingDirectory;
    }

    public String getOutput() {
        return outputBuffer.toString();
    }

    public void clearOutput() {
        outputBuffer.setLength(0);
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }
}