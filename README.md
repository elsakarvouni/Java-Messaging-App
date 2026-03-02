# 📡 Network Programming Project: Request-Reply Messaging App

This repository contains a university project developed for the **Network Programming** course. It is a robust Client-Server messaging application built in **Java**, utilizing **Sockets** and **Threads** to handle multiple concurrent user requests seamlessly.

**Author:** Elsa Karvouni

## 🖥️ System Architecture

The system is designed with a clear separation between the client interface and the server logic:

### 1. The Client Application
This acts as the main user interface. It reads user commands via command-line arguments, parses them, and formats them into a single comma-separated String. This String is transmitted to the server via a Socket. The Client then waits for the server's response and prints the output to the console.

### 2. The Server Application
The core of the messaging system. The server listens on a dynamically assigned port (provided as an argument). To ensure high availability and concurrent processing, the server spawns a **new dedicated Thread** for every incoming Client connection.

* **In-Memory Storage:** The data model relies on two inner classes (`Account` and `Message`). All data is stored dynamically in the main memory (RAM) using standard Collections.
* **Thread Safety:** To prevent synchronization issues and race conditions when multiple users connect and modify data simultaneously, the accounts list is implemented using a `CopyOnWriteArrayList`.

## ⚙️ Implementation Details & Design Choices

During development, specific design choices were made to handle edge cases and strictly adhere to the assignment requirements:

* **Access Control & Security:** If a user attempts to read or delete a message that belongs to another user's inbox, the server intentionally returns generic error messages (*"Message ID does not exist"* or *"Message does not exist"*). This mimics the behavior of a truly non-existent ID, preventing unauthorized users from deducing whether a specific message ID exists in the system or not.
* **Empty Inboxes:** If a user requests to read their messages but their message box is empty, the system handles this gracefully by returning no output, rather than crashing or throwing an exception.
* **Show Accounts Functionality:** The `Show Accounts` function is implemented to display **all** registered accounts currently in the system. This decision was made to strictly follow the written assignment prompt, clarifying a minor discrepancy from a lecture slide example (where the requesting user's account was omitted from the list).

## 🚀 Technologies Used
* **Java** (Core Networking & Concurrency)
* **Sockets** (TCP/IP Communication)
* **Multi-threading** (Runnable / Thread classes)
* **Thread-Safe Collections** (`CopyOnWriteArrayList`)
