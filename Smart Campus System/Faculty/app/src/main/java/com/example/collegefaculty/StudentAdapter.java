package com.example.collegefaculty;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aniketjain.weatherapp.R;
import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    private Context context;
    private List<StudentModel> studentList;

    public StudentAdapter(Context context, List<StudentModel> studentList) {
        this.context = context;
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public StudentAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentAdapter.ViewHolder holder, int position) {
        StudentModel student = studentList.get(position);

        holder.studentName.setText(student.getName());
        holder.studentEmail.setText("Email: " + student.getEmail());
        holder.studentPhone.setText("Phone: " + student.getMno());
        holder.studentBranch.setText("Branch: " + student.getBranch());
        holder.studentYear.setText("Year: " + student.getYear());
        holder.studentGender.setText("Gender: " + student.getGender());

        Glide.with(context)
                .load(student.getImageurl())
                .placeholder(R.drawable.profile_nav_logo)
                .into(holder.studentImage);

        holder.btnDelete.setOnClickListener(v -> {
            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("Student")
                    .child(student.getUid());
            ref.removeValue();
            Toast.makeText(context, "Student Deleted", Toast.LENGTH_SHORT).show();
        });

        holder.btnDisable.setOnClickListener(v -> {
            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("Student")
                    .child(student.getUid());
            ref.child("disabled").setValue(true);
            Toast.makeText(context, "Student Disabled", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView studentName, studentEmail, studentPhone, studentBranch, studentYear, studentGender;
        CircleImageView studentImage;
        Button btnDelete, btnDisable;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            studentName = itemView.findViewById(R.id.studentName);
            studentEmail = itemView.findViewById(R.id.studentEmail);
            studentPhone = itemView.findViewById(R.id.studentPhone);
            studentBranch = itemView.findViewById(R.id.studentBranch);
            studentYear = itemView.findViewById(R.id.studentYear);
            studentGender = itemView.findViewById(R.id.studentGender);
            studentImage = itemView.findViewById(R.id.studentImage);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnDisable = itemView.findViewById(R.id.btnDisable);
        }
    }
}
