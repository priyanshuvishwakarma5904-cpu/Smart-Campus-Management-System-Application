package com.example.collegeadmin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aniketjain.weatherapp.R;
import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LibraryManagerAdapter extends RecyclerView.Adapter<LibraryManagerAdapter.ViewHolder> {

    private Context context;
    private List<BookModel> bookList;
    private OnBookActionListener listener;

    public interface OnBookActionListener {
        void onEdit(BookModel book);
    }

    public LibraryManagerAdapter(Context context, List<BookModel> bookList, OnBookActionListener listener) {
        this.context = context;
        this.bookList = bookList;
        this.listener = listener;
    }

    public void updateData(List<BookModel> newList) {
        this.bookList = new ArrayList<>(newList);  // Replace reference
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public LibraryManagerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LibraryManagerAdapter.ViewHolder holder, int position) {
        BookModel book = bookList.get(position);
        holder.bookName.setText(book.getName());
        holder.bookInfo.setText(book.getInfo());
        holder.bookCategory.setText("Category: " + book.getCategory());

        String dateFormatted = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date(book.getTimestamp()));
        holder.bookTimestamp.setText("Added on: " + dateFormatted);

        holder.bookAvailability.setText(book.isAvailable() ? "Available" : "Not Available");
        holder.bookAvailability.setTextColor(book.isAvailable() ?
                context.getResources().getColor(android.R.color.holo_green_dark) :
                context.getResources().getColor(android.R.color.holo_red_dark));

        if (book.getImageUrl() != null && !book.getImageUrl().isEmpty()) {
            holder.bookImage.setVisibility(View.VISIBLE);
            Glide.with(context).load(book.getImageUrl()).into(holder.bookImage);
        } else {
            holder.bookImage.setVisibility(View.GONE);
        }

        holder.btnDelete.setOnClickListener(v -> {
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Books");
            ref.child(book.getCategory())
                    .child(String.valueOf(book.getTimestamp()))
                    .removeValue();
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(book);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView bookName, bookInfo, bookCategory, bookAvailability, bookTimestamp;
        ImageView bookImage;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            bookName = itemView.findViewById(R.id.bookName);
            bookInfo = itemView.findViewById(R.id.bookInfo);
            bookCategory = itemView.findViewById(R.id.bookCategory);
            bookAvailability = itemView.findViewById(R.id.bookAvailability);
            bookTimestamp = itemView.findViewById(R.id.bookTimestamp);
            bookImage = itemView.findViewById(R.id.bookImage);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
