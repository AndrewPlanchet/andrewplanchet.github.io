package WeightApp;


import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobile2app.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WeightLogActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String currentUsername;
    private EditText editCurrentWeight, editTargetWeight;
    private RecyclerView recyclerView;
    // You will need a custom Adapter to display data in the RecyclerView
    private WeightAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_screen);

        db = new DatabaseHelper(this);
        currentUsername = getIntent().getStringExtra("USERNAME");

        // Initialize UI elements from XML
        editCurrentWeight = findViewById(R.id.editWeightNumber);
        editTargetWeight = findViewById(R.id.editTargetNumber);
        recyclerView = findViewById(R.id.weightRecyclerView);
        Button btnAdd = findViewById(R.id.buttonAddWeight);
        Button btnGoal = findViewById(R.id.buttonChangeTarget);
        ImageButton btnDelete = findViewById(R.id.buttonDeleteEntry);

        // Set up the Grid
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        refreshGrid();

        // CREATE: Add new weight to database via Dialog
        btnAdd.setOnClickListener(v -> showUpdateDialog(false));

        // UPDATE: Change Goal via Dialog
        btnGoal.setOnClickListener(v -> showUpdateDialog(true));

        // DELETE: Remove the last entry from the database
        btnDelete.setOnClickListener(v -> {

            db.deleteLastEntry(currentUsername);
            refreshGrid();
            Toast.makeText(this, "Entry Removed", Toast.LENGTH_SHORT).show();
        });
    }

    private void refreshGrid() {
        // This method queries the DB and updates the RecyclerView
        adapter = new WeightAdapter(db.getAllWeights(currentUsername));
        recyclerView.setAdapter(adapter);

        // Also update the EditText values from DB
        String lastWeight = db.getAllWeights(currentUsername).isEmpty() ? "" : db.getAllWeights(currentUsername).get(0).weight;
        editCurrentWeight.setText(lastWeight);
        editTargetWeight.setText(db.getGoal(currentUsername));
    }

    private void showUpdateDialog(boolean isGoalUpdate) {
        // Create the dialog builder
        AlertDialog.Builder builder = new AlertDialog.Builder(this);


        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.edit_weight, null); // Replace with your XML file name
        builder.setView(dialogView);

        // Link the UI elements to the edit_weight xml
        TextView title = dialogView.findViewById(R.id.dialogTitle);
        EditText inputField = dialogView.findViewById(R.id.editDialogWeight);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        // Change title based on which button was clicked
        title.setText(isGoalUpdate ? "Update Goal Weight" : "Add Current Weight");

        AlertDialog alertDialog = builder.create();

        // Set up the Save button logic
        btnSave.setOnClickListener(v -> {
            String newValue = inputField.getText().toString();
            if (!newValue.isEmpty()) {
                if (isGoalUpdate) {
                    // Update the goal in the database or shared preferences
                    db.setGoal(currentUsername, newValue);
                    refreshGrid(); // Refresh to update the display
                    checkGoalReached(newValue);
                } else {
                    // Add a new entry to your weight_data table
                    String date = new SimpleDateFormat("MM-dd", Locale.getDefault()).format(new Date());
                    db.addWeight(currentUsername, date, newValue);
                    refreshGrid(); // Refresh your RecyclerView grid
                    checkGoalReached(newValue);
                }
                alertDialog.dismiss();
                Toast.makeText(this, "Saved successfully", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> alertDialog.dismiss());

        alertDialog.show();
    }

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

            // Logic: Goal reached if current weight <= goal weight
            if (currentWeight <= goal) {
                SMSHelper.sendGoalReachedSMS(this);
                Toast.makeText(this, "Goal Reached! SMS Notification Sent.", Toast.LENGTH_LONG).show();
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }
}