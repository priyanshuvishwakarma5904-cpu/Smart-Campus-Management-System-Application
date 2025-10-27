package com.example.collegeadmin;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import com.aniketjain.weatherapp.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class FeedbackFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloatingActionButton fab;
    private FeedbackAdapter adapter;
    private List<FeedbackModel> feedbackList;
    private DatabaseReference feedbackRef;

    public FeedbackFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_feedback, container, false);

        recyclerView = view.findViewById(R.id.feedbackRecyclerView);
        fab = view.findViewById(R.id.fabAddFeedback);

        feedbackRef = FirebaseDatabase.getInstance().getReference("StudentFeedback");
        feedbackList = new ArrayList<>();
        adapter = new FeedbackAdapter(getContext(), feedbackList, this::showEditDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v -> showAddDialog());

        loadFeedback();

        return view;
    }
    private void loadFeedback() {
        feedbackRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                feedbackList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    FeedbackModel model = snap.getValue(FeedbackModel.class);
                    if (model != null) {
                        model.setId(snap.getKey());
                        feedbackList.add(model);
                    }
                }
                adapter.updateList(feedbackList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load feedback", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddDialog() {
        showDialog(null);
    }

    private void showEditDialog(FeedbackModel model) {
        showDialog(model);
    }

    private void showDialog(FeedbackModel editModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_feedback, null);
        builder.setView(view);

        EditText edtTitle = view.findViewById(R.id.edtFeedbackTitle);
        EditText edtDesc = view.findViewById(R.id.edtFeedbackDesc);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        Button btnSave = view.findViewById(R.id.btnSaveFeedback);

        AlertDialog dialog = builder.create();

        if (editModel != null) {
            edtTitle.setText(editModel.getTitle());
            edtDesc.setText(editModel.getDescription());
            ratingBar.setRating(editModel.getRating());
        }

        btnSave.setOnClickListener(v -> {
            String title = edtTitle.getText().toString();
            String desc = edtDesc.getText().toString();
            float rating = ratingBar.getRating();

            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            ProgressDialog pd = new ProgressDialog(getContext());
            pd.setMessage("Saving...");
            pd.setCancelable(false);
            pd.show();

            String id = editModel != null ? editModel.getId() : UUID.randomUUID().toString();
            long timestamp = System.currentTimeMillis();


            FeedbackModel model = new FeedbackModel(id, title, desc, rating, timestamp);
            feedbackRef.child(id).setValue(model).addOnCompleteListener(task -> {
                pd.dismiss();
                if (task.isSuccessful()) {
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Failed to save", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }


}