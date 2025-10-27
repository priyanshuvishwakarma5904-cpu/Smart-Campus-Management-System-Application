package com.example.collegeadmin;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class FacultyAdapter extends RecyclerView.Adapter<FacultyAdapter.ViewHolder> {

    private Context context;
    private List<TeacherModel> list;

    public FacultyAdapter(Context context, List<TeacherModel> list) {
        this.context = context;
        this.list = list;
    }

    public void updateList(List<TeacherModel> newList) {
        this.list = new ArrayList<>(newList); // create a new copy to avoid clearing shared reference
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_faculty, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TeacherModel model = list.get(position);

        holder.name.setText(model.getName());
        holder.email.setText(model.getEmail());
        holder.phone.setText("Phone: +91 " + model.getMobileNumber());
        holder.branch.setText("Branch: " + model.getBranch());
        holder.year.setText("Year: " + model.getYear());
        holder.teacherId.setText("Teacher ID: " + model.getTeacherId());

        Glide.with(context).load(model.getImageUrl())
                .placeholder(R.drawable.profile_nav_logo)
                .into(holder.profileImage);

        holder.btnDelete.setOnClickListener(v -> {
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Faculty");
            ref.child(model.getTeacherId()).removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show());
        });

        holder.btnDisable.setOnClickListener(v -> {
            Toast.makeText(context, "Faculty Disabled (not implemented)", Toast.LENGTH_SHORT).show();
            // Future: update "status" field or move to "DisabledFaculty" node
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, email, phone, branch, year, teacherId;
        CircleImageView profileImage;
        Button btnDisable, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.facultyName);
            email = itemView.findViewById(R.id.facultyEmail);
            phone = itemView.findViewById(R.id.facultyPhone);
            branch = itemView.findViewById(R.id.facultyBranch);
            year = itemView.findViewById(R.id.facultyYear);
            teacherId = itemView.findViewById(R.id.facultyID);
            profileImage = itemView.findViewById(R.id.facultyImage);
            btnDisable = itemView.findViewById(R.id.btnDisable);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
