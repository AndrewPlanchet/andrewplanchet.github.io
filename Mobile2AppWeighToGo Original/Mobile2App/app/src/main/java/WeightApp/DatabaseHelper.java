package WeightApp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;


public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "AppDatabase.db", null, 2); // Incremented version to trigger onUpgrade
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Persistent user table
        db.execSQL("CREATE TABLE users (username TEXT PRIMARY KEY, password TEXT)");
        // Persistent weight data tied to username
        db.execSQL("CREATE TABLE weight_data (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, date TEXT, weight TEXT)");
        // Persistent goal data tied to username
        db.execSQL("CREATE TABLE goal_data (username TEXT PRIMARY KEY, goal_weight TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS weight_data");
        db.execSQL("DROP TABLE IF EXISTS goal_data");
        onCreate(db);
    }

    // Check if user credentials match
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE username=? AND password=?",
                new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Register a new user
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        long result = db.insert("users", null, values);
        return result != -1;
    }

    // CRUD: Add Weight Entry (Create) for specific user
    public void addWeight(String username, String d, String w) {
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("date", d); 
        cv.put("weight", w);
        getWritableDatabase().insert("weight_data", null, cv);
    }

    // CRUD: Update/Overwrite Goal (Update) for specific user
    public void setGoal(String username, String g) {
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("goal_weight", g);
        getWritableDatabase().insertWithOnConflict("goal_data", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // CRUD: Get Goal (Read) for specific user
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

    // CRUD: Delete Last Entry for specific user
    public void deleteLastEntry(String username) {
        getWritableDatabase().execSQL("DELETE FROM weight_data WHERE username = ? AND id = (SELECT MAX(id) FROM weight_data WHERE username = ?)", 
                new String[]{username, username});
    }


    public java.util.List<WeightAdapter.WeightEntry> getAllWeights(String username) {
        java.util.List<WeightAdapter.WeightEntry> list = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT date, weight FROM weight_data WHERE username=? ORDER BY id DESC", new String[]{username});
        if (cursor.moveToFirst()) {
            do {
                list.add(new WeightAdapter.WeightEntry(cursor.getString(0), cursor.getString(1)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
