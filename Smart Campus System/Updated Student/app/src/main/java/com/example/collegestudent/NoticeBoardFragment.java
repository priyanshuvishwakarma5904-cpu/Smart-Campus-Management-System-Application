package com.example.collegestudent;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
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
import java.util.List;
import java.util.UUID;

public class NoticeBoardFragment extends Fragment {

    private RecyclerView recyclerView;
    private FloatingActionButton fab;
    private List<NoticeModel> noticeList;
    private NoticeAdapter adapter;
    private DatabaseReference noticeRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notice_board, container, false);

        recyclerView = view.findViewById(R.id.noticeRecyclerView);
        fab = view.findViewById(R.id.fabAddNotice);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        noticeList = new ArrayList<>();
        adapter = new NoticeAdapter(getContext(), noticeList, this::showEditDialog);
        recyclerView.setAdapter(adapter);

        noticeRef = FirebaseDatabase.getInstance().getReference("Notices");

        fab.setOnClickListener(v -> showAddDialog());

        loadNotices();

        return view;
    }

    private void loadNotices() {
        noticeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                noticeList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    NoticeModel model = ds.getValue(NoticeModel.class);
                    if (model != null) {
                        model.setId(ds.getKey());
                        noticeList.add(model);
                        Log.d("DEBUG_NOTICE", "Loaded: " + model.getTitle());
                    }
                }

                Log.d("DEBUG_NOTICE", "Total loaded: " + noticeList.size());

                adapter.updateList(noticeList);
                recyclerView.setAdapter(adapter); // 💥 Force rebind here
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load notices", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showAddDialog() {
        showDialog(null);
    }

    private void showEditDialog(NoticeModel model) {
        showDialog(model);
    }

    private void showDialog(NoticeModel editModel) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_notice, null);
        builder.setView(view);

        EditText edtTitle = view.findViewById(R.id.edtNoticeTitle);
        EditText edtDesc = view.findViewById(R.id.edtNoticeDesc);
        Button btnSave = view.findViewById(R.id.btnSaveNotice);

        AlertDialog dialog = builder.create();

        if (editModel != null) {
            edtTitle.setText(editModel.getTitle());
            edtDesc.setText(editModel.getDescription());
        }

        btnSave.setOnClickListener(v -> {
            String title = edtTitle.getText().toString();
            String desc = edtDesc.getText().toString();

            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
                Toast.makeText(getContext(), "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            ProgressDialog progressDialog = new ProgressDialog(getContext());
            progressDialog.setMessage("Saving...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            String id = editModel != null ? editModel.getId() : UUID.randomUUID().toString();
            long timestamp = System.currentTimeMillis();

            NoticeModel newNotice = new NoticeModel(id, title, desc, timestamp);

            noticeRef.child(id).setValue(newNotice)
                    .addOnSuccessListener(aVoid -> {
                        progressDialog.dismiss();
                        dialog.dismiss();
                        Toast.makeText(getContext(), "Notice saved", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(getContext(), "Failed to save", Toast.LENGTH_SHORT).show();
                    });
        });

        dialog.show();
    }
}