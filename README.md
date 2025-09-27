# 📡 Group Chat Application (Java TCP/IP)

This project is a **console-based group chat system** built with **Java Sockets** and **multithreading**. It enables multiple clients to connect to a central server, join groups, send messages, and view group chat history in real time.

---

## 🚀 Key Features

* **Multithreaded Server** → Each client connection is handled by a dedicated `ReadThreadServer` thread.
* **Group Management** → Clients can join or create named chat groups.
* **Real-time Messaging** → Messages are broadcast instantly to all members of a group.
* **Non-Echoing Broadcast** → The sender’s message is delivered only to other group members, not echoed back.
* **Chat History** → The server maintains complete chat logs for every group.
* **Access Control** → Users can view chat history only for groups they belong to.
* **Object Serialization** → All data between server and clients is exchanged using serialized `Message` objects.

---

## 🗂 Project Structure

| File                       | Type          | Description                                                           |
| -------------------------- | ------------- | --------------------------------------------------------------------- |
| **Server.java**            | Core Server   | Manages client connections, groups, and chat history.                 |
| **Client.java**            | Core Client   | Connects to the server, handles registration, and starts I/O threads. |
| **ReadThreadServer.java**  | Server Thread | Handles incoming client requests (join, chat, history, exit).         |
| **ReadThreadClient.java**  | Client Thread | Continuously listens for messages and server responses.               |
| **WriteThreadClient.java** | Client Thread | Reads user input, parses commands, and sends structured requests.     |
| **Message.java**           | Data Model    | Serializable class for message and command exchange.                  |
| **util/NetworkUtil.java**  | Utility       | Manages socket I/O with `ObjectInputStream` and `ObjectOutputStream`. |

---

## ▶️ How to Run

The **server** and **clients** must run in separate Java processes.

### 1. Start the Server

```bash
javac Server.java
java Server
```

* The server listens on **port 44444**.
* Console output:

  ```
  Server started on port 44444. Waiting for clients...
  ```

⚠️ The server must be running before starting any client.

### 2. Start a Client

```bash
javac Client.java
java Client
```

* Enter a unique **client name** when prompted.
* You’ll then see a list of available commands.

---

## ⌨️ Client Commands

| Command     | Usage                        | Description                                     |
| ----------- | ---------------------------- | ----------------------------------------------- |
| **join**    | `join <groupName>`           | Joins (or creates) a group.                     |
| **chat**    | `chat <groupName> <message>` | Sends a message to all members of the group.    |
| **history** | `history <groupName>`        | Displays group chat history (only if a member). |
| **exit**    | `exit`                       | Disconnects the client and closes the app.      |

---

## 💬 Example Session

```plaintext
> join chat-room-1
[Server] Success: You have successfully joined group: chat-room-1

> chat chat-room-1 Hello everyone!
[chat-room-1 | Fahim]: Hello everyone!
```

---


