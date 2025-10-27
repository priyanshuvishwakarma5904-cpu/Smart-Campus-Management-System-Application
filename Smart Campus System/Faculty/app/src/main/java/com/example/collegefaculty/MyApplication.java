package com.example.collegefaculty;

import android.app.Application;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Prevent reinitialization
        for (FirebaseApp app : FirebaseApp.getApps(this)) {
            if (app.getName().equals("secondary")) return;
        }

        FirebaseOptions options = new FirebaseOptions.Builder()
                .setProjectId("gaming-app-e402c")
                .setApplicationId("1:256574605158:android:cc578eebb6fd735166eaa7")
                .setApiKey("AIzaSyDPSlx20Q6SQPREtOqpCr1sIVHeHPjl-Hk")
                .setStorageBucket("gaming-app-e402c.appspot.com")
                .build();

        FirebaseApp.initializeApp(this, options, "secondary");
    }
}

