import java.util.Queue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;


public class InboxManager {

    //! FAVS

    Queue<Message> favorites = new LinkedList<>();

    public void addFavorite(Message msg) {
        if (msg == null) {
            System.out.println("Invalid message!");
            return;
        }
        if (favorites.contains(msg)) {
            System.out.println("Already added to favorites!");
        } else {
            favorites.add(msg);
            System.out.println("Added to favorites!");
        }
    }

    public void viewFavorites() {
        if (favorites.isEmpty()) {
            System.out.println("You don't have any favorites to view!");
            System.out.println("Please add a message to your favorites list first.");
        } else {
            for (Message m : favorites) {
                System.out.println(m);
            }
        }
    }

    public Message removeOldestFavorite() {
        if (favorites.isEmpty()) {
            System.out.println("Your favorites list is empty!");
            return null;
        }
        Message oldest = favorites.poll();
        System.out.println("Removed Successfully!");
        
        return oldest;
    }

    //! SORTING

    public void viewContactsSorted(User current) {
        if (current == null || current.contactsHead == null) {
            System.out.println("You have no contacts yet!");
            return;
        }

        // b7ot el contacts f arraylist gdeda 3shan el tarteeb yb2a ashal
        ArrayList<Contact> list = new ArrayList<>();
        User.ContactNode temp = current.contactsHead;
        while (temp != null) {
            list.add(temp.contact);
            temp = temp.next;
        }

        // bnrattib mn el kbeer ll soghayar
        Collections.sort(list, (c1, c2) -> c2.exchangedMessageCount - c1.exchangedMessageCount);

        // bntba3 el contacts b3d ma etrattbt
        for (Contact c : list) {
            System.out.println("Contact ID: " + c.contactId + " | Messages: " + c.exchangedMessageCount);
        }
    }


    // 3ard el rasayel elly gatly

    public void viewReceivedMessages(User current, int contactId) {
        if (current == null || current.receivedMessages.isEmpty()) {
            System.out.println("Your inbox is empty!");
            return;
        }

        boolean found = false;

        for (Message msg : current.receivedMessages) {
            if (msg.getReceiverId() == current.id && msg.getSenderId() == contactId) {
                System.out.println("From ID: " + msg.getSenderId());
                System.out.println("Message: " + msg.getText());
                System.out.println("Time: " + msg.getFormattedTimestamp());
                System.out.println("-------------------------");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No message found from Contact ID: " + contactId);
        }
    }





}