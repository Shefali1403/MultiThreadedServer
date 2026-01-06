import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class Client {

    public Runnable getRunnable() {
        return () -> {
            int port = 8010;

            try (
                Socket socket = new Socket(
                    InetAddress.getByName("localhost"), port
                );
                PrintWriter toServer =
                    new PrintWriter(socket.getOutputStream(), true);
                BufferedReader fromServer =
                    new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                    );
            ) {
                toServer.println(
                    "Hello from the client " + socket.getLocalSocketAddress()
                );

                String response = fromServer.readLine();
                System.out.println("Response from Server: " + response);

            } catch (Exception e) {
                e.printStackTrace();
            }
        };
    }

    public static void main(String[] args) {
        Client client = new Client();

        for (int i = 0; i < 100; i++) {
            Thread thread = new Thread(client.getRunnable());
            thread.start();
        }
    }
}
