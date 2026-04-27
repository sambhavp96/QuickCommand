import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

public class ShellCommandRunner {
    public String run(String command) {
        return run(command, null);
    }

    public String run(String command, String workingDirectory) {
        validateCommand(command);

        ProcessBuilder builder = buildProcess(command, workingDirectory);

        StringBuilder output = new StringBuilder();

        try {
            Process process = builder.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {

            }

        } catch (Exception e) {
            System.out.println("Failed to start process: " + e.getMessage());
        }

        return output.toString();
    }

    private void validateCommand(String command) {
        if (command == null || command.isBlank()) {
            throw new IllegalArgumentException("Command must not be null or blank.");
        }
    }

    private ProcessBuilder buildProcess(String command, String workingDirectory) {
        boolean isWindows = System.getProperty("os.name").toLowerCase().startsWith("windows");
        ProcessBuilder builder;
        if (isWindows) {
            builder = new ProcessBuilder("cmd.exe", "/c", command);
        } else {
            builder = new ProcessBuilder("sh", "-c", command);
        }

        builder.redirectErrorStream(true);

        if (workingDirectory != null) {
            builder.directory(new File(workingDirectory));
        }

        return builder;
    }
}