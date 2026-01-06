import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.function.Consumer;

public class Server {

    public Consumer<Socket> getConsumer() {
        return (clientSocket) -> {
            try (
                BufferedReader fromClient =
                    new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream())
                    );
                PrintWriter toClient =
                    new PrintWriter(clientSocket.getOutputStream(), true)
            ) {
                // Read client message
                String clientMsg = fromClient.readLine();
                System.out.println("Client says: " + clientMsg);

                // Respond to client
                toClient.println("Hello from the server");

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    clientSocket.close();
                } catch (Exception ignored) {}
            }
        };
    }

    public static void main(String[] args) {
        int port = 8010;
        Server server = new Server();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setSoTimeout(10000);
            System.out.println("Server is listening on port " + port);

            while (true) {
                try {
                    Socket acceptedSocket = serverSocket.accept();

                    Thread thread = new Thread(
                        () -> server.getConsumer().accept(acceptedSocket)
                    );

                    thread.start();

                } catch (SocketTimeoutException e) {
                    System.out.println("Waiting for clients...");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
