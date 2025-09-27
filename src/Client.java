import util.NetworkUtil;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private final String clientName;
    private final String serverAddress;
    private final int serverPort;
    private NetworkUtil nu;

    private static final int SERVER_PORT = 44444;
    private static final String SERVER_ADDRESS = "127.0.0.1";

    public Client(String name) {
        this.clientName = name;
        this.serverAddress = SERVER_ADDRESS;
        this.serverPort = SERVER_PORT;
    }

    public void start() {
        try {
            System.out.println("Attempting to connect to server at " + serverAddress + ":" + serverPort + "...");
            Socket socket = new Socket(serverAddress, serverPort);
            this.nu = new NetworkUtil(socket);

            System.out.println("Connection established. Registering as: " + clientName);

            Message registration = new Message(clientName, "Server", "Registering client.", "register");
            nu.write(registration);

            Object response = nu.read();
            if (response instanceof Message) {
                Message registrationResponse = (Message) response;

                if ("success".equals(registrationResponse.getType())) {
                    System.out.printf("[Server] Success: %s\n", registrationResponse.getText());
                } else if ("error".equals(registrationResponse.getType())) {
                    System.err.printf("[Server] ERROR during registration: %s\n", registrationResponse.getText());
                    nu.closeConnection();
                    return;
                } else {
                    System.err.println("[Server] Received unexpected response during registration.");
                    nu.closeConnection();
                    return;
                }
            } else {
                System.err.println("Failed to receive a valid registration response from server.");
                nu.closeConnection();
                return;
            }

            new ReadThreadClient(nu);
            new WriteThreadClient(clientName, nu);

        } catch (Exception e) {
            System.err.println("Could not connect to server or a fatal error occurred: " + e.getMessage());
            if (nu != null) {
                nu.closeConnection();
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String name;

        do {
            System.out.print("Enter your unique client name: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty() || name.equalsIgnoreCase("server")) {
                System.out.println("Name cannot be empty or 'server'. Please try again.");
            }
        } while (name.isEmpty() || name.equalsIgnoreCase("server"));

        new Client(name).start();
    }
}
