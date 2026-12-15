import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

// كلاس يمثل كيان الرسالة الواحدة في النظام (Data Model)
public class Message {

    // منسق الوقت لتحويل التوقيت من رقم إلى شكل مقروء (سنة-شهر-يوم ساعة:دقيقة:ثانية)
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int id;         // الرقم المميز للرسالة
    private final int senderId;   // رقم المرسل فقط (للحفاظ على سرية الهوية في صراحة)
    private final int receiverId; // رقم المستلم
    private final String text;    // نص الرسالة
    private final long timestamp; // وقت الإرسال بالمللي ثانية

    // المُنشئ (Constructor) لإنشاء رسالة جديدة بجميع بياناتها
    public Message(int id, int senderId, int receiverId,
                   String text, long timestamp) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.text = text;
        this.timestamp = timestamp;
    }

    // دوال القراءة (Getters) للوصول الآمن للبيانات من خارج الكلاس
    public int getId() { return id; }
    public int getSenderId() { return senderId; }
    public int getReceiverId() { return receiverId; }
    public String getText() { return text; }
    public long getTimestamp() { return timestamp; }

    // دالة مساعدة تحول وقت الإرسال من long إلى نص منسق للعرض
    public String getFormattedTimestamp() {
        return Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault())
                .format(TIME_FORMATTER);
    }

    // مقارنة الرسائل بناءً على الـ id الفريد عشان الحذف من LinkedList (في التراجع) يشتغل بدقة حتى بعد التحميل من الملفات
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Message)) return false;
        Message other = (Message) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    // تنسيق طباعة الرسالة بشكل منظم عند عرضها في الكونسول
    @Override
    public String toString() {
        return "Message #" + id
                + " [From ID: " + senderId
                + " -> To ID: " + receiverId
                + " | " + getFormattedTimestamp()
                + "] : " + text;
    }
}
