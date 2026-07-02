package com.example.movierent;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        TextView  titulo = findViewById(R.id.tvAppNameSplash);
        TextView  sub    = findViewById(R.id.tvSubtitleSplash);

        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(1000);
        findViewById(R.id.ivLogoSplash).startAnimation(fadeIn);
        titulo.startAnimation(fadeIn);
        sub.startAnimation(fadeIn);

        new Handler().postDelayed(() -> {
            Class<?> destino;
            try {
                if (LoginActivity.shouldSkip(this)) {
                    destino = MainActivity.class;
                } else {
                    destino = AuthManager.isLoggedIn()
                            ? MainActivity.class
                            : LoginActivity.class;
                }
            } catch (Exception e) {
                e.printStackTrace();
                destino = MainActivity.class;
            }
            startActivity(new Intent(SplashActivity.this, destino));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2200);
    }
}