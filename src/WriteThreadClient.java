import util.NetworkUtil;
import java.util.Scanner;

public class WriteThreadClient implements Runnable {
    private final String clientName;
    private final NetworkUtil nu;
    private final Scanner scanner;

    public WriteThreadClient(String clientName, NetworkUtil nu) {
        this.clientName = clientName;
        this.nu = nu;
        this.scanner = new Scanner(System.in);
        new Thread(this).start();
    }

    @Override
    public void run() {
        System.out.println("You can use the following commands:");
        System.out.println("  join <groupName>");
        System.out.println("  chat <groupName> <message>");
        System.out.println("  history <groupName>");
        System.out.println("  exit");

        try {
            while (true) {
                System.out.print("> ");
                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("exit")) {
                    System.out.println("Exiting client application...");
                    nu.closeConnection();
                    break;
                }

                if (input.isEmpty()) continue;

                processCommand(input);
            }
        } catch (Exception e) {
        } finally {
            if (scanner != null) scanner.close();
            nu.closeConnection();
        }
    }

    private void processCommand(String commandLine) {
        String[] parts = commandLine.split("\\s+", 3);
        String command = parts[0].toLowerCase();
        Message request = null;

        try {
            switch (command) {
                case "join":
                    if (parts.length < 2) throw new IllegalArgumentException("Usage: join <groupName>");
                    String joinGroup = parts[1];
                    request = new Message(clientName, joinGroup, "", "join");
                    break;

                case "chat":
                    if (parts.length < 3) throw new IllegalArgumentException("Usage: chat <groupName> <message>");
                    String chatGroup = parts[1];
                    String chatText = parts[2];
                    request = new Message(clientName, chatGroup, chatText, "chat");
                    break;

                case "history":
                    if (parts.length < 2) throw new IllegalArgumentException("Usage: history <groupName>");
                    String historyGroup = parts[1];
                    request = new Message(clientName, historyGroup, "", "history");
                    break;

                default:
                    System.err.println("Invalid command. Please use 'join', 'chat', 'history', or 'exit'.");
                    return;
            }

            if (request != null) {
                nu.write(request);
            }

        } catch (IllegalArgumentException e) {
            System.err.println("Command Error: " + e.getMessage());
        }
    }
}
