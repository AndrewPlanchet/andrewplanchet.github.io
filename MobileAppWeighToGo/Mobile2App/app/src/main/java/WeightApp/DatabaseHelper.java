package WeightApp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import org.mindrot.jbcrypt.BCrypt;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Data Structure for a single day log inside the TreeMap
    public static class DailyLog {
        public String date;
        public String weight;
        public int steps;
        public int calories;

        public DailyLog(String date, String weight, int steps, int calories) {
            this.date = date;
            this.weight = weight;
            this.steps = steps;
            this.calories = calories;
        }
    }


    // Outer HashMap: username = O(1) speed
    // Inner TreeMap: date = O(log N) speed
    private static final Map<String, TreeMap<String, DailyLog>> userLogCache = new HashMap<>();

    public DatabaseHelper(Context context) {
        super(context, "AppDatabase.db", null, 4); // Incremented to 4 for composite PK on weight_data
    }

    // Create the database
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (username TEXT PRIMARY KEY, password TEXT, phone TEXT, height REAL)");
        // Composite PRIMARY KEY (username, date) guarantees 1:1 parity with TreeMap<String, DailyLog>
        db.execSQL("CREATE TABLE weight_data (username TEXT, date TEXT, weight TEXT, PRIMARY KEY (username, date))");
        db.execSQL("CREATE TABLE goal_data (username TEXT PRIMARY KEY, goal_weight TEXT)");
        db.execSQL("CREATE TABLE daily_logs (username TEXT, date TEXT, steps INTEGER, calories INTEGER, PRIMARY KEY (username, date))");
    }

    // Handle upgrade of the database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS weight_data");
        db.execSQL("DROP TABLE IF EXISTS goal_data");
        db.execSQL("DROP TABLE IF EXISTS daily_logs");
        userLogCache.clear();
        onCreate(db);
    }

    // Ensure the user's TreeMap is loaded from SQLite into the HashMap cache
    private TreeMap<String, DailyLog> getOrLoadUserTree(String username) {
        if (username == null || username.isEmpty()) {
            return new TreeMap<>();
        }
        if (userLogCache.containsKey(username)) {
            return userLogCache.get(username);
        }

        TreeMap<String, DailyLog> tree = new TreeMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Load saved weights into the TreeMap
        Cursor weightCursor = db.rawQuery(
                "SELECT date, weight FROM weight_data WHERE username=? ORDER BY date ASC",
                new String[]{username});

        if (weightCursor.moveToFirst()) {
            do {
                String date = weightCursor.getString(0);
                String weight = weightCursor.getString(1);
                tree.put(date, new DailyLog(date, weight, 0, 0));
            } while (weightCursor.moveToNext());
        }
        weightCursor.close();

        // Merge saved steps and calories into the matching date nodes
        Cursor logCursor = db.rawQuery(
                "SELECT date, steps, calories FROM daily_logs WHERE username=?",
                new String[]{username});
        if (logCursor.moveToFirst()) {
            do {
                String date = logCursor.getString(0);
                int steps = logCursor.getInt(1);
                int calories = logCursor.getInt(2);

                DailyLog existing = tree.get(date);
                if (existing != null) {
                    existing.steps = steps;
                    existing.calories = calories;
                } else {
                    tree.put(date, new DailyLog(date, "", steps, calories));
                }
            } while (logCursor.moveToNext());
        }
        logCursor.close();

        userLogCache.put(username, tree);
        return tree;
    }

    // Check the user credentials in SQLite
    public boolean checkUser(String username, String password) {
        if (username == null || password == null) return false;
        SQLiteDatabase db = this.getReadableDatabase();

        // Pull the saved hashed password fingerprint out of SQLite
        Cursor cursor = db.rawQuery("SELECT password FROM users WHERE username=?", new String[]{username});
        String hashedPassword = "";
        if (cursor.moveToFirst()) {
            hashedPassword = cursor.getString(0);
        }
        cursor.close();

        if (hashedPassword.isEmpty()) return false;

        // 2. Use BCrypt to verify if the text input matches the fingerprint
        try {
            return org.mindrot.jbcrypt.BCrypt.checkpw(password, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }


    // Add a user with a hashed password fingerprint and AES encrypted phone column
    public boolean addUser(String username, String password, String phone, float height) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);

        // Hash the password one way
        String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt());
        values.put("password", hashedPassword);

        // Encrypt phone enabled decryption
        String encryptedPhone = CryptographyHelper.encrypt(phone);
        values.put("phone", encryptedPhone);

        values.put("height", height);
        long result = db.insert("users", null, values);
        if (result != -1) {
            userLogCache.put(username, new TreeMap<>());
            return true;
        }
        return false;
    }


    // Read the user's phone number from SQLite
    public String getUserPhone(String username) {
        if (username == null || username.isEmpty()) return "";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT phone FROM users WHERE username=?", new String[]{username});
        String encryptedPhone = "";
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            encryptedPhone = cursor.getString(0);
        }
        cursor.close();

        // Decrypt phone number for use
        return CryptographyHelper.decrypt(encryptedPhone);
    }

    // Read the user's height from the SQLite
    public float getUserHeight(String username) {
        if (username == null || username.isEmpty()) return 60.0f;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT height FROM users WHERE username=?", new String[]{username});
        float height = 60.0f;
        if (cursor.moveToFirst() && !cursor.isNull(0) && cursor.getFloat(0) > 0) {
            height = cursor.getFloat(0);
        }
        cursor.close();
        return height;
    }

    // Read a complete DailyLog node (weight, steps, calories) for a specific user & date
    public DailyLog getDailyLog(String username, String date) {
        TreeMap<String, DailyLog> tree = getOrLoadUserTree(username);
        return tree.get(date); // O(log N) lookup
    }

    // Update weight in TreeMap + SQLite
    public void addWeight(String username, String date, String weight) {
        if (username == null || username.isEmpty()) return;

        // 1. Update in-memory TreeMap
        TreeMap<String, DailyLog> tree = getOrLoadUserTree(username);
        DailyLog entry = tree.get(date);
        if (entry != null) {
            entry.weight = weight;
        } else {
            tree.put(date, new DailyLog(date, weight, 0, 0));
        }

        // Persist to SQLite (overwrites existing entry for the same user & date)
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("date", date);
        cv.put("weight", weight);
        getWritableDatabase().insertWithOnConflict("weight_data", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // Update steps & calories in TreeMap + SQLite
    public void saveDailyMetrics(String username, String date, int steps, int calories) {
        if (username == null || username.isEmpty()) return;

        // Update in-memory TreeMap
        TreeMap<String, DailyLog> tree = getOrLoadUserTree(username);
        DailyLog entry = tree.get(date);
        if (entry != null) {
            entry.steps = steps;
            entry.calories = calories;
        } else {
            tree.put(date, new DailyLog(date, "", steps, calories));
        }

        // Persist to SQLite
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("date", date);
        cv.put("steps", steps);
        cv.put("calories", calories);
        getWritableDatabase().insertWithOnConflict("daily_logs", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // Return sorted weight entries (newest date first) directly from the TreeMap
    public List<WeightAdapter.WeightEntry> getAllWeights(String username) {
        TreeMap<String, DailyLog> tree = getOrLoadUserTree(username);
        List<WeightAdapter.WeightEntry> list = new ArrayList<>();

        // descendingMap() iterates the TreeMap in reverse chronological order in O(N)
        for (DailyLog log : tree.descendingMap().values()) {
            if (log.weight != null && !log.weight.isEmpty()) {
                list.add(new WeightAdapter.WeightEntry(log.date, log.weight));
            }
        }
        return list;
    }

    // Delete the most recent weight entry from both the TreeMap and SQLite
    public void deleteLastEntry(String username) {
        if (username == null || username.isEmpty()) return;

        TreeMap<String, DailyLog> tree = getOrLoadUserTree(username);
        String targetDate = null;

        // Find the newest date key that has a recorded weight
        for (String dateKey : new ArrayList<>(tree.descendingKeySet())) {
            DailyLog log = tree.get(dateKey);
            if (log != null && log.weight != null && !log.weight.isEmpty()) {
                targetDate = dateKey;
                log.weight = "";
                // Remove the node completely if no steps or calories exist for that date
                if (log.steps == 0 && log.calories == 0) {
                    tree.remove(dateKey);
                }
                break;
            }
        }

        // Delete the matching composite key row from SQLite
        if (targetDate != null) {
            getWritableDatabase().delete(
                    "weight_data",
                    "username = ? AND date = ?",
                    new String[]{username, targetDate});
        }
    }

    // Set the current goal
    public void setGoal(String username, String g) {
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("goal_weight", g);
        getWritableDatabase().insertWithOnConflict("goal_data", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // Get the goal for display
    public String getGoal(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT goal_weight FROM goal_data WHERE username=?", new String[]{username});
        String goal = "";
        if (cursor.moveToFirst()) {
            goal = cursor.getString(0);
        }
        cursor.close();
        return goal;
    }
}
