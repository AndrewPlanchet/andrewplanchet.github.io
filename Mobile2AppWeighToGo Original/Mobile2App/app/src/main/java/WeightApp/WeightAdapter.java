package WeightApp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mobile2app.R;
import java.util.List;

public class WeightAdapter extends RecyclerView.Adapter<WeightAdapter.WeightViewHolder> {

    private List<WeightEntry> weightList;

    public static class WeightEntry {
        public String date;
        public String weight;
        public WeightEntry(String date, String weight) {
            this.date = date;
            this.weight = weight;
        }
    }

    public WeightAdapter(List<WeightEntry> weightList) {
        this.weightList = weightList;
    }

    @NonNull
    @Override
    public WeightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.weight_item, parent, false);
        return new WeightViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WeightViewHolder holder, int position) {
        WeightEntry entry = weightList.get(position);
        holder.textDate.setText(entry.date);
        holder.textWeight.setText(entry.weight + " lbs");
    }

    @Override
    public int getItemCount() {
        return weightList.size();
    }

    public static class WeightViewHolder extends RecyclerView.ViewHolder {
        public TextView textDate, textWeight;
        public WeightViewHolder(View v) {
            super(v);
            textDate = v.findViewById(R.id.textDate);
            textWeight = v.findViewById(R.id.textWeight);
        }
    }
}
