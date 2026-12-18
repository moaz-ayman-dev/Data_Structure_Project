# Saraha – Anonymous Messaging System (Java)

A console-based anonymous messaging application built in Java for the Data Structures course at Tanta University.

## Features
- User registration & login (custom Singly Linked List)
- Add, remove, and search contacts (ID-only search for anonymity)
- Send messages & O(1) undo last sent message (Stack - LIFO)
- View sent messages (latest to oldest) and received messages
- Favorite messages management (Queue - FIFO)
- Bad-word profanity filter
- File-based persistence (`users.txt` and `messages.txt`)

## How to Run
Make sure you have **Java (JDK)** installed, then run:

```bash
git clone [https://github.com/moaz-ayman-dev/Data_Structure_Project.git](https://github.com/moaz-ayman-dev/Data_Structure_Project.git)
cd Data_Structure_Project/src
javac *.java && java Main
