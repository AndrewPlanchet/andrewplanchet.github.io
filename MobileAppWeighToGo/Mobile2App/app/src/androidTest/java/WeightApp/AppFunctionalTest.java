package WeightApp;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class AppFunctionalTest {

    private DatabaseHelper db;
    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = new DatabaseHelper(context);
        // Clear tables to start fresh for each test
        context.deleteDatabase("AppDatabase.db");
        db = new DatabaseHelper(context);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void testMultipleAccountsAndLogin() {
        // 1. Add multiple accounts
        boolean aliceAdded = db.addUser("alice", "alicePass123", "5551111", 64.0f);
        boolean bobAdded = db.addUser("bob", "bobPass456", "5552222", 72.5f);

        assertTrue("Alice should be added successfully", aliceAdded);
        assertTrue("Bob should be added successfully", bobAdded);

        // Prevent duplicate user creation
        boolean duplicateAlice = db.addUser("alice", "differentPass", "5553333", 60.0f);
        assertFalse("Duplicate username should not be allowed", duplicateAlice);

        // 2. Test login authentication
        assertTrue("Alice login should succeed", db.checkUser("alice", "alicePass123"));
        assertTrue("Bob login should succeed", db.checkUser("bob", "bobPass456"));
        assertFalse("Alice login with wrong password should fail", db.checkUser("alice", "wrongPass"));
        assertFalse("Non-existent user login should fail", db.checkUser("charlie", "pass"));

        // 3. Verify user metadata (Height and Phone)
        assertEquals(64.0f, db.getUserHeight("alice"), 0.01f);
        assertEquals(72.5f, db.getUserHeight("bob"), 0.01f);
        assertEquals("5551111", db.getUserPhone("alice"));
        assertEquals("5552222", db.getUserPhone("bob"));
    }

    @Test
    public void testWeightListAndHistoryIsolation() {
        // Create two users
        db.addUser("alice", "pass", "111", 65.0f);
        db.addUser("bob", "pass", "222", 70.0f);

        // Add weights for Alice
        db.addWeight("alice", "2023-11-01", "150.0");
        db.addWeight("alice", "2023-11-02", "148.5");

        // Add weights for Bob
        db.addWeight("bob", "2023-11-01", "200.0");

        // Verify Alice's weight history (Newest date first)
        List<WeightAdapter.WeightEntry> aliceWeights = db.getAllWeights("alice");
        assertEquals(2, aliceWeights.size());
        assertEquals("2023-11-02", aliceWeights.get(0).date);
        assertEquals("148.5", aliceWeights.get(0).weight);
        assertEquals("2023-11-01", aliceWeights.get(1).date);
        assertEquals("150.0", aliceWeights.get(1).weight);

        // Verify Bob's weight history is isolated from Alice's
        List<WeightAdapter.WeightEntry> bobWeights = db.getAllWeights("bob");
        assertEquals(1, bobWeights.size());
        assertEquals("200.0", bobWeights.get(0).weight);

        // Test deleting Alice's latest entry
        db.deleteLastEntry("alice");
        List<WeightAdapter.WeightEntry> aliceWeightsAfterDelete = db.getAllWeights("alice");
        assertEquals(1, aliceWeightsAfterDelete.size());
        assertEquals("2023-11-01", aliceWeightsAfterDelete.get(0).date);
    }

    @Test
    public void testGoalsAndDailyMetrics() {
        db.addUser("alice", "pass", "111", 65.0f);

        // Set and get goal
        db.setGoal("alice", "140.0");
        assertEquals("140.0", db.getGoal("alice"));

        // Save daily metrics (steps and calories)
        db.saveDailyMetrics("alice", "2023-11-02", 8500, 320);

        // Retrieve daily log
        DatabaseHelper.DailyLog log = db.getDailyLog("alice", "2023-11-02");
        assertNotNull("Daily log should not be null", log);
        assertEquals(8500, log.steps);
        assertEquals(320, log.calories);
    }

    @Test
    public void testPasswordHashingAndPhoneEncryption() {
        String rawPassword = "secretPassword123";
        String rawPhone = "5559876543";

        db.addUser("secureuser", rawPassword, rawPhone, 68.0f);

        // Query raw SQLite database directly to inspect stored columns
        android.database.sqlite.SQLiteDatabase sqliteDb = db.getReadableDatabase();
        android.database.Cursor cursor = sqliteDb.rawQuery(
                "SELECT password, phone FROM users WHERE username=?",
                new String[]{"secureuser"}
        );

        assertTrue("User record should exist in SQLite", cursor.moveToFirst());
        String storedPasswordHash = cursor.getString(0);
        String storedPhoneEncrypted = cursor.getString(1);
        cursor.close();

        // Verify password is hashed (not plaintext)
        assertNotEquals("Password should be hashed, not plaintext", rawPassword, storedPasswordHash);
        assertTrue("Password hash should use BCrypt format", storedPasswordHash.startsWith("$2"));
        assertTrue("BCrypt verify should succeed for correct password",
                org.mindrot.jbcrypt.BCrypt.checkpw(rawPassword, storedPasswordHash));

        // Verify phone number is encrypted (not plaintext)
        assertNotEquals("Phone should be encrypted, not plaintext", rawPhone, storedPhoneEncrypted);

        // Verify helper method decrypts it correctly
        assertEquals("Decrypted phone number should match original", rawPhone, db.getUserPhone("secureuser"));
    }
}
