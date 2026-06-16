import java.io.File;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);
        String currentDir = System.getProperty("user.dir");

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            String[] words = parse(input);
            String command = words[0];

            if (command.equals("exit")) {
                break;
            }

            else if (command.equals("echo")) {
                System.out.println(String.join(" ", java.util.Arrays.copyOfRange(words, 1, words.length)));
            }

            else if (command.equals("type")) {
                System.out.println(type(input.substring(5)));
            }

            else if (command.equals("pwd")) {
                System.out.println(currentDir);
            }

            else if (command.equals("cd")) {
                String dir = words[1];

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
                ProcessBuilder pb = new ProcessBuilder(words);
                pb.directory(new File(currentDir));

                Process process = pb.start();
                process.getInputStream().transferTo(System.out);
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