import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// ==================== الجزء الأول: تعريف الكلاس وهيكل البيانات (HashSet) والـ Constructor ====================
// الكلاس ده مسؤول عن فلترة الكلمات المسيئة، ومبني على HashSet<String> عشان البحث والإضافة يكونوا في O(1)
public class ProfanityFilter {

    private static final String BANNED_WORDS_FILE = "bad_words.txt";

    // قائمة كلمات افتراضية (كلها حروف صغيرة lowercase) بتشتغل تلقائياً لو ملف bad_words.txt مش موجود
    private static final List<String> DEFAULT_BANNED_WORDS = Arrays.asList(
            "spam", "scam", "fraud", "phishing", "fake",
            "idiot", "stupid", "dumb", "moron", "fool",
            "loser", "jerk", "creep", "freak", "liar",
            "toxic", "trash", "crap", "damn", "hell",
            "hate", "ugly", "shut", "abuse", "curse"
    );

    // هيكل البيانات الأساسي لتخزين الكلمات الممنوعة ومنع التكرار مع سرعة بحث O(1)
    private final HashSet<String> bannedWords;

    // الـ Constructor: بيجهز الـ HashSet ويحمل الكلمات الممنوعة أول ما يتعمل Object من الكلاس
    public ProfanityFilter() {
        this.bannedWords = new HashSet<>();
        loadBannedWords();
    }

    // ==================== الجزء الثاني: تحميل الكلمات الممنوعة عند بدء التشغيل (loadBannedWords) ====================
    // الدالة دي بتملأ الـ HashSet بالكلمات الممنوعة (lowercase) من ملف bad_words.txt لو موجود، أو من القائمة الافتراضية
    public void loadBannedWords() {
        bannedWords.clear();

        File file = resolveBannedWordsFile();
        if (file != null) {
            loadFromFile(file);
        }

        // لو الملف مش موجود أو كان فاضي، بنحمل القائمة الافتراضية عشان الفلتر يفضل شغال
        if (bannedWords.isEmpty()) {
            for (String word : DEFAULT_BANNED_WORDS) {
                addBannedWord(word);
            }
        }
    }

    // ==================== الجزء الثالث: إضافة كلمة ممنوعة جديدة في زمن ثابت O(1) (addBannedWord) ====================
    // دالة مساعدة لإضافة أي كلمة ممنوعة جديدة للقاموس بعد تحويلها لحروف صغيرة (lowercase)
    public void addBannedWord(String word) {
        if (word == null) {
            return;
        }
        String normalized = word.trim().toLowerCase();
        if (!normalized.isEmpty()) {
            bannedWords.add(normalized); // O(1) average time
        }
    }

    // ==================== الجزء الرابع: فحص النص واكتشاف الكلمات الممنوعة (containsBadWord) ====================
    // بتحول النص لحروف صغيرة وتقطعه لكلمات (مع تجاهل علامات الترقيم) وتفحص كل كلمة في الـ HashSet
    // التعقيد الزمني: O(w) لرسالة فيها w كلمة (لأن فحص كل كلمة في HashSet بياخد O(1))
    public boolean containsBadWord(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }

        String[] tokens = text.toLowerCase().split("[^\\p{L}\\p{N}]+");
        for (String token : tokens) {
            if (!token.isEmpty() && bannedWords.contains(token)) {
                return true;
            }
        }
        return false;
    }

    // ==================== الجزء الخامس: تشفير الكلمات الممنوعة بـ *** داخل النص (sanitizeText) ====================
    // بتمشي على النص في Pass واحد وتستبدل أي كلمة ممنوعة بـ *** (Case-Insensitive)
    // مع الحفاظ على حالة حروف باقي الكلام السليم، المسافات، وعلامات الترقيم زي ما هي
    public String sanitizeText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int i = 0;

        while (i < length) {
            char current = text.charAt(i);
            if (Character.isLetterOrDigit(current)) {
                int start = i;
                while (i < length && Character.isLetterOrDigit(text.charAt(i))) {
                    i++;
                }
                String word = text.substring(start, i);
                if (bannedWords.contains(word.toLowerCase())) {
                    result.append("***");
                } else {
                    result.append(word);
                }
            } else {
                result.append(current);
                i++;
            }
        }

        return result.toString();
    }

    // ==================== الجزء السادس: دوال مساعدة لقراءة الملف ومعرفة محتوى الفلتر ====================
    // بترجع عدد الكلمات الممنوعة المخزنة حالياً
    public int getBannedWordCount() {
        return bannedWords.size();
    }

    // بترجع نسخة للعرض فقط (Read-only) من الكلمات الممنوعة
    public Set<String> getBannedWords() {
        return Collections.unmodifiableSet(bannedWords);
    }

    // بتدور على ملف bad_words.txt في مجلد المشروع الرئيسي أو داخل مجلد data
    private File resolveBannedWordsFile() {
        File rootFile = new File(BANNED_WORDS_FILE);
        if (rootFile.exists() && rootFile.isFile()) {
            return rootFile;
        }
        File dataFile = new File("data", BANNED_WORDS_FILE);
        if (dataFile.exists() && dataFile.isFile()) {
            return dataFile;
        }
        return null;
    }

    // بتقرأ الكلمات من الملف سطر بسطر وتفصلهم لو مفصولين بمسافة أو فاصلة (,) أو (|)
    private void loadFromFile(File file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.split("[,|\\s]+");
                for (String token : tokens) {
                    addBannedWord(token);
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not read " + file.getPath() + ", using default banned words.");
        }
    }
}
