Group Chat Application (Java TCP/IP)

This project implements a simple, console-based group chat application using Java Sockets and multithreading. It allows multiple clients to connect to a central server, join various chat groups, exchange messages, and view group history.

🚀 Key Features

Multithreaded Server: The server handles multiple concurrent client connections using a dedicated thread (ReadThreadServer) for each client.

Group Management: Clients can join any number of named groups.

Real-time Messaging: Messages sent to a group are broadcast to all members of that group.

Non-Echoing Broadcast: Messages are only sent to other group members, not echoed back to the sender.

Chat History: The server maintains a history of all messages for every group.

Access Control: Clients can only view the chat history for groups they are currently members of.

Object Serialization: All data exchange between the client and server uses serialized Message objects for structured communication.

💻 Project Structure

The application is composed of several key Java classes:

File

Type

Description

Server.java

Core Server

Main class. Manages all client connections, group memberships, and chat history data structures.

Client.java

Core Client

Main class. Handles connection handshake, registration, and starts the I/O threads.

ReadThreadServer.java

Server Thread

Dedicated thread per client. Reads incoming requests, processes commands (join, chat, history), and sends responses.

ReadThreadClient.java

Client Thread

Continuously reads and displays messages and responses sent from the server to the client console.

WriteThreadClient.java

Client Thread

Takes user console input, parses it into commands, and sends structured Message requests to the server.

Message.java

Data Model

Serializable class used for all data transfer (requests, messages, responses) over the network.

util/NetworkUtil.java

Utility

Handles the underlying socket I/O streams (ObjectInputStream and ObjectOutputStream).

▶️ How to Run the Application

The server and client must be run as separate Java processes.

1. Start the Server

Compile and run the Server.java class.

The server will start listening on port 44444.

Server started on port 44444. Waiting for clients...


NOTE: The server must be running before any client attempts to connect.

2. Start the Client(s)

Open a new terminal or run configuration for the Client.java class.

You will be prompted to enter a unique client name.

Upon successful registration, the client console will display the list of available commands.

⌨️ Client Commands

Once connected, clients can execute the following commands in the console:

Command

Usage

Description

join

join <groupName>

Adds the client to the specified group. Creates the group if it doesn't exist.

chat

chat <groupName> <message>

Sends the <message> to all other members of the specified group.

history

history <groupName>

Requests and displays the entire chat history for the group (only if the client is a member).

exit

exit

Closes the client connection and terminates the client application.

Example session:

> join chat-room-1
[Server] Success: You have successfully joined group: chat-room-1
> chat chat-room-1 Hello everyone!
