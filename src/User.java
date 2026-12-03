import java.util.Stack;
import java.util.LinkedList;

public class User {
    public int id;
    public String username;
    public String password;
    public ContactNode contactsHead;

    public Stack<Message> sentMessages = new Stack<>();
    public LinkedList<Message> receivedMessages = new LinkedList<>();

    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.contactsHead = null;
    }

    public static class ContactNode {
        public Contact contact;
        public ContactNode next;

        public ContactNode(Contact contact) {
            this.contact = contact;
            this.next = null;
        }
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "'}";
    }
}