package com.example.collegefaculty;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;

import com.aniketjain.weatherapp.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.IOException;
import java.util.UUID;

public class Register extends AppCompatActivity {

    EditText name, email, pass, repass, phone, facid;
    Spinner yearSpinner, branchSpinner;
    RadioGroup genderGroup;
    ImageView profileImage;
    Button selectImageBtn;

    View CreateAccount_Button;
    TextView CreateAccount_Text, login;
    ProgressDialog progressDialog;
    Uri imageUri;

    FirebaseAuth firebaseAuth;
    FirebaseDatabase primaryDatabase;
    DatabaseReference myRef;
    StorageReference secondaryStorageRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // UI Initialization
        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.phone);
        pass = findViewById(R.id.password);
        repass = findViewById(R.id.repassword);
        facid = findViewById(R.id.facultyid);
        login = findViewById(R.id.login);
        CreateAccount_Text = findViewById(R.id.buttonText);
        CreateAccount_Button = findViewById(R.id.login_button);
        yearSpinner = findViewById(R.id.yearSpinner);
        branchSpinner = findViewById(R.id.branchSpinner);
        genderGroup = findViewById(R.id.genderGroup);
        profileImage = findViewById(R.id.profileImage);
        selectImageBtn = findViewById(R.id.selectImageBtn);

        // Spinner Data
        yearSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select Year", "FY", "SY", "TY"}));
        branchSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select Branch", "Computer", "IT", "Civil", "Electrical", "E&TC"}));

        // Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        primaryDatabase = FirebaseDatabase.getInstance();
        myRef = primaryDatabase.getReference();

        FirebaseApp secondaryApp = FirebaseApp.getInstance("secondary");
        secondaryStorageRef = FirebaseStorage.getInstance(secondaryApp).getReference();

        // Events
        selectImageBtn.setOnClickListener(v -> openGallery());
        CreateAccount_Button.setOnClickListener(v -> registerFaculty());
        login.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                        profileImage.setImageBitmap(bitmap);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });

    private void registerFaculty() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Registering...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        String nameStr = name.getText().toString();
        String emailStr = email.getText().toString();
        String phoneStr = phone.getText().toString();
        String password = pass.getText().toString();
        String repassword = repass.getText().toString();
        String yearStr = yearSpinner.getSelectedItem().toString();
        String branchStr = branchSpinner.getSelectedItem().toString();
        String teacherIdStr = facid.getText().toString();
        int genderId = genderGroup.getCheckedRadioButtonId();

        if (TextUtils.isEmpty(nameStr) || TextUtils.isEmpty(emailStr) || TextUtils.isEmpty(phoneStr) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(repassword) || imageUri == null ||
                yearStr.equals("Select Year") || branchStr.equals("Select Branch") || genderId == -1 || TextUtils.isEmpty(teacherIdStr)) {
            Toast.makeText(this, "Please fill all fields and select image", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
            return;
        }

        if (!password.equals(repassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
            return;
        }

        String genderStr = ((RadioButton) findViewById(genderId)).getText().toString();
        String imageName = UUID.randomUUID().toString();
        StorageReference imageRef = secondaryStorageRef.child("profiles/" + imageName);

        imageRef.putFile(imageUri).addOnSuccessListener(taskSnapshot ->
                imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String imageUrl = uri.toString();

                    // ✅ Create model object with updated field names
                    TeacherModel user = new TeacherModel();
                    user.setName(nameStr);
                    user.setEmail(emailStr);
                    user.setMobileNumber(phoneStr);
                    user.setYear(yearStr);
                    user.setBranch(branchStr);
                    user.setGender(genderStr);
                    user.setTeacherId(teacherIdStr);
                    user.setImageUrl(imageUrl);

                    firebaseAuth.createUserWithEmailAndPassword(emailStr, password)
                            .addOnCompleteListener(Register.this, task -> {
                                if (task.isSuccessful()) {
                                    myRef.child("Faculty").child(firebaseAuth.getCurrentUser().getUid()).setValue(user);
                                    progressDialog.dismiss();
                                    Toast.makeText(Register.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(Register.this, LoginActivity.class));
                                    finish();
                                } else {
                                    Toast.makeText(Register.this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                    progressDialog.dismiss();
                                }
                            });
                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                }));
    }
}
