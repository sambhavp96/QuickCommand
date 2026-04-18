public class CommandDialogModel {

    private final ShellCommandRunner runner = new ShellCommandRunner();

    private String input = "";
    private final StringBuilder outputBuffer = new StringBuilder();
    private boolean running = false;
    private String workingDirectory = null;
    
    public void setInput(String input) {
        this.input = input == null ? "" : input;
    }


    public String getInput() {
        return input;
    }

    public void setWorkingDirectory(String workingDirectory) {
        this.workingDirectory = workingDirectory;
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
}