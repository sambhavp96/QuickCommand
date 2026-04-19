public class CommandExecutionException extends Exception {

    private final int exitCode;

    public CommandExecutionException(String message, int exitCode) {
        super(message);
        this.exitCode = exitCode;
    }

    public CommandExecutionException(String message, Throwable cause) {
        super(message, cause);
        this.exitCode = -1;
    }

    public int getExitCode() {
        return exitCode;
    }
}