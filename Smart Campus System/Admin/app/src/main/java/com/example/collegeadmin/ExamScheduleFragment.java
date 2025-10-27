package com.example.collegeadmin;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aniketjain.weatherapp.R;
import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static android.app.Activity.RESULT_OK;

public class ExamScheduleFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloatingActionButton fab;
    private ExamScheduleAdapter adapter;
    private List<ExamScheduleModel> examList;
    private DatabaseReference examRef;
    private StorageReference secondaryStorageRef;

    private static final int PICK_IMAGE = 101;
    private Uri selectedImageUri = null;
    private ImageView imgPreview;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_exam_schedule, container, false);

        recyclerView = view.findViewById(R.id.examRecyclerView);
        fab = view.findViewById(R.id.fabAddExam);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        examList = new ArrayList<>();
        adapter = new ExamScheduleAdapter(getContext(), examList, this::showEditDialog);
        recyclerView.setAdapter(adapter);

        examRef = FirebaseDatabase.getInstance().getReference("ExamSchedule");

        // Secondary storage bucket setup
        FirebaseApp secondaryApp = FirebaseApp.getInstance("secondary");
        secondaryStorageRef = FirebaseStorage.getInstance(secondaryApp).getReference();

        fab.setOnClickListener(v -> showAddDialog());

        loadExamSchedules();

        return view;
    }

    private void loadExamSchedules() {
        examRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                examList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    ExamScheduleModel model = ds.getValue(ExamScheduleModel.class);
                    if (model != null) {
                        model.setId(ds.getKey());
                        examList.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load exams", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddDialog() {
        showDialog(null);
    }

    private void showEditDialog(ExamScheduleModel model) {
        showDialog(model);
    }

    private void showDialog(ExamScheduleModel editModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_exam, null);
        builder.setView(dialogView);

        EditText edtTitle = dialogView.findViewById(R.id.edtTitle);
        EditText edtDesc = dialogView.findViewById(R.id.edtDescription);
        imgPreview = dialogView.findViewById(R.id.imgPreview);
        Button btnChooseImage = dialogView.findViewById(R.id.btnChooseImage);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        AlertDialog dialog = builder.create();

        if (editModel != null) {
            edtTitle.setText(editModel.getTitle());
            edtDesc.setText(editModel.getDescription());
            if (editModel.getImageUrl() != null && !editModel.getImageUrl().isEmpty()) {
                Glide.with(getContext()).load(editModel.getImageUrl()).into(imgPreview);
            }
        }

        btnChooseImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE);
        });

        btnSave.setOnClickListener(v -> {
            String title = edtTitle.getText().toString();
            String desc = edtDesc.getText().toString();

            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
                Toast.makeText(getContext(), "Title and Description required", Toast.LENGTH_SHORT).show();
                return;
            }

            String id = editModel != null ? editModel.getId() : UUID.randomUUID().toString();
            long timestamp = System.currentTimeMillis();

            ProgressDialog progressDialog = new ProgressDialog(getContext());
            progressDialog.setMessage("Saving...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            if (selectedImageUri != null) {
                StorageReference imageRef = secondaryStorageRef.child("exams/" + id);
                imageRef.putFile(selectedImageUri).addOnSuccessListener(taskSnapshot ->
                        imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            uploadExam(id, title, desc, uri.toString(), timestamp);
                            progressDialog.dismiss();
                            dialog.dismiss();
                        }).addOnFailureListener(e -> progressDialog.dismiss())
                ).addOnFailureListener(e -> progressDialog.dismiss());
            } else {
                String oldImageUrl = editModel != null ? editModel.getImageUrl() : "";
                uploadExam(id, title, desc, oldImageUrl, timestamp);
                progressDialog.dismiss();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void uploadExam(String id, String title, String desc, String imageUrl, long timestamp) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("title", title);
        map.put("description", desc);
        map.put("imageUrl", imageUrl);
        map.put("timestamp", timestamp);

        examRef.child(id).setValue(map);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            imgPreview.setImageURI(selectedImageUri);
        }
    }
}