package com.example.collegestudent;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.aniketjain.weatherapp.R;

public class FacultyDirectory extends Fragment {



    public FacultyDirectory() {
        // Required empty public constructor
    }





    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_faculty_directory, container, false);

        setupCallButton(view, R.id.btnCall1, "tel:+919920664483");
        setupCallButton(view, R.id.btnCall2, "tel:+917517604498");
        setupCallButton(view, R.id.btnCall3, "tel:+919867623147");
        setupCallButton(view, R.id.btnCall4, "tel:+919702175167");

        return view;
    }

    private void setupCallButton(View parent, int buttonId, String phoneUri) {
        Button btnCall = parent.findViewById(buttonId);
        btnCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse(phoneUri));
            startActivity(intent);
        });
    }

}