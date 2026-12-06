package WeightApp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mobile2app.R;
import java.util.List;

public class WeightAdapter extends RecyclerView.Adapter<WeightAdapter.WeightViewHolder> {

    // Create list for weight items
    private List<WeightEntry> weightList;

    // Hold username to make sure display user's data
    private String currentUsername;

    // Weight items for holding weight data
    public static class WeightEntry {
        public String date;
        public String weight;
        public WeightEntry(String date, String weight) {
            this.date = date;
            this.weight = weight;
        }
    }

    // Create adapter with the user's data
    public WeightAdapter(List<WeightEntry> weightList, String username) {
        this.weightList = weightList;
        this.currentUsername = username;
    }

    // Create viewholder for weight items
    @NonNull
    @Override
    public WeightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.weight_item, parent, false);
        return new WeightViewHolder(view);
    }

    // Fill the viewholder with the data
    @Override
    public void onBindViewHolder(@NonNull WeightViewHolder holder, int position) {
        WeightEntry entry = weightList.get(position);
        holder.textDate.setText(entry.date);
        holder.textWeight.setText(entry.weight + " lbs");

        // Launch DailyLogActivity when the row is clicked
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, DailyLogActivity.class);

            intent.putExtra("USERNAME", currentUsername);
            intent.putExtra("SELECTED_DATE", entry.date);
            intent.putExtra("SELECTED_WEIGHT", entry.weight);

            context.startActivity(intent);
        });
    }

    // Find number of weight items
    @Override
    public int getItemCount() {

        return weightList.size();
    }

    // Fill the items with the data
    public static class WeightViewHolder extends RecyclerView.ViewHolder {
        public TextView textDate, textWeight;
        public WeightViewHolder(View v) {
            super(v);
            textDate = v.findViewById(R.id.textDate);
            textWeight = v.findViewById(R.id.textWeight);
        }
    }
}
