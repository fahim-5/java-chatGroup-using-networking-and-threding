import util.NetworkUtil;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Server {
    private final Map<String, NetworkUtil> clients;
    private final Map<String, Set<String>> groupMemberships;
    private final Map<String, List<Message>> groupChatHistory;

    private static final int PORT = 44444;

    public Server() {
        clients = Collections.synchronizedMap(new HashMap<>());
        groupMemberships = Collections.synchronizedMap(new HashMap<>());
        groupChatHistory = Collections.synchronizedMap(new HashMap<>());

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT + ". Waiting for clients...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress().getHostAddress());

                new ReadThreadServer(this, clientSocket);
            }
        } catch (Exception e) {
            System.err.println("Server failed to start or encountered an error: " + e.getMessage());
        }
    }

    public synchronized void addClient(String clientName, NetworkUtil nu) {
        clients.put(clientName, nu);
        System.out.println("Client registered: " + clientName);
    }

    public synchronized void removeClient(String clientName) {
        clients.remove(clientName);
        groupMemberships.values().forEach(members -> members.remove(clientName));
        System.out.println("Client disconnected: " + clientName);
    }

    public synchronized boolean joinGroup(String clientName, String groupName) {
        groupMemberships.putIfAbsent(groupName, Collections.synchronizedSet(new HashSet<>()));
        groupChatHistory.putIfAbsent(groupName, Collections.synchronizedList(new ArrayList<>()));

        Set<String> members = groupMemberships.get(groupName);

        boolean added = members.add(clientName);

        if (added) {
            System.out.println(clientName + " joined group " + groupName);
        }
        return added;
    }

    public synchronized boolean isMember(String clientName, String groupName) {
        Set<String> members = groupMemberships.get(groupName);
        return members != null && members.contains(clientName);
    }

    public synchronized void broadcastMessage(Message chatMessage, String groupName) {
        String sender = chatMessage.getFrom();
        Set<String> members = groupMemberships.get(groupName);

        if (groupChatHistory.containsKey(groupName)) {
            groupChatHistory.get(groupName).add(chatMessage);
        }

        if (members != null) {
            System.out.println("Broadcasting message from " + sender + " to group " + groupName);
            for (String memberName : members) {
                if (!memberName.equals(sender)) {
                    NetworkUtil nu = clients.get(memberName);
                    if (nu != null) {
                        nu.write(chatMessage);
                    }
                }
            }
        }
    }

    public synchronized List<Message> getHistory(String groupName) {
        List<Message> history = groupChatHistory.get(groupName);
        return history != null ? new ArrayList<>(history) : Collections.emptyList();
    }

    public NetworkUtil getClientNetworkUtil(String clientName) {
        return clients.get(clientName);
    }

    public static void main(String[] args) {
        new Server();
    }
}
