package com.example.healthapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;

public class SplashScreen extends AppCompatActivity {

    LottieAnimationView lottie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |  // draw behind nav bar
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |         // actually hide it
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
            window.setStatusBarColor(Color.TRANSPARENT); // just in case theme doesn't apply
            window.setNavigationBarColor(Color.TRANSPARENT);
        }

        setContentView(R.layout.activity_splash_screen);

        lottie = findViewById(R.id.heart);
        lottie.animate().setDuration(2000).setStartDelay(2900);

        new Handler().postDelayed(() -> {
            startActivity(new Intent(getApplicationContext(), HowWasYourDay.class));
            finish();
        }, 5000);
    }

}
