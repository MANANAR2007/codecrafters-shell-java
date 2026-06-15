import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            String command = sc.nextLine();

            // echo
            if (command.startsWith("echo ")) {
                System.out.println(command.substring(5));
            }

            // type
            else if (command.startsWith("type ")) {
                String cmd = command.substring(5);

                // builtins
                if (cmd.equals("echo") || cmd.equals("type") || cmd.equals("exit")) {
                    System.out.println(cmd + " is a shell builtin");
                    continue;
                }

                String pathEnv = System.getenv("PATH");
                String[] paths = pathEnv.split(File.pathSeparator);

                boolean found = false;

                for (String path : paths) {
                    File file = new File(path, cmd);

                    if (file.exists() && file.isFile() && file.canExecute()) {
                        System.out.println(cmd + " is " + file.getAbsolutePath());
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    System.out.println(cmd + ": not found");
                }
            }

            // exit
            else if (command.equals("exit 0")) {
                break;
            }

            // external commands
            else {
                String[] parts = command.split(" ");
                String cmd = parts[0];

                String pathEnv = System.getenv("PATH");
                String[] paths = pathEnv.split(File.pathSeparator);

                File executable = null;

                for (String path : paths) {
                    File file = new File(path, cmd);

                    if (file.exists() && file.isFile() && file.canExecute()) {
                        executable = file;
                        break;
                    }
                }

                if (executable != null) {
                    List<String> processCommand = new ArrayList<>();

                    // executable path used to launch program
                    processCommand.add(executable.getAbsolutePath());

                    // original arguments (including program name)
                    for (String part : parts) {
                        processCommand.add(part);
                    }

                    ProcessBuilder pb = new ProcessBuilder(processCommand);
                    pb.inheritIO();

                    Process process = pb.start();
                    process.waitFor();
                } else {
                    System.out.println(command + ": command not found");
                }
            }
        }

        sc.close();
    }
}