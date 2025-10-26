package com.example.healthapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.slider.Slider;

public class HowWasYourDay extends AppCompatActivity {

    private ConstraintLayout layout;
    private Slider slider;
    private VideoView backgroundVideo;
    private Button submitButton;
    private TextView textHowWasYourDay, textNotGood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
        }


        setContentView(R.layout.activity_how_was_your_day);

        layout = findViewById(R.id.main);
        slider = findViewById(R.id.slider);
        submitButton = findViewById(R.id.submitButton);
        backgroundVideo = findViewById(R.id.backgroundVideo);
        textNotGood = findViewById(R.id.textNotGood);

        updateBackground(0);
        updateTickColor(0);

        slider.addOnChangeListener((slider, value, fromUser) -> {
            int intValue = (int) value;
            updateBackground(intValue);
            updateTickColor(intValue);
        });

        slider.addOnChangeListener((slider, value, fromUser) -> updateBackground((int) value));

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HowWasYourDay.this, Login.class));
                finish();
            }
        });

    }
    private void updateBackground(int value) {
        Uri uri;
        String statusText;
        switch (value) {
            case 0:
                uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.notgood);
                statusText = "Not good";
                break;
            case 1:
                uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.fine);
                statusText = "Fine";
                break;
            case 2:
                uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.great);
                statusText = "Great";
                break;
            case 3:
                uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.awesome);
                statusText = "Awesome";
                break;
            default:
                return;
        }

        textNotGood.setText(statusText);
        backgroundVideo.setVideoURI(uri);
        backgroundVideo.start();
        backgroundVideo.setOnPreparedListener(mp -> mp.setLooping(true));

    }
    private void updateTickColor(int value) {
        int colorResId;
        switch (value) {
            case 0:
                colorResId = R.color.slider_0;
                break;
            case 1:
                colorResId = R.color.slider_1;
                break;
            case 2:
                colorResId = R.color.slider_2;
                break;
            case 3:
                colorResId = R.color.slider_3;
                break;
            default:
                return;
        }
        int color = getResources().getColor(colorResId);
        slider.setTickActiveTintList(ColorStateList.valueOf(color));
        slider.setTickInactiveTintList(ColorStateList.valueOf(color));
        slider.setThumbTintList(ColorStateList.valueOf(color));
        submitButton.setBackgroundTintList(ColorStateList.valueOf(color));
    }
}
