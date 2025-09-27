import util.NetworkUtil;

public class ReadThreadServer implements Runnable {
    private final Server server;
    private final NetworkUtil nu;
    private String clientName;

    public ReadThreadServer(Server server, java.net.Socket socket) {
        this.server = server;
        this.nu = new NetworkUtil(socket);
        new Thread(this).start();
    }

    @Override
    public void run() {
        try {
            Object firstRead = nu.read();
            if (firstRead instanceof Message) {
                Message registration = (Message) firstRead;
                if ("register".equals(registration.getType())) {
                    this.clientName = registration.getFrom();
                    server.addClient(clientName, nu);

                    Message success = new Message("Server", clientName, "Registration successful: " + clientName, "success");
                    nu.write(success);
                } else {
                    System.err.println("Client sent invalid first message: " + registration.getType());
                    nu.closeConnection();
                    return;
                }
            } else {
                nu.closeConnection();
                return;
            }

            while (true) {
                Object o = nu.read();
                if (o == null) {
                    break;
                }

                if (o instanceof Message) {
                    Message request = (Message) o;
                    processRequest(request);
                }
            }
        } catch (Exception e) {
        } finally {
            server.removeClient(clientName);
            nu.closeConnection();
        }
    }

    private void processRequest(Message request) {
        String type = request.getType();
        String groupName = request.getTo();

        System.out.println("Processing: " + request);

        switch (type) {
            case "join":
                handleJoinRequest(groupName);
                break;
            case "chat":
                handleChatRequest(request, groupName);
                break;
            case "history":
                handleHistoryRequest(groupName);
                break;
            default:
                sendError("Invalid command/request type: " + type);
                break;
        }
    }

    private void handleJoinRequest(String groupName) {
        if (server.joinGroup(clientName, groupName)) {
            Message response = new Message("Server", clientName, "You have successfully joined group: " + groupName, "success");
            nu.write(response);
        } else {
            sendError("You are already a member of group: " + groupName);
        }
    }

    private void handleChatRequest(Message request, String groupName) {
        if (!server.isMember(clientName, groupName)) {
            sendError("Cannot chat: You are not a member of group: " + groupName);
            return;
        }
        server.broadcastMessage(request, groupName);
    }

    private void handleHistoryRequest(String groupName) {
        if (!server.isMember(clientName, groupName)) {
            sendError("Cannot view history: You are not a member of group: " + groupName);
            return;
        }

        java.util.List<Message> history = server.getHistory(groupName);

        StringBuilder sb = new StringBuilder();
        sb.append("--- HISTORY FOR ").append(groupName).append(" ---\n");
        if (history.isEmpty()) {
            sb.append("No chat history available for this group.\n");
        } else {
            for (Message msg : history) {
                sb.append("[")
                        .append(msg.getTo())
                        .append("] ")
                        .append(msg.getFrom())
                        .append(": ")
                        .append(msg.getText())
                        .append("\n");
            }
        }
        sb.append("--- END OF HISTORY ---");

        Message response = new Message("Server", clientName, sb.toString(), "history_response");
        nu.write(response);
    }

    private void sendError(String errorMessage) {
        System.out.println("Sending Error to " + clientName + ": " + errorMessage);
        Message error = new Message("Server", clientName, errorMessage, "error");
        nu.write(error);
    }
}
