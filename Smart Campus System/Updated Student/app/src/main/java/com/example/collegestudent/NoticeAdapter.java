package com.example.collegestudent;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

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

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.ViewHolder> {

    private Context context;
    private List<NoticeModel> list;
    private OnNoticeAction listener;

    public interface OnNoticeAction {
        void onEdit(NoticeModel model);
    }

    public NoticeAdapter(Context context, List<NoticeModel> list, OnNoticeAction listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    public void updateList(List<NoticeModel> newList) {
        this.list = new ArrayList<>(newList); // ✅ create a fresh copy
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_notice, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NoticeModel model = list.get(position);
        holder.noticeTitle.setText(model.getTitle());
        holder.noticeDescription.setText(model.getDescription());

        Log.d("RECYCLER_RENDER", "Binding title: " + model.getTitle());


        String formatted = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date(model.getTimestamp()));
        holder.noticeTimestamp.setText("Posted on: " + formatted);

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(model));

        holder.btnDelete.setOnClickListener(v -> {
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Notices");
            ref.child(model.getId()).removeValue();
        });
    }

    @Override
    public int getItemCount() {
        Log.d("DEBUG_NOTICE", "Adapter item count: " + list.size());
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView noticeTitle, noticeDescription, noticeTimestamp;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            noticeTitle = itemView.findViewById(R.id.noticeTitle);
            noticeDescription = itemView.findViewById(R.id.noticeDescription);
            noticeTimestamp = itemView.findViewById(R.id.noticeTimestamp);
            btnEdit = itemView.findViewById(R.id.btnEditNotice);
            btnDelete = itemView.findViewById(R.id.btnDeleteNotice);
        }
    }
}
