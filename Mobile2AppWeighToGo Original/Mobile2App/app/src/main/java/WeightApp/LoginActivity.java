package WeightApp; // Change to your actual package name

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mobile2app.R;

public class LoginActivity extends AppCompatActivity {

    // Declare variables for the UI elements in XML
    private EditText userText, passText;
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
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonSignUp = findViewById(R.id.buttonSignUp);

        // LOGIC: Handle the "Login" button click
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

        // LOGIC: Handle the "Sign Up" button click (for users without accounts)
        buttonSignUp.setOnClickListener(v -> {
            String username = userText.getText().toString();
            String password = passText.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                // Save the new user to the persistent SQLite table
                boolean success = db.addUser(username, password);
                if (success) {
                    Toast.makeText(this, "Account Created! You can now login.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "User already exists", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
