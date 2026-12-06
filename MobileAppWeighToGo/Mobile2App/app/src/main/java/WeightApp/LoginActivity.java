package WeightApp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mobile2app.R;

public class LoginActivity extends AppCompatActivity {

    // Declare variables for the UI elements in XML
    private EditText userText, passText, phoneText, heightText;
    private Button buttonLogin, buttonSignUp;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_screen);

        // Initialize the Database Helper
        db = new DatabaseHelper(this);

        // Link the Java variables to the XML IDs
        userText = findViewById(R.id.userText);
        passText = findViewById(R.id.passText);
        phoneText = findViewById(R.id.phoneText);
        heightText = findViewById(R.id.heightText);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonSignUp = findViewById(R.id.buttonSignUp);

        // Handle the "Login" button click
        buttonLogin.setOnClickListener(v -> {
            String username = userText.getText().toString();
            String password = passText.getText().toString();

            // Check the database for this specific user
            if (db.checkUser(username, password)) {
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();

                // Move to the next screen (MessageActivity for permissions)
                Intent intent = new Intent(LoginActivity.this, MessageActivity.class);
                intent.putExtra("USERNAME", username); // Pass username to next screen
                startActivity(intent);
                finish(); // Close login screen
            } else {
                Toast.makeText(this, "Invalid Username or Password", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle the "Sign Up" button click (for users without accounts)
        buttonSignUp.setOnClickListener(v -> {
            String username = userText.getText().toString();
            String password = passText.getText().toString();
            String phone = phoneText.getText().toString().trim();
            String heightStr = heightText.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty() || phone.isEmpty() || heightStr.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields to sign up", Toast.LENGTH_SHORT).show();
                return;
            }

            // Veriy height and convert to float
            try {
                float heightInches = Float.parseFloat(heightStr);
                if (heightInches <= 0) {
                    Toast.makeText(this, "Please enter a valid height", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Save user credentials in SQLite & HashMap
                boolean success = db.addUser(username, password, phone, heightInches);
                if (success) {
                    Toast.makeText(this, "Account Created! You can now login.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "User already exists", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Height must be a valid number", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
