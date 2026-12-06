package WeightApp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mobile2app.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DailyLogActivity extends AppCompatActivity {

    // Create Variables
    private TextView dateDisplay;
    private TextView weightDisplay;
    private TextView stepDisplay;
    private TextView calorieDisplay;


    private String username;
    private String selectedDate;
    private String selectedWeight;

    private DatabaseHelper db;

    // Create page
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.daily_log);

        db = new DatabaseHelper(this);

        dateDisplay = findViewById(R.id.dateDisplay);
        weightDisplay = findViewById(R.id.weightDisplay);
        stepDisplay = findViewById(R.id.stepDisplay);
        calorieDisplay = findViewById(R.id.calorieDisplay);

        Intent intent = getIntent();
        if (intent != null) {
            username = intent.getStringExtra("USERNAME");
            selectedDate = intent.getStringExtra("SELECTED_DATE");
            selectedWeight = intent.getStringExtra("SELECTED_WEIGHT");
        }

        if (selectedDate == null) {
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        }
        if (selectedWeight == null || selectedWeight.isEmpty()) {
            selectedWeight = "0";
        }

        // Display date and weight passed from WeightAdapter
        dateDisplay.setText(selectedDate);
        weightDisplay.setText("Weight: " + selectedWeight + " lbs");

        // Load steps and calories from the HashMap/TreeMap cache for this user & date
        loadStepsAndCalories(username, selectedDate);
    }

    // Handle getting the steps and calories from the cache
    private void loadStepsAndCalories(String user, String date) {
        int steps = 0;
        int calories = 0;

        DatabaseHelper.DailyLog log = db.getDailyLog(user, date);
        if (log != null) {
            steps = log.steps;
            calories = log.calories;

            // Update weight from cache if a valid value is stored there
            if (log.weight != null && !log.weight.isEmpty()) {
                weightDisplay.setText("Weight: " + log.weight + " lbs");
            }
        }
        stepDisplay.setText(String.format(Locale.getDefault(), "Steps: %,d", steps));
        calorieDisplay.setText(String.format(Locale.getDefault(), "Calories: %,d", calories));
    }
}
