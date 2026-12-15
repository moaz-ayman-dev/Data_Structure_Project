import java.io.*;
import java.util.*;

public class FileManager {

    private final String usersFilePath;
    private final String messagesFilePath;
    private final String favoritesFilePath;

    public FileManager() {
        this("users.txt", "messages.txt", "favorites.txt");
    }

    public FileManager(String usersFilePath, String messagesFilePath, String favoritesFilePath) {
        this.usersFilePath = usersFilePath;
        this.messagesFilePath = messagesFilePath;
        this.favoritesFilePath = favoritesFilePath;
    }

    // حفظ كل المستخدمين والـ Contacts بتاعتهم
    public void saveUsers(List<User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(usersFilePath))) {
            for (User user : users) {
                StringBuilder contactsSb = new StringBuilder();
                User.ContactNode current = user.contactsHead;
                while (current != null) {
                    if (contactsSb.length() > 0) {
                        contactsSb.append(",");
                    }
                    contactsSb.append(current.contact.contactId)
                              .append(":")
                              .append(current.contact.exchangedMessageCount);
                    current = current.next;
                }

                writer.write(user.id + "|" + escape(user.username) + "|" + escape(user.password) + "|" + contactsSb);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    // تحميل المستخدمين والـ Contacts وإرجاعهم كقائمة
    public List<User> loadUsers() {
        List<User> loadedUsers = new ArrayList<>();
        File file = new File(usersFilePath);
        if (!file.exists()) {
            return loadedUsers;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 3) continue;

                int id = Integer.parseInt(parts[0].trim());
                String username = unescape(parts[1]);
                String password = unescape(parts[2]);

                User user = new User(id, username, password);

                if (parts.length >= 4 && !parts[3].trim().isEmpty()) {
                    String[] contactItems = parts[3].split(",");
                    User.ContactNode tail = null;
                    for (String item : contactItems) {
                        String[] pair = item.split(":");
                        if (pair.length == 2) {
                            int contactId = Integer.parseInt(pair[0].trim());
                            int count = Integer.parseInt(pair[1].trim());
                            User.ContactNode node = new User.ContactNode(new Contact(contactId, count));
                            if (user.contactsHead == null) {
                                user.contactsHead = node;
                                tail = node;
                            } else {
                                tail.next = node;
                                tail = node;
                            }
                        }
                    }
                }

                loadedUsers.add(user);
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }

        return loadedUsers;
    }

    // حفظ كل الرسائل (نجمعها من sentMessages و receivedMessages بدون تكرار حسب الـ ID)
    public void saveMessages(List<User> users) {
        Map<Integer, Message> uniqueMessages = new LinkedHashMap<>();
        for (User user : users) {
            for (Message m : user.sentMessages) {
                uniqueMessages.put(m.getId(), m);
            }
            for (Message m : user.receivedMessages) {
                uniqueMessages.put(m.getId(), m);
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(messagesFilePath))) {
            for (Message m : uniqueMessages.values()) {
                writer.write(m.getId() + "|" + m.getSenderId() + "|" + m.getReceiverId() + "|" + m.getTimestamp() + "|" + escape(m.getText()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving messages: " + e.getMessage());
        }
    }

    // تحميل الرسائل وتوزيعها على المرسل والمستلم، وإرجاع أعلى messageId
    public int loadMessages(UserManager userManager) {
        int maxId = 0;
        File file = new File(messagesFilePath);
        if (!file.exists()) {
            return maxId;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", 5);
                if (parts.length < 5) continue;

                int id = Integer.parseInt(parts[0].trim());
                int senderId = Integer.parseInt(parts[1].trim());
                int receiverId = Integer.parseInt(parts[2].trim());
                long timestamp = Long.parseLong(parts[3].trim());
                String text = unescape(parts[4]);

                Message msg = new Message(id, senderId, receiverId, text, timestamp);
                if (id > maxId) {
                    maxId = id;
                }

                User sender = userManager.getUserById(senderId);
                if (sender != null) {
                    sender.sentMessages.push(msg);
                }

                User receiver = userManager.getUserById(receiverId);
                if (receiver != null) {
                    receiver.receivedMessages.addLast(msg);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading messages: " + e.getMessage());
        }

        return maxId;
    }

    // حفظ IDs الرسائل المفضلة
    public void saveFavorites(Queue<Message> favorites) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(favoritesFilePath))) {
            for (Message m : favorites) {
                writer.write(String.valueOf(m.getId()));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving favorites: " + e.getMessage());
        }
    }

    // تحميل الرسائل المفضلة بناءً على الـ ID
    public void loadFavorites(InboxManager inboxManager, List<User> users) {
        File file = new File(favoritesFilePath);
        if (!file.exists() || inboxManager == null) {
            return;
        }

        Map<Integer, Message> messageLookup = new HashMap<>();
        for (User u : users) {
            for (Message m : u.receivedMessages) {
                messageLookup.put(m.getId(), m);
            }
            for (Message m : u.sentMessages) {
                messageLookup.put(m.getId(), m);
            }
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                int msgId = Integer.parseInt(line.trim());
                Message found = messageLookup.get(msgId);
                if (found != null && !inboxManager.favorites.contains(found)) {
                    inboxManager.favorites.add(found);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading favorites: " + e.getMessage());
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n").replace("\r", "");
    }

    private String unescape(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                if (next == 'n') out.append('\n');
                else out.append(next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}