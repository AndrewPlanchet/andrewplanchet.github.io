package WeightApp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.content.Context;
import android.content.SharedPreferences;
import com.example.mobile2app.R;

public class MessageActivity extends AppCompatActivity {

    // Create Variables
    private static final int SMS_PERMISSION_CODE = 100;
    private static final String SMS_PREFS = "SmsPromptPrefs";
    private static final String KEY_PROMPT_HANDLED = "sms_prompt_handled";
    private TextView textStatusTitle, textStatusDescription, textResponseInfo;
    private String username;
    private SharedPreferences smsPrefs;

    // Create page
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        username = getIntent().getStringExtra("USERNAME");
        smsPrefs = getSharedPreferences(SMS_PREFS, Context.MODE_PRIVATE);

        // Check if this screen has already been shown and Answered
        boolean alreadyHandled = smsPrefs.getBoolean(KEY_PROMPT_HANDLED, false);
        boolean alreadyGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;

        // Skip this screen completely before displaying the layout if already accepted or declined
        if (alreadyHandled || alreadyGranted) {
            Intent intent = new Intent(this, WeightLogActivity.class);
            intent.putExtra("USERNAME", getIntent().getStringExtra("USERNAME"));
            startActivity(intent);
            finish();
        }

        //Display SMS screen if user has not answered
        setContentView(R.layout.message_screen);


        // Link the XML IDs
        textStatusTitle = findViewById(R.id.textStatusTitle);
        textStatusDescription = findViewById(R.id.textStatusDescription);
        textResponseInfo = findViewById(R.id.textResponseInfo);
        Button btnRequest = findViewById(R.id.buttonRequestPermission);

        btnRequest.setOnClickListener(v -> {
            // Request the system permission
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
        });

        // Handle Continue button click to move forward
        Button btnContinue = new Button(this);
        btnContinue.setText("Continue to Weight Log");
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(this, WeightLogActivity.class);
            intent.putExtra("USERNAME", getIntent().getStringExtra("USERNAME"));
            startActivity(intent);
            finish();
        });
        


        // Initial check in case they already granted it
        updateUI();
    }

    // Handle user response
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {

            smsPrefs.edit().putBoolean(KEY_PROMPT_HANDLED, true).apply();

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Outcome 1: User granted permission
                Toast.makeText(this, "SMS Alerts Enabled!", Toast.LENGTH_SHORT).show();
            } else {
                // Outcome 2: User denied permission
                Toast.makeText(this, "SMS Alerts Denied.", Toast.LENGTH_LONG).show();
            }
            updateUI();
            
            // Move to WeightLogActivity regardless of choice
            new android.os.Handler().postDelayed(() -> {
                Intent intent = new Intent(this, WeightLogActivity.class);
                intent.putExtra("USERNAME", getIntent().getStringExtra("USERNAME"));
                startActivity(intent);
                finish();
            }, 1500);
        }
    }

    // Update UI based on permission status
    private void updateUI() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            textStatusTitle.setText("Alerts Active");
            textStatusDescription.setText("We will text you when you hit your goal weight!");
            textResponseInfo.setText("Status: Permissions GRANTED");
        } else {
            textStatusTitle.setText("Alerts Disabled");
            textStatusDescription.setText("Permission is required to send weight goal updates.");
            textResponseInfo.setText("Status: Permissions DENIED");
        }
    }
}