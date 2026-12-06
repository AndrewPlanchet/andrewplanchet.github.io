package WeightApp;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SmsManager;
import android.util.Log;
import androidx.core.content.ContextCompat;

public class SMSHelper {

    // Send message when goal is reached
    // FIXED: Added 'String username' as a parameter to avoid reading a blank SharedPreferences cache
    public static void sendGoalReachedSMS(Context context, String username) {
        // Check if SMS permission is granted
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {

            if (username == null || username.trim().isEmpty()) {
                Log.w("SMSHelper", "Cannot send SMS: Username is empty.");
                return;
            }

            try {
                DatabaseHelper db = new DatabaseHelper(context);
                String phoneNumber = db.getUserPhone(username);

                // Abort safely if no phone number is saved for this user
                if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                    Log.w("SMSHelper", "No phone number found in SQLite for user: " + username);
                    return;
                }

                SmsManager smsManager;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    smsManager = context.getSystemService(SmsManager.class);
                } else {
                    // default to prevent crashes
                    int subId = SmsManager.getDefaultSmsSubscriptionId();
                    smsManager = SmsManager.getSmsManagerForSubscriptionId(subId);
                }

                // Send message
                String message = "Congratulations! You have reached your weight goal! Keep up the great work!";

                smsManager.sendTextMessage(phoneNumber.trim(), null, message, null, null);
                Log.d("SMSHelper", "SMS Sent to " + phoneNumber);
            } catch (Exception e) {
                Log.e("SMSHelper", "Failed to send SMS", e);
            }
        } else {
            Log.w("SMSHelper", "SEND_SMS permission not granted");
        }
    }
}