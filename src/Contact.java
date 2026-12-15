public class Contact {

    public int contactId;
    public int exchangedMessageCount;

    public Contact(int contactId, int exchangedMessageCount) {
        this.contactId = contactId;
        this.exchangedMessageCount = exchangedMessageCount;
    }

    @Override
    public String toString() {
        return "Contact ID: " + this.contactId + " | Messages: " + this.exchangedMessageCount;
    }

}
