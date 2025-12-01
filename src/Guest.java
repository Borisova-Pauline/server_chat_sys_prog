import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class Guest{
    private static final String serverHost = "localhost";
    public static void main(String[] args){
        System.out.println("Connecting");
        try (Socket socket = new Socket(serverHost, ServerMes.port);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                Scanner scanner = new Scanner(System.in)) {
            Thread thr = new Thread(()->{
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null){
                        System.out.println(serverMessage);
                    }
                } catch(IOException e){
                    System.out.println("Lost connection");
                }
            });
            thr.start();

            String userInput;
            while(true) {
                userInput = scanner.nextLine();
                out.println(userInput);

                if (userInput.equalsIgnoreCase("/exit")) {
                    break;
                }
            }
            thr.interrupt();

        }catch(UnknownHostException e){
            e.printStackTrace();
        }catch(IOException e){
            e.printStackTrace();
        }
    }
}
