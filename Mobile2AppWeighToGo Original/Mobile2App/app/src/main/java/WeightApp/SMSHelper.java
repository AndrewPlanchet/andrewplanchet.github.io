package WeightApp;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SmsManager;
import android.util.Log;
import androidx.core.content.ContextCompat;

public class SMSHelper {

    public static void sendGoalReachedSMS(Context context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            try {
                SmsManager smsManager;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    smsManager = context.getSystemService(SmsManager.class);
                } else {
                    smsManager = SmsManager.getDefault();
                }

                String phoneNumber = "1234567890"; // testing number
                String message = "Congratulations! You have reached your weight goal! Keep up the great work!";
                
                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
                Log.d("SMSHelper", "SMS Sent to " + phoneNumber);
            } catch (Exception e) {
                Log.e("SMSHelper", "Failed to send SMS", e);
            }
        } else {
            Log.w("SMSHelper", "SEND_SMS permission not granted");
        }
    }
}
