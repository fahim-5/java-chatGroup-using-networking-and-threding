import util.NetworkUtil;

public class ReadThreadClient implements Runnable {
    private final NetworkUtil nu;

    public ReadThreadClient(NetworkUtil nu) {
        this.nu = nu;
        new Thread(this).start();
    }

    @Override
    public void run() {
        try {
            while (true) {
                Object o = nu.read();
                if (o == null) {
                    System.out.println("\n--- Server connection lost. Exiting read thread. ---");
                    break;
                }

                if (o instanceof Message) {
                    Message message = (Message) o;
                    displayMessage(message);
                }
            }
        } catch (Exception e) {
        }
    }

    private void displayMessage(Message msg) {
        System.out.print("\r");

        switch (msg.getType()) {
            case "chat":
                System.out.printf("[%s] %s: %s\n", msg.getTo(), msg.getFrom(), msg.getText());
                break;
            case "history_response":
                System.out.println(msg.getText());
                break;
            case "success":
                System.out.printf("[Server] Success: %s\n", msg.getText());
                break;
            case "error":
                System.err.printf("[Server] ERROR: %s\n", msg.getText());
                break;
            default:
                System.out.printf("[Server] Unhandled Message Type (%s): %s\n", msg.getType(), msg.getText());
                break;
        }

        System.out.print("> ");
    }
}
