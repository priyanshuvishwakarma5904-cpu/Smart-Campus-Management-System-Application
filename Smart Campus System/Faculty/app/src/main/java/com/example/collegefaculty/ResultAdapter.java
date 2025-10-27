package com.example.collegefaculty;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aniketjain.weatherapp.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ViewHolder> {

    private Context context;
    private List<ResultModel> resultList;
    private OnItemActionListener listener;

    public interface OnItemActionListener {
        void onEdit(ResultModel result);
    }

    public ResultAdapter(Context context, List<ResultModel> resultList, OnItemActionListener listener) {
        this.context = context;
        this.resultList = resultList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ResultAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultAdapter.ViewHolder holder, int position) {
        ResultModel result = resultList.get(position);

        holder.resultTitle.setText(result.getTitle());
        holder.resultDescription.setText(result.getDescription());

        String dateFormatted = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date(result.getTimestamp()));
        holder.resultDate.setText("Date: " + dateFormatted);

        // Show "View Link" if URL is present
        if (result.getUrl() != null && !result.getUrl().trim().isEmpty()) {
            holder.btnViewLink.setVisibility(View.VISIBLE);
            holder.btnViewLink.setOnClickListener(v -> {
                try {
                    String url = result.getUrl().trim();
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "https://" + url; // Prepend scheme if missing
                    }
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    context.startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(context, "Invalid URL", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            holder.btnViewLink.setVisibility(View.GONE);
        }


        // Delete result
        holder.btnDelete.setOnClickListener(v -> {
            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("Results")
                    .child(result.getId());
            ref.removeValue();
        });

        // Edit result
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(result);
            }
        });
    }

    @Override
    public int getItemCount() {
        return resultList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView resultTitle, resultDescription, resultDate;
        Button btnViewLink, btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            resultTitle = itemView.findViewById(R.id.resultTitle);
            resultDescription = itemView.findViewById(R.id.resultDescription);
            resultDate = itemView.findViewById(R.id.resultDate);
            btnViewLink = itemView.findViewById(R.id.btnViewLink);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
