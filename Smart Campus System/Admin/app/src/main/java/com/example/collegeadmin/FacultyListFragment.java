package com.example.collegeadmin;

import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import com.aniketjain.weatherapp.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class FacultyListFragment extends Fragment {

    private RecyclerView recyclerView;
    private FacultyAdapter adapter;
    private List<TeacherModel> facultyList;
    private DatabaseReference facultyRef;

    public FacultyListFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_faculty_list, container, false);

        recyclerView = view.findViewById(R.id.facultyRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        facultyList = new ArrayList<>();
        adapter = new FacultyAdapter(getContext(), facultyList);
        recyclerView.setAdapter(adapter);

        facultyRef = FirebaseDatabase.getInstance().getReference("Faculty");

        loadFaculty();

        return view;
    }

    private void loadFaculty() {
        facultyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                facultyList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    TeacherModel model = snap.getValue(TeacherModel.class);
                    if (model != null) {
                        model.setTeacherId(snap.getKey());
                        facultyList.add(model);
                    }
                }
                adapter.updateList(facultyList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to fetch faculty", Toast.LENGTH_SHORT).show();
            }
        });
    }



}