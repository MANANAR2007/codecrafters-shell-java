import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        while(true){
            System.out.print("$ ");
            
            Scanner sc = new Scanner(System.in);
            String command = sc.nextLine();
            if(command.startsWith("echo")){
                System.out.println(command.substring(5));
            }else if(command.startsWith("type")){
                String cmd = command.substring(5);
                if(cmd.equals("echo") || cmd.equals("type") || cmd.equals("exit")){
                    System.out.println(cmd + " is a shell builtin");
                }else{
                    System.out.println(cmd + ": not found");
                }
            }else if(command.equals("exit")){
                break;
            }else{
                System.out.println(command + ": command not found");
            }
        }
    }
}
