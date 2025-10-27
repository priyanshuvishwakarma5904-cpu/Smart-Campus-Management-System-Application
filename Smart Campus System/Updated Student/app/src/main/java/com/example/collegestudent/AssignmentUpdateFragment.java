package com.example.collegestudent;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;


public class AssignmentUpdateFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloatingActionButton fab;
    private LectureAdapter adapter;
    private List<LectureModel> lectureList;
    private DatabaseReference lectureRef;
    private StorageReference storageRef;
    private Uri selectedFileUri;
    private boolean isPdfSelected;
    private ImageView previewImage;

    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    selectedFileUri = result.getData().getData();
                    if (selectedFileUri != null) {
                        String type = requireContext().getContentResolver().getType(selectedFileUri);
                        isPdfSelected = type != null && type.contains("pdf");
                        if (!isPdfSelected) {
                            previewImage.setImageURI(selectedFileUri);
                            previewImage.setVisibility(View.VISIBLE);
                        } else {
                            previewImage.setVisibility(View.GONE);
                        }
                    }
                }
            }
    );
    public AssignmentUpdateFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_assignment_update, container, false);

        recyclerView = view.findViewById(R.id.lectureRecyclerView);
        fab = view.findViewById(R.id.fabAddLecture);

        lectureRef = FirebaseDatabase.getInstance().getReference("AssignmentUpdates");

        FirebaseApp secondaryApp = FirebaseApp.getInstance("secondary");
        FirebaseStorage secondaryStorage = FirebaseStorage.getInstance(secondaryApp);
        storageRef = secondaryStorage.getReference("assignment_uploads");

        lectureList = new ArrayList<>();
        adapter = new LectureAdapter(getContext(), lectureList, this::editLectureDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v -> showAddOrEditDialog(null));
        loadLectures();


        return view;
    }

    private void showAddOrEditDialog(@Nullable LectureModel editModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_lecture, null);
        builder.setView(view);

        EditText edtTitle = view.findViewById(R.id.edtLectureTitle);
        EditText edtDesc = view.findViewById(R.id.edtLectureDesc);
        Button btnChooseFile = view.findViewById(R.id.btnChooseLectureFile);
        Button btnSave = view.findViewById(R.id.btnSaveLecture);
        previewImage = view.findViewById(R.id.lectureImagePreview);

        AlertDialog dialog = builder.create();

        if (editModel != null) {
            edtTitle.setText(editModel.getTitle());
            edtDesc.setText(editModel.getDescription());
            if ("image".equals(editModel.getFileType()) && editModel.getFileUrl() != null) {
                previewImage.setVisibility(View.VISIBLE);
                Glide.with(getContext()).load(editModel.getFileUrl()).into(previewImage);
            }
        }

        btnChooseFile.setOnClickListener(v -> openFilePicker());

        btnSave.setOnClickListener(v -> {
            String title = edtTitle.getText().toString();
            String desc = edtDesc.getText().toString();

            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
                Toast.makeText(getContext(), "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            ProgressDialog pd = new ProgressDialog(getContext());
            pd.setMessage("Uploading...");
            pd.setCancelable(false);
            pd.show();

            String id = editModel != null ? editModel.getId() : UUID.randomUUID().toString();
            long timestamp = System.currentTimeMillis();
            String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

            if (selectedFileUri != null) {
                String extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(requireContext().getContentResolver().getType(selectedFileUri));
                StorageReference ref = storageRef.child(id + "." + extension);
                ref.putFile(selectedFileUri).addOnSuccessListener(taskSnapshot ->
                        ref.getDownloadUrl().addOnSuccessListener(uri -> {
                            LectureModel lecture = new LectureModel(id, title, desc, uri.toString(), isPdfSelected ? "pdf" : "image", date, timestamp);
                            lectureRef.child(id).setValue(lecture);
                            pd.dismiss();
                            dialog.dismiss();
                            resetSelection();
                        })
                ).addOnFailureListener(e -> {
                    pd.dismiss();
                    Toast.makeText(getContext(), "Failed to upload file", Toast.LENGTH_SHORT).show();
                });
            } else {
                String existingUrl = editModel != null ? editModel.getFileUrl() : "";
                String fileType = editModel != null ? editModel.getFileType() : "";
                LectureModel lecture = new LectureModel(id, title, desc, existingUrl, fileType, date, timestamp);
                lectureRef.child(id).setValue(lecture);
                pd.dismiss();
                dialog.dismiss();
                resetSelection();
            }
        });

        dialog.show();
    }

    private void editLectureDialog(LectureModel model) {
        showAddOrEditDialog(model);
    }

    private void resetSelection() {
        selectedFileUri = null;
        isPdfSelected = false;
        if (previewImage != null) {
            previewImage.setImageDrawable(null);
            previewImage.setVisibility(View.GONE);
        }
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf,image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        filePickerLauncher.launch(Intent.createChooser(intent, "Select File"));
    }

    private void loadLectures() {
        lectureRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                lectureList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    LectureModel model = snap.getValue(LectureModel.class);
                    if (model != null) {
                        lectureList.add(model);
                    }
                }
                adapter.updateList(lectureList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load lectures", Toast.LENGTH_SHORT).show();
            }
        });
    }



}