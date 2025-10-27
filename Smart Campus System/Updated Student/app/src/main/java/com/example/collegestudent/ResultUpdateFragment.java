package com.example.collegestudent;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.aniketjain.weatherapp.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class ResultUpdateFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloatingActionButton fab;
    private ResultAdapter adapter;
    private List<ResultModel> resultList;
    private DatabaseReference resultRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_result_update, container, false);

        recyclerView = view.findViewById(R.id.resultRecyclerView);
        fab = view.findViewById(R.id.fabAddResult);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        resultList = new ArrayList<>();
        adapter = new ResultAdapter(getContext(), resultList, this::showEditDialog);
        recyclerView.setAdapter(adapter);

        resultRef = FirebaseDatabase.getInstance().getReference("Results");

        fab.setOnClickListener(v -> showAddDialog());

        loadResults();

        return view;
    }

    private void loadResults() {
        resultRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                resultList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    ResultModel model = ds.getValue(ResultModel.class);
                    if (model != null) {
                        model.setId(ds.getKey());
                        resultList.add(model);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load results", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddDialog() {
        showDialog(null);
    }

    private void showEditDialog(ResultModel model) {
        showDialog(model);
    }

    private void showDialog(ResultModel editModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_result, null);
        builder.setView(dialogView);

        EditText edtTitle = dialogView.findViewById(R.id.edtTitle);
        EditText edtDesc = dialogView.findViewById(R.id.edtDescription);
        EditText edtUrl = dialogView.findViewById(R.id.edtUrl);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        AlertDialog dialog = builder.create();

        if (editModel != null) {
            edtTitle.setText(editModel.getTitle());
            edtDesc.setText(editModel.getDescription());
            edtUrl.setText(editModel.getUrl());
        }

        btnSave.setOnClickListener(v -> {
            String title = edtTitle.getText().toString();
            String desc = edtDesc.getText().toString();
            String url = edtUrl.getText().toString();

            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
                Toast.makeText(getContext(), "Title and Description required", Toast.LENGTH_SHORT).show();
                return;
            }

            String id = editModel != null ? editModel.getId() : UUID.randomUUID().toString();
            long timestamp = System.currentTimeMillis();

            HashMap<String, Object> map = new HashMap<>();
            map.put("id", id);
            map.put("title", title);
            map.put("description", desc);
            map.put("url", url);
            map.put("timestamp", timestamp);

            resultRef.child(id).setValue(map);
            dialog.dismiss();
        });

        dialog.show();
    }
}