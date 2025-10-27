package com.example.collegeadmin;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

public class LibraryManagerFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView noBooksText;
    private FloatingActionButton fab;
    private List<BookModel> bookList;
    private LibraryManagerAdapter adapter;
    private DatabaseReference bookRef;
    private StorageReference secondaryStorageRef;

    private final String[] categories = {"Computer Science", "Electrical", "Civil", "Mechanical", "IT"};
    private Uri selectedImageUri;
    private ImageView imgPreview;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_library_management, container, false);

        recyclerView = view.findViewById(R.id.libraryRecyclerView);
        fab = view.findViewById(R.id.fabAddBook);


        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        bookList = new ArrayList<>();
        adapter = new LibraryManagerAdapter(getContext(), bookList, this::showEditDialog);
        recyclerView.setAdapter(adapter);

        bookRef = FirebaseDatabase.getInstance().getReference("Books");
        FirebaseApp secondaryApp = FirebaseApp.getInstance("secondary");
        secondaryStorageRef = FirebaseStorage.getInstance(secondaryApp).getReference();

        fab.setOnClickListener(v -> showAddDialog());

        loadBooks();

        return view;
    }

    private void loadBooks() {
        bookList.clear();
        bookRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookList.clear();
                for (DataSnapshot bookSnap : snapshot.getChildren()) {
                    BookModel model = bookSnap.getValue(BookModel.class);
                    if (model != null) {
                        model.setId(bookSnap.getKey());
                        bookList.add(model);
                    }
                }
                adapter.updateData(bookList);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load books", Toast.LENGTH_SHORT).show();
            }
        });
    }



    private void showAddDialog() {
        showDialog(null);
    }

    private void showEditDialog(BookModel model) {
        showDialog(model);
    }

    private void showDialog(BookModel editModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_book, null);
        builder.setView(view);

        EditText edtName = view.findViewById(R.id.edtBookName);
        EditText edtInfo = view.findViewById(R.id.edtBookInfo);
        Spinner spinnerCategory = view.findViewById(R.id.bookCategorySpinner);
        Switch switchAvailable = view.findViewById(R.id.bookAvailabilitySwitch);
        imgPreview = view.findViewById(R.id.bookPreviewImage);
        Button btnSelectImage = view.findViewById(R.id.btnSelectBookImage);
        Button btnSave = view.findViewById(R.id.btnSaveBook);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(categoryAdapter);

        AlertDialog dialog = builder.create();

        if (editModel != null) {
            edtName.setText(editModel.getName());
            edtInfo.setText(editModel.getInfo());
            spinnerCategory.setSelection(categoryAdapter.getPosition(editModel.getCategory()));
            switchAvailable.setChecked(editModel.isAvailable());
            if (editModel.getImageUrl() != null && !editModel.getImageUrl().isEmpty()) {
                Glide.with(getContext()).load(editModel.getImageUrl()).into(imgPreview);
            }
        }

        btnSelectImage.setOnClickListener(v -> openImagePicker());

        btnSave.setOnClickListener(v -> {
            String name = edtName.getText().toString();
            String info = edtInfo.getText().toString();
            String category = spinnerCategory.getSelectedItem().toString().trim();
            boolean available = switchAvailable.isChecked();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(info)) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            ProgressDialog progressDialog = new ProgressDialog(getContext());
            progressDialog.setMessage("Saving...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            String id = editModel != null ? editModel.getId() : UUID.randomUUID().toString();
            long timestamp = System.currentTimeMillis();

            if (selectedImageUri != null) {
                StorageReference imageRef = secondaryStorageRef.child("books/" + id);
                imageRef.putFile(selectedImageUri).addOnSuccessListener(taskSnapshot ->
                        imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            uploadBook(id, name, info, uri.toString(), available, category, timestamp);
                            progressDialog.dismiss();
                            dialog.dismiss();
                        })
                );
            } else {
                String imageUrl = editModel != null ? editModel.getImageUrl() : "";
                uploadBook(id, name, info, imageUrl, available, category, timestamp);
                progressDialog.dismiss();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void uploadBook(String id, String name, String info, String imageUrl, boolean available, String category, long timestamp) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("info", info);
        map.put("imageUrl", imageUrl);
        map.put("available", available);
        map.put("category", category);
        map.put("timestamp", timestamp);

        bookRef.child(String.valueOf(timestamp)).setValue(map);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    imgPreview.setImageURI(selectedImageUri);
                }
            }
    );
}