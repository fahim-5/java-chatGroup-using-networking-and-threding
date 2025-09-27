package util;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class NetworkUtil {
    private final Socket socket;
    private final ObjectOutputStream oos;
    private final ObjectInputStream ois;

    public NetworkUtil(Socket s) {
        this.socket = s;
        try {
            oos = new ObjectOutputStream(socket.getOutputStream());
            ois = new ObjectInputStream(socket.getInputStream());
        } catch (Exception e) {
            System.err.println("Error initializing NetworkUtil streams: " + e.getMessage());
            closeConnection();
            throw new RuntimeException(e);
        }
    }

    public Object read() {
        try {
            return ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean write(Object o) {
        try {
            oos.writeObject(o);
            oos.flush();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void closeConnection() {
        try {
            if (ois != null) ois.close();
            if (oos != null) oos.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (Exception e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
