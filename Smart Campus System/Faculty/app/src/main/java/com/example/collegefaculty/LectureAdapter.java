package com.example.collegefaculty;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LectureAdapter extends RecyclerView.Adapter<LectureAdapter.ViewHolder> {

    private Context context;
    private List<LectureModel> list;
    private OnLectureActionListener listener;

    public interface OnLectureActionListener {
        void onEdit(LectureModel lecture);
    }

    public LectureAdapter(Context context, List<LectureModel> list, OnLectureActionListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    public void updateList(List<LectureModel> newList) {
        this.list = new ArrayList<>(newList); // Avoid reference clearing issue
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_lecture, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LectureModel model = list.get(position);
        holder.title.setText(model.getTitle());
        holder.description.setText(model.getDescription());

        String dateFormatted = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date(model.getTimestamp()));
        holder.timestamp.setText("Posted on: " + dateFormatted);

        if (model.getFileUrl() != null && !model.getFileUrl().isEmpty()) {
            if ("image".equals(model.getFileType())) {
                holder.imageView.setVisibility(View.VISIBLE);
                Glide.with(context).load(model.getFileUrl()).into(holder.imageView);
                holder.pdfButton.setVisibility(View.GONE);
            } else if ("pdf".equals(model.getFileType())) {
                holder.imageView.setVisibility(View.GONE);
                holder.pdfButton.setVisibility(View.VISIBLE);
                holder.pdfButton.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse(model.getFileUrl()));
                    context.startActivity(intent);
                });
            }
        } else {
            holder.imageView.setVisibility(View.GONE);
            holder.pdfButton.setVisibility(View.GONE);
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(model);
        });

        holder.btnDelete.setOnClickListener(v -> {
            FirebaseDatabase.getInstance().getReference("LectureUpdates")
                    .child(model.getId())
                    .removeValue();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, timestamp;
        ImageView imageView;
        Button pdfButton, btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtLectureTitle);
            description = itemView.findViewById(R.id.txtLectureDesc);
            timestamp = itemView.findViewById(R.id.txtLectureDate);
            imageView = itemView.findViewById(R.id.lectureImage);
            pdfButton = itemView.findViewById(R.id.btnDownloadPdf);
            btnEdit = itemView.findViewById(R.id.btnEditLecture);
            btnDelete = itemView.findViewById(R.id.btnDeleteLecture);
        }
    }
}
