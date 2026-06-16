import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);
        String currentDir = System.getProperty("user.dir");

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            String[] words = parse(input);

            int redirectIndex = -1;

            for (int i = 0; i < words.length; i++) {
                if (words[i].equals(">") ||
                        words[i].equals("1>") ||
                        words[i].equals("2>")) {
                    redirectIndex = i;
                    break;
                }
            }

            String stdoutFile = null;
            String stderrFile = null;
            String[] cmdWords = words;

            if (redirectIndex != -1) {
                if (words[redirectIndex].equals("2>")) {
                    stderrFile = words[redirectIndex + 1];
                } else {
                    stdoutFile = words[redirectIndex + 1];
                }

                cmdWords = Arrays.copyOfRange(words, 0, redirectIndex);
            }

            String command = cmdWords[0];

            if (command.equals("exit")) {
                break;
            }

            else if (command.equals("echo")) {
                String output = String.join(" ",
                        Arrays.copyOfRange(cmdWords, 1, cmdWords.length));

                if (stdoutFile != null) {
                    Files.writeString(
                            Path.of(stdoutFile),
                            output + System.lineSeparator());
                } else {
                    System.out.println(output);
                }
            }

            else if (command.equals("type")) {
                String output = type(cmdWords[1]);

                if (stdoutFile != null) {
                    Files.writeString(
                            Path.of(stdoutFile),
                            output + System.lineSeparator());
                } else {
                    System.out.println(output);
                }
            }

            else if (command.equals("pwd")) {
                if (stdoutFile != null) {
                    Files.writeString(
                            Path.of(stdoutFile),
                            currentDir + System.lineSeparator());
                } else {
                    System.out.println(currentDir);
                }
            }

            else if (command.equals("cd")) {
                String dir = cmdWords[1];

                File target;

                if (dir.equals("~")) {
                    target = new File(System.getenv("HOME"));
                } else if (dir.startsWith("/")) {
                    target = new File(dir);
                } else {
                    target = new File(currentDir, dir);
                }

                target = target.getCanonicalFile();

                if (target.exists() && target.isDirectory()) {
                    currentDir = target.getAbsolutePath();
                } else {
                    System.out.println("cd: " + dir + ": No such file or directory");
                }
            }

            else if (getExecutable(command) != null) {
                ProcessBuilder pb = new ProcessBuilder(cmdWords);
                pb.directory(new File(currentDir));

                if (stdoutFile != null) {
                    pb.redirectOutput(new File(stdoutFile));
                }

                if (stderrFile != null) {
                    pb.redirectError(new File(stderrFile));
                } else {
                    pb.redirectError(ProcessBuilder.Redirect.INHERIT);
                }

                Process process = pb.start();

                if (stdoutFile == null) {
                    process.getInputStream().transferTo(System.out);
                }

                process.waitFor();
            }

            else {
                System.out.println(input + ": command not found");
            }
        }

        scanner.close();
    }

    // TYPE
    public static String type(String command) {

        String[] builtins = { "exit", "echo", "type", "pwd", "cd" };

        for (String builtin : builtins) {
            if (builtin.equals(command)) {
                return command + " is a shell builtin";
            }
        }

        String[] paths = System.getenv("PATH").split(File.pathSeparator);

        for (String path : paths) {
            File file = new File(path, command);

            if (file.exists() && file.canExecute()) {
                return command + " is " + file.getAbsolutePath();
            }
        }

        return command + ": not found";
    }

    // PATH
    public static String getExecutable(String command) {

        String[] paths = System.getenv("PATH").split(File.pathSeparator);

        for (String path : paths) {
            File file = new File(path, command);

            if (file.exists() && file.canExecute()) {
                return file.getAbsolutePath();
            }
        }

        return null;
    }

    // Parse
    private static String[] parse(String input) {
        java.util.List<String> args = new java.util.ArrayList<>();

        StringBuilder current = new StringBuilder();
        boolean inSingleQuotes = false;
        boolean inDoubleQuotes = false;
        boolean escaped = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (escaped) {
                current.append(c);
                escaped = false;
            }

            else if (inSingleQuotes) {
                if (c == '\'') {
                    inSingleQuotes = false;
                } else {
                    current.append(c);
                }
            }

            else if (inDoubleQuotes) {

                if (c == '\\' && i + 1 < input.length()) {
                    char next = input.charAt(i + 1);

                    if (next == '"' || next == '\\') {
                        current.append(next);
                        i++;
                    } else {
                        current.append('\\');
                    }
                }

                else if (c == '"') {
                    inDoubleQuotes = false;
                }

                else {
                    current.append(c);
                }
            }

            else if (c == '\\') {
                escaped = true;
            }

            else if (c == '\'') {
                inSingleQuotes = true;
            }

            else if (c == '"') {
                inDoubleQuotes = true;
            }

            else if (c == ' ') {
                if (current.length() > 0) {
                    args.add(current.toString());
                    current.setLength(0);
                }
            }

            else {
                current.append(c);
            }
        }

        if (current.length() > 0) {
            args.add(current.toString());
        }

        return args.toArray(new String[0]);
    }
}