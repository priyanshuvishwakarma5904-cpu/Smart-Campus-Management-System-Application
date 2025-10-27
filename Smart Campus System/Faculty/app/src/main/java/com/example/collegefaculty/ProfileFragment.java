package com.example.collegefaculty;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.aniketjain.weatherapp.R;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileFragment extends Fragment {

    private View v;
    private TextView editName, editPhone, textEmail, textGender, textBranch, textYear, textTeachid;
    private CircleImageView profileimgview;
    private DatabaseReference databaseReference;
    private FirebaseAuth firebaseAuth;
    private FirebaseUser firebaseUser;
    private Button button;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        v = inflater.inflate(R.layout.fragment_profile, container, false);

        // Setup Toolbar
        Toolbar toolbar = v.findViewById(R.id.toolbar);
        ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);
        ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle("Profile");

        // Bind Views
        editName = v.findViewById(R.id.editname);
        textEmail = v.findViewById(R.id.textemail);
        editPhone = v.findViewById(R.id.editphone);
        textGender = v.findViewById(R.id.textgender);
        textBranch = v.findViewById(R.id.textbranch);
        textYear = v.findViewById(R.id.textyear);
        textTeachid = v.findViewById(R.id.textTeacherId);
        profileimgview = v.findViewById(R.id.imgvi);
        button = v.findViewById(R.id.edit_profile);

        // Firebase Initialization
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseUser = firebaseAuth.getCurrentUser();

        if (firebaseUser != null) {
            databaseReference = FirebaseDatabase.getInstance().getReference("Faculty").child(firebaseUser.getUid());
            databaseReference.keepSynced(true);

            // Load Profile Data
            databaseReference.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    TeacherModel member = dataSnapshot.getValue(TeacherModel.class);
                    if (member != null) {
                        editName.setText(member.getName());
                        textEmail.setText(member.getEmail());
                        editPhone.setText(member.getMobileNumber());
                        textGender.setText(member.getGender());
                        textBranch.setText(member.getBranch());
                        textYear.setText(member.getYear());
                        textTeachid.setText(member.getTeacherId());

                        Glide.with(getActivity())
                                .load(member.getImageUrl())
                                .placeholder(R.drawable.profile_nav_logo)
                                .into(profileimgview);
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Toast.makeText(getContext(), "Retrieve Failed!", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(getContext(), "User not logged in!", Toast.LENGTH_SHORT).show();
        }

        return v;
    }
}
