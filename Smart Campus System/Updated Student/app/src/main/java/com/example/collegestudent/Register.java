package com.example.collegestudent;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;

import com.aniketjain.weatherapp.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.IOException;
import java.util.UUID;

public class Register extends AppCompatActivity {

    EditText name, email, pass, repass, phone;
    Spinner yearSpinner, branchSpinner;
    RadioGroup genderGroup;
    ImageView profileImage;
    Button selectImageBtn;

    View CreateAccount_Button;
    TextView CreateAccount_Text, login;
    ProgressDialog progressDialog;
    boolean passwordVisible;

    Uri imageUri;

    FirebaseAuth firebaseAuth;
    FirebaseDatabase primaryDatabase;
    DatabaseReference myRef;

    StorageReference secondaryStorageRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // UI Init
        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        phone = findViewById(R.id.phone);
        pass = findViewById(R.id.password);
        repass = findViewById(R.id.repassword);
        login = findViewById(R.id.login);
        CreateAccount_Text = findViewById(R.id.buttonText);
        CreateAccount_Button = findViewById(R.id.login_button);
        yearSpinner = findViewById(R.id.yearSpinner);
        branchSpinner = findViewById(R.id.branchSpinner);
        genderGroup = findViewById(R.id.genderGroup);
        profileImage = findViewById(R.id.profileImage);
        selectImageBtn = findViewById(R.id.selectImageBtn);

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select Year", "FY", "SY", "TY"});
        yearSpinner.setAdapter(yearAdapter);

        ArrayAdapter<String> branchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Select Branch", "Computer", "IT", "Civil", "Electrical", "E&TC"});
        branchSpinner.setAdapter(branchAdapter);

        firebaseAuth = FirebaseAuth.getInstance();
        primaryDatabase = FirebaseDatabase.getInstance();
        myRef = primaryDatabase.getReference();

        FirebaseApp secondaryApp = FirebaseApp.getInstance("secondary");
        FirebaseStorage secondaryStorage = FirebaseStorage.getInstance(secondaryApp);
        secondaryStorageRef = secondaryStorage.getReference();

        selectImageBtn.setOnClickListener(view -> openGallery());
        CreateAccount_Button.setOnClickListener(view -> SetValidation());
        login.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), LoginActivity.class)));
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

    public void SetValidation() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("REGISTERING ...");
        progressDialog.show();

        String nameStr = name.getText().toString();
        String emailStr = email.getText().toString();
        String phoneStr = phone.getText().toString();
        String password = pass.getText().toString();
        String repassword = repass.getText().toString();
        String yearStr = yearSpinner.getSelectedItem().toString();
        String branchStr = branchSpinner.getSelectedItem().toString();
        int genderId = genderGroup.getCheckedRadioButtonId();

        if (TextUtils.isEmpty(nameStr) || TextUtils.isEmpty(emailStr) || TextUtils.isEmpty(phoneStr) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(repassword) || imageUri == null ||
                yearStr.equals("Select Year") || branchStr.equals("Select Branch") || genderId == -1) {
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

        imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String imageUrl = uri.toString();

                    Model user = new Model();
                    user.setName(nameStr);
                    user.setEmail(emailStr);
                    user.setMno(phoneStr);
                    user.setYear(yearStr);
                    user.setBranch(branchStr);
                    user.setGender(genderStr);
                    user.setImageurl(imageUrl);

                    firebaseAuth.createUserWithEmailAndPassword(emailStr, password)
                            .addOnCompleteListener(Register.this, task -> {
                                if (task.isSuccessful()) {
                                    myRef.child("Student").child(firebaseAuth.getCurrentUser().getUid()).setValue(user);
                                    progressDialog.dismiss();
                                    Toast.makeText(Register.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(Register.this, LoginActivity.class));
                                    finish();
                                } else {
                                    Toast.makeText(Register.this, "Registration Failed", Toast.LENGTH_SHORT).show();
                                    progressDialog.dismiss();
                                }
                            });
                })).addOnFailureListener(e -> {
                    Toast.makeText(Register.this, "Image upload failed", Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                });
    }
}