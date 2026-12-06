package WeightApp;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobile2app.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

    public class WeightLogActivity extends AppCompatActivity implements SensorEventListener {

        // Step Tracker Constants
        private static final int PERMISSION_REQUEST_ACTIVITY_RECOGNITION = 1;
        public static final String PREFS_NAME = "StepTrackerPrefs";
        private static final String KEY_SAVED_DATE = "saved_date";
        private static final String KEY_BASELINE_STEPS = "baseline_steps";

        // Database & User Variables
        private DatabaseHelper db;
        private String currentUsername;
        private double currentWeightLbs = 0.0;

        private double userHeightInches = 0.0;



        // UI Elements
        private EditText editCurrentWeight, editTargetWeight;
        private TextView stepDisplay, calorieDisplay;
        private RecyclerView recyclerView;
        private WeightAdapter adapter;

        // Sensor & Preferences
        private SensorManager sensorManager;
        private Sensor stepCounterSensor;
        private SharedPreferences sharedPreferences;

        // Create page
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.main_screen);

            db = new DatabaseHelper(this);
            currentUsername = getIntent().getStringExtra("USERNAME");
            sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);



            userHeightInches = db.getUserHeight(currentUsername);

            // Initialize UI Elements
            editCurrentWeight = findViewById(R.id.editWeightNumber);
            editTargetWeight = findViewById(R.id.editTargetNumber);
            stepDisplay = findViewById(R.id.stepDisplay);
            calorieDisplay = findViewById(R.id.calorieDisplay);
            recyclerView = findViewById(R.id.weightRecyclerView);
            Button btnAdd = findViewById(R.id.buttonAddWeight);
            Button btnGoal = findViewById(R.id.buttonChangeTarget);
            ImageButton btnDelete = findViewById(R.id.buttonDeleteEntry);

            // Set up the Weight Table
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            refreshGrid();

            // Set up Button Listeners
            btnAdd.setOnClickListener(v -> showUpdateDialog(false));
            btnGoal.setOnClickListener(v -> showUpdateDialog(true));
            btnDelete.setOnClickListener(v -> {
                db.deleteLastEntry(currentUsername);
                refreshGrid();
                Toast.makeText(this, "Entry Removed", Toast.LENGTH_SHORT).show();
            });

            // Initialize Step Counter Sensor
            setupStepCounter();
        }

        // Start Step counter
        private void setupStepCounter() {
            // Show saved steps for today immediately before the next sensor tick
            String todayDate = getTodayDateString();
            int savedStepsToday = sharedPreferences.getInt("steps_" + todayDate, 0);
            updateStepAndCalorieUI(savedStepsToday);

            // Check Activity Recognition permission on Android 10+ before accessing sensor
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (androidx.core.content.ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                        != PackageManager.PERMISSION_GRANTED) {
                    
                    stepDisplay.setText("Steps: 0 (Tap to Enable)");
                    stepDisplay.setOnClickListener(v -> {
                        ActivityCompat.requestPermissions(
                                this,
                                new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                                PERMISSION_REQUEST_ACTIVITY_RECOGNITION
                        );
                    });
                    return;
                }
            }

            // Implement Sensor
            sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
            if (sensorManager != null) {
                stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            }

            // Handle sensor startup error (e.g. on Emulators or devices without step sensor)
            if (stepCounterSensor == null) {
                stepDisplay.setText(String.format(Locale.getDefault(), "Steps: %,d (Tap for +100)", savedStepsToday));
                stepDisplay.setOnClickListener(v -> {
                    int currentSteps = sharedPreferences.getInt("steps_" + getTodayDateString(), 0) + 100;
                    sharedPreferences.edit().putInt("steps_" + getTodayDateString(), currentSteps).apply();
                    updateStepAndCalorieUI(currentSteps);
                    Toast.makeText(this, "+100 Steps Added (Simulated)", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            registerStepSensor();
        }

        // Handle sensor permission response
        @Override
        public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
            if (requestCode == PERMISSION_REQUEST_ACTIVITY_RECOGNITION) {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "Step Permission Granted!", Toast.LENGTH_SHORT).show();
                    setupStepCounter(); // Re-run to initialize sensor
                } else {
                    stepDisplay.setText("Steps: 0 (Permission Denied - Tap to retry)");
                    stepDisplay.setOnClickListener(v -> {
                        ActivityCompat.requestPermissions(
                                this,
                                new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                                PERMISSION_REQUEST_ACTIVITY_RECOGNITION
                        );
                    });
                }
            }
        }

        // Handle Sensor change
        @Override
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
                float totalStepsSinceBoot = event.values[0];
                String todayDate = getTodayDateString();

                String savedDate = sharedPreferences.getString(KEY_SAVED_DATE, "");
                float baselineSteps = sharedPreferences.getFloat(KEY_BASELINE_STEPS, -1f);

                // Reset baseline at midnight / on a new date
                if (!todayDate.equals(savedDate) || baselineSteps < 0) {

                    // If it's a date change save yesterday's full metrics to the database FIRST
                    if (!todayDate.equals(savedDate) && !savedDate.isEmpty() && baselineSteps >= 0) {
                        int finalStepsYesterday = sharedPreferences.getInt("steps_" + savedDate, 0);
                        int finalCaloriesYesterday = sharedPreferences.getInt("calories_" + savedDate, 0);

                        if (currentUsername != null && finalStepsYesterday > 0) {
                            db.saveDailyMetrics(currentUsername, savedDate, finalStepsYesterday, finalCaloriesYesterday);
                        }
                    }

                    // Now it is safe to reset baseline numbers for the new day
                    baselineSteps = totalStepsSinceBoot;
                    sharedPreferences.edit()
                            .putString(KEY_SAVED_DATE, todayDate)
                            .putFloat(KEY_BASELINE_STEPS, baselineSteps)
                            .apply();
                }

                // Handle phone reboot
                if (totalStepsSinceBoot < baselineSteps) {
                    baselineSteps = 0f;
                    sharedPreferences.edit()
                            .putFloat(KEY_BASELINE_STEPS, baselineSteps)
                            .apply();
                }

                int dailySteps = (int) (totalStepsSinceBoot - baselineSteps);

                // Save steps keyed by today's date so DailyLogActivity can read it
                sharedPreferences.edit()
                        .putInt("steps_" + todayDate, dailySteps)
                        .apply();

                updateStepAndCalorieUI(dailySteps);
            }
        }

        // Keep the display up to date and displaying correct steps
        private void updateStepAndCalorieUI(int dailySteps) {
            stepDisplay.setText(String.format(Locale.getDefault(), "Steps: %,d", dailySteps));

            //Calculate calories using current weight if available
            double weightForCalc = (currentWeightLbs > 0) ? currentWeightLbs : 150.0;
            double weightKg = weightForCalc * 0.453592;
            double userHeightCm = userHeightInches * 2.54;
            double strideMeters = (userHeightCm / 100.0) * 0.414;
            double distanceKm = (dailySteps * strideMeters) / 1000.0;
            int caloriesBurned = (int) Math.round(distanceKm * weightKg * 1.03);

            // Save calculated calories for today as well
            String todayDate = getTodayDateString();
            sharedPreferences.edit()
                    .putInt("calories_" + todayDate, caloriesBurned)
                    .apply();

            calorieDisplay.setText(String.format(Locale.getDefault(), "Calories: %,d", caloriesBurned));

            // Persist to database in real-time so DailyLogActivity can load them immediately
            if (currentUsername != null && !currentUsername.isEmpty()) {
                db.saveDailyMetrics(currentUsername, todayDate, dailySteps, caloriesBurned);
            }
        }

        // Keep weight grid updated
        private void refreshGrid() {
            List<WeightAdapter.WeightEntry> weights = db.getAllWeights(currentUsername);
            adapter = new WeightAdapter(weights, currentUsername);
            recyclerView.setAdapter(adapter);

            String lastWeight = weights.isEmpty() ? "" : weights.get(0).weight;
            editCurrentWeight.setText(lastWeight);
            editTargetWeight.setText(db.getGoal(currentUsername));

            try {
                currentWeightLbs = lastWeight.isEmpty() ? 0.0 : Double.parseDouble(lastWeight);
            } catch (NumberFormatException e) {
                currentWeightLbs = 0.0;
            }
        }

        // Handle weight entry pop up
        private void showUpdateDialog(boolean isGoalUpdate) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            View dialogView = getLayoutInflater().inflate(R.layout.edit_weight, null);
            builder.setView(dialogView);

            TextView title = dialogView.findViewById(R.id.dialogTitle);
            EditText inputField = dialogView.findViewById(R.id.editDialogWeight);
            Button btnSave = dialogView.findViewById(R.id.btnSave);
            Button btnCancel = dialogView.findViewById(R.id.btnCancel);

            title.setText(isGoalUpdate ? "Update Goal Weight" : "Add Current Weight");

            AlertDialog alertDialog = builder.create();

            // Handle on save button click for weight entry
            btnSave.setOnClickListener(v -> {
                String newValue = inputField.getText().toString().trim();
                if (!newValue.isEmpty()) {
                    if (isGoalUpdate) {
                        db.setGoal(currentUsername, newValue);
                        refreshGrid();
                        checkGoalReached(newValue);
                    } else {
                        String date = getTodayDateString();
                        db.addWeight(currentUsername, date, newValue);
                        refreshGrid();
                        checkGoalReached(newValue);
                    }
                    // Recalculate today's calories with the updated weight
                    int savedStepsToday = sharedPreferences.getInt("steps_" + getTodayDateString(), 0);
                    updateStepAndCalorieUI(savedStepsToday);

                    alertDialog.dismiss();
                    Toast.makeText(this, "Saved successfully", Toast.LENGTH_SHORT).show();
                }
            });

            // Handle cancel button
            btnCancel.setOnClickListener(v -> alertDialog.dismiss());
            alertDialog.show();
        }

        // Handle weight goal being reached
        private void checkGoalReached(String currentOrNewGoal) {
            String goalStr = db.getGoal(currentUsername);
            if (goalStr.isEmpty()) return;

            try {
                double goal = Double.parseDouble(goalStr);
                double currentWeight;

                // If there are weights in history, use the most recent one
                if (!db.getAllWeights(currentUsername).isEmpty()) {
                    currentWeight = Double.parseDouble(db.getAllWeights(currentUsername).get(0).weight);
                } else {
                    // If adding first weight, compare it directly
                    currentWeight = Double.parseDouble(currentOrNewGoal);
                }

                // Goal reached if current weight <= goal weight
                if (currentWeight <= goal) {
                    SMSHelper.sendGoalReachedSMS(this, currentUsername);
                    Toast.makeText(this, "Goal Reached! SMS Notification Sent.", Toast.LENGTH_LONG).show();
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        // Get today's date
        private String getTodayDateString() {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        }

    // Handle sensor accuracy
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    // App resume
    @Override
    protected void onResume() {
        super.onResume();
        registerStepSensor();
    }

    // App pause
    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    // Register sensor
    private void registerStepSensor() {
        if (stepCounterSensor != null && sensorManager != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

}