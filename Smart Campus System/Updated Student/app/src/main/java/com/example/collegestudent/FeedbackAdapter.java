package com.example.collegestudent;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aniketjain.weatherapp.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.ViewHolder> {

    private Context context;
    private List<FeedbackModel> list;
    private OnFeedbackEdit listener;

    public interface OnFeedbackEdit {
        void onEdit(FeedbackModel model);
    }

    public FeedbackAdapter(Context context, List<FeedbackModel> list, OnFeedbackEdit listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    public void updateList(List<FeedbackModel> newList) {
        this.list = new ArrayList<>(newList); // Important: Don't clear original reference
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_feedback, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FeedbackModel model = list.get(position);

        holder.title.setText(model.getTitle());
        holder.description.setText(model.getDescription());
        holder.ratingBar.setRating(model.getRating());
        String formattedDate = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date(model.getTimestamp()));
        holder.date.setText("Date: " + formattedDate);

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(model);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete")
                    .setMessage("Are you sure you want to delete this feedback?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        DatabaseReference ref = FirebaseDatabase.getInstance()
                                .getReference("StudentFeedback");
                        ref.child(model.getId()).removeValue();
                        Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, date;
        RatingBar ratingBar;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtFeedbackTitle);
            description = itemView.findViewById(R.id.txtFeedbackDesc);
            date = itemView.findViewById(R.id.txtFeedbackDate);
            ratingBar = itemView.findViewById(R.id.ratingBarItem);
            btnEdit = itemView.findViewById(R.id.btnEditFeedback);
            btnDelete = itemView.findViewById(R.id.btnDeleteFeedback);
        }
    }
}

