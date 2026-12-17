import java.util.ArrayList;
import java.util.List;

// كلاس إدارة الرسائل: مسؤول عن الإرسال، التراجع عن آخر رسالة، وعرض الرسائل المرسلة من الأحدث للأقدم
public class MessageManager {

    private final UserManager userManager;       // للوصول لبيانات المستخدمين عبر الـ ID
    private final InboxManager inboxManager;     // مرجع لإدارة الصندوق والمفضلة
    private final ProfanityFilter profanityFilter; // مرجع لفلتر الكلمات المسيئه

    private int nextMessageId = 1; // عداد تلقائي لإعطاء رقم فريد لكل رسالة جديدة

    public MessageManager(UserManager userManager,
                          InboxManager inboxManager,
                          ProfanityFilter profanityFilter) {
        this.userManager = userManager;
        this.inboxManager = inboxManager;
        this.profanityFilter = profanityFilter;
    }

    // دالة إرسال رسالة مجهولة الهوية: بتضيف في Stack المرسل في O(1) وفي LinkedList المستلم في O(1)
    public boolean sendMessage(int senderId, int receiverId, String text) {
        // التأكد إن النص مش فاضي أو مسافات بس
        if (text == null || text.trim().isEmpty()) {
            System.out.println("Message text cannot be empty!");
            return false;
        }
        // منع المستخدم من إرسال رسالة لنفسه
        if (senderId == receiverId) {
            System.out.println("You cannot send a message to yourself!");
            return false;
        }

        // البحث عن المرسل والمستلم والتأكد من وجودهما
        User sender = findUser(senderId, "Sender");
        User receiver = findUser(receiverId, "Receiver");
        if (sender == null || receiver == null) {
            return false;
        }

        String cleanedText = text.trim();
        // فحص الكلمات المسيئة عبر ProfanityFilter (العضو الرابع) ومنع الإرسال قبل إنشاء الرسالة
        if (profanityFilter != null && profanityFilter.containsBadWord(cleanedText)) {
            System.out.println("Message blocked: Inappropriate words were detected!");
            return false;
        }

        // إنشاء كائن الرسالة الجديدة برقم تسلسلي ووقت الإرسال الحالي
        Message newMessage = new Message(
                nextMessageId++,
                senderId,
                receiverId,
                cleanedText,
                System.currentTimeMillis()
        );

        // إضافة لقمة Stack المرسل (LIFO) في زمن ثابت O(1) لتسهيل التراجع وعرض الأحدث أولاً
        sender.sentMessages.push(newMessage);
        // إضافة لنهاية LinkedList المستلم في زمن ثابت O(1) بدون إزاحة عناصر
        receiver.receivedMessages.addLast(newMessage);
        updateContactCount(sender, receiverId, 1);
        updateContactCount(receiver, senderId, 1);

        System.out.println("Message sent successfully! (Message ID: " + newMessage.getId() + ")");
        return true;
    }

    // دالة التراجع عن آخر رسالة مرسلة: بتسحب آخر رسالة من قمة الـ Stack بـ pop() في زمن O(1)
    public Message undoLastSentMessage(int senderId) {
        User sender = findUser(senderId, "User");
        if (sender == null) {
            return null;
        }
        // التحقق إن الـ Stack مش فاضي قبل الحذف لتجنب خطأ EmptyStackException
        if (sender.sentMessages.isEmpty()) {
            System.out.println("No sent messages to undo!");
            return null;
        }

        // سحب آخر رسالة من Stack المرسل في O(1)
        Message undoneMessage = sender.sentMessages.pop();
        // حذف نفس الرسالة من صندوق المستلم عشان متفضلش ظاهرة عنده بعد التراجع
        User receiver = userManager.getUserById(undoneMessage.getReceiverId());
        if (receiver != null) {
            receiver.receivedMessages.remove(undoneMessage);
            updateContactCount(receiver, senderId, -1);
        }
        updateContactCount(sender, undoneMessage.getReceiverId(), -1);

        System.out.println("Last sent message undone! (Message ID: " + undoneMessage.getId() + ")");
        return undoneMessage;
    }

    // دالة ترجع الرسائل المرسلة مرتبة من الأحدث للأقدم بدون حذفها من الـ Stack في زمن O(m)
    public List<Message> getSentMessagesLatestToOldest(int senderId) {
        List<Message> result = new ArrayList<>();
        User sender = findUser(senderId, "User");
        if (sender == null) {
            return result;
        }

        // في جافا، الـ for-each على Stack بيلف من القاع للقمة (الأقدم للأحدث)،
        // لذلك بنمشي بالعكس من القمة (size - 1) للقاع (0) لعرض الأحدث أولاً بدون pop
        for (int i = sender.sentMessages.size() - 1; i >= 0; i--) {
            result.add(sender.sentMessages.get(i));
        }
        return result;
    }

    // دالة طباعة كل الرسائل المرسلة للمستخدم من الأحدث للأقدم في زمن O(m) ومساحة إضافية O(1)
    public void viewSentMessages(int senderId) {
        User sender = findUser(senderId, "User");
        if (sender == null) {
            return;
        }
        if (sender.sentMessages.isEmpty()) {
            System.out.println("No sent messages yet.");
            return;
        }

        System.out.println("=== Sent Messages (Latest to Oldest) ===");
        for (int i = sender.sentMessages.size() - 1; i >= 0; i--) {
            System.out.println(sender.sentMessages.get(i));
        }
    }

    // إرجاع رقم الرسالة القادم (مفيد عند الحفظ في الملفات)
    public int getNextMessageId() {
        return nextMessageId;
    }

    // تحديث عداد الرسائل بعد قراءة الرسائل القديمة من الملفات عشان الأرقام متتكررش
    public void setNextMessageId(int nextMessageId) {
        if (nextMessageId > 0) {
            this.nextMessageId = nextMessageId;
        }
    }

    // دالة مساعدة داخلية للبحث عن المستخدم ومنع تكرار كود التحقق في الدوال
    private User findUser(int userId, String roleLabel) {
        if (userManager == null) {
            System.out.println("UserManager is not initialized!");
            return null;
        }
        User user = userManager.getUserById(userId);
        if (user == null) {
            System.out.println(roleLabel + " not found! (ID: " + userId + ")");
        }
        return user;
    }

    private void updateContactCount(User user, int otherId, int delta) {
        if (user == null) {
            return;
        }
        User.ContactNode temp = user.contactsHead;
        while (temp != null) {
            if (temp.contact.contactId == otherId) {
                temp.contact.exchangedMessageCount = Math.max(0, temp.contact.exchangedMessageCount + delta);
                return;
            }
            temp = temp.next;
        }
    }
}
