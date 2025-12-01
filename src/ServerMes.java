import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

//cd /c/Users/dbpol/IdeaProjects/server_chat_sys_prog/src
public class ServerMes {
    public static final int port=8090;
    private static final Set<ClientHandler> clientHandlers = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("Server started at port " + port);
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            ExecutorService pool = Executors.newCachedThreadPool();
            while(true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clientHandlers.add(clientHandler);
                pool.execute(clientHandler);
            }
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    public static void broadcastMessage(String message, ClientHandler sender, int color){
        for(ClientHandler client : clientHandlers){
            if(client != sender){
                client.sendMessage(message, color);
            }
        }
    }

    public static void removeClient(ClientHandler client){
        clientHandlers.remove(client);
        broadcastMessage("User " + client.getClientName() + " left", null, 0);
    }

    static class ClientHandler implements Runnable{
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String clientName;
        private int color;

        public ClientHandler(Socket socket){
            this.socket = socket;
            Random r = new Random();
            this.color= r.nextInt(1, ColorsMes.values().length);
        }

        @Override
        public void run(){
            try{
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                out.println("Enter your name:");
                clientName = in.readLine();
                broadcastMessage(clientName + " joined", this, color);
                System.out.println(clientName + " joined");
                String message;
                while((message = in.readLine()) != null){
                    if(message.equalsIgnoreCase("/exit")){
                        break;
                    }
                    String formattedMessage = clientName + ": " + message;
                    System.out.println(ColorsMes.values()[color].ansiCode+formattedMessage+ColorsMes.values()[0].ansiCode);
                    broadcastMessage(formattedMessage, this, color);
                }
            }catch(IOException e){
                e.printStackTrace();
            }finally{
                try{
                    socket.close();
                }catch(IOException e) {
                    e.printStackTrace();
                }
                removeClient(this);
                System.out.println(clientName + " left");
            }
        }

        public void sendMessage(String message, int colorS){
            out.println(ColorsMes.values()[colorS].ansiCode+message+ColorsMes.values()[0].ansiCode);
        }

        public String getClientName(){
            return clientName != null ? clientName : "Anon";
        }
    }
}

enum ColorsMes{
    RESET("\u001B[0m"),
    RED("\u001B[31m"), YELLOW("\u001B[33m"), GREEN("\u001B[32m"),
    BLUE("\u001B[34m"), CYAN("\u001B[36m"), PURPLE("\u001B[35m");
    public String ansiCode;
    ColorsMes(String ansiCode){
        this.ansiCode = ansiCode;
    }
}