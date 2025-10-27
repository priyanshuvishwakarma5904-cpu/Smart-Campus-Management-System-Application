package com.example.collegefaculty;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aniketjain.weatherapp.R;
import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExamScheduleAdapter extends RecyclerView.Adapter<ExamScheduleAdapter.ViewHolder> {

    private Context context;
    private List<ExamScheduleModel> examList;
    private OnItemActionListener listener;

    public interface OnItemActionListener {
        void onEdit(ExamScheduleModel model);
    }

    public ExamScheduleAdapter(Context context, List<ExamScheduleModel> examList, OnItemActionListener listener) {
        this.context = context;
        this.examList = examList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExamScheduleAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_exam_schedule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamScheduleAdapter.ViewHolder holder, int position) {
        ExamScheduleModel model = examList.get(position);

        holder.examTitle.setText(model.getTitle());
        holder.examDescription.setText(model.getDescription());

        String formattedDate = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date(model.getTimestamp()));
        holder.examTimestamp.setText("Date: " + formattedDate);

        if (model.getImageUrl() != null && !model.getImageUrl().trim().isEmpty()) {
            holder.examImage.setVisibility(View.VISIBLE);
            Glide.with(context)
                    .load(model.getImageUrl())
                    .placeholder(R.drawable.profile_nav_logo)
                    .into(holder.examImage);
        } else {
            holder.examImage.setVisibility(View.GONE);
        }

        holder.btnDelete.setOnClickListener(v -> {
            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("ExamSchedule")
                    .child(model.getId());
            ref.removeValue();
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(model);
            }
        });
    }

    @Override
    public int getItemCount() {
        return examList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView examTitle, examDescription, examTimestamp;
        ImageView examImage;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            examTitle = itemView.findViewById(R.id.examTitle);
            examDescription = itemView.findViewById(R.id.examDescription);
            examTimestamp = itemView.findViewById(R.id.examTimestamp);
            examImage = itemView.findViewById(R.id.examImage);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
