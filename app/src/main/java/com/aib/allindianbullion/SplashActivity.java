package com.aib.allindianbullion;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo     = findViewById(R.id.splash_logo);
        TextView  title    = findViewById(R.id.splash_title);
        TextView  subtitle = findViewById(R.id.splash_subtitle);
        View      bar      = findViewById(R.id.splash_shimmer_bar);
        TextView  version  = findViewById(R.id.splash_version);

        // Start invisible
        logo.setAlpha(0f);     logo.setScaleX(0.3f); logo.setScaleY(0.3f);
        title.setAlpha(0f);    title.setTranslationY(30f);
        subtitle.setAlpha(0f); subtitle.setTranslationY(20f);
        bar.setAlpha(0f);      bar.setScaleX(0f);
        if (version != null) { version.setAlpha(0f); }

        // Logo bounce in
        ObjectAnimator logoAlpha  = ObjectAnimator.ofFloat(logo, "alpha", 0f, 1f).setDuration(500);
        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(logo, "scaleX", 0.3f, 1f).setDuration(600);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(logo, "scaleY", 0.3f, 1f).setDuration(600);
        logoScaleX.setInterpolator(new OvershootInterpolator(1.5f));
        logoScaleY.setInterpolator(new OvershootInterpolator(1.5f));

        AnimatorSet logoSet = new AnimatorSet();
        logoSet.playTogether(logoAlpha, logoScaleX, logoScaleY);
        logoSet.setStartDelay(200);

        // Title slide up
        ObjectAnimator titleAlpha = ObjectAnimator.ofFloat(title, "alpha", 0f, 1f).setDuration(400);
        ObjectAnimator titleY     = ObjectAnimator.ofFloat(title, "translationY", 30f, 0f).setDuration(400);
        titleAlpha.setInterpolator(new AccelerateDecelerateInterpolator());
        AnimatorSet titleSet = new AnimatorSet();
        titleSet.playTogether(titleAlpha, titleY);
        titleSet.setStartDelay(700);

        // Subtitle
        ObjectAnimator subAlpha = ObjectAnimator.ofFloat(subtitle, "alpha", 0f, 1f).setDuration(400);
        ObjectAnimator subY     = ObjectAnimator.ofFloat(subtitle, "translationY", 20f, 0f).setDuration(400);
        AnimatorSet subSet = new AnimatorSet();
        subSet.playTogether(subAlpha, subY);
        subSet.setStartDelay(900);

        // Gold bar expand
        ObjectAnimator barAlpha  = ObjectAnimator.ofFloat(bar, "alpha", 0f, 1f).setDuration(400);
        ObjectAnimator barScaleX = ObjectAnimator.ofFloat(bar, "scaleX", 0f, 1f).setDuration(600);
        barScaleX.setInterpolator(new AccelerateDecelerateInterpolator());
        AnimatorSet barSet = new AnimatorSet();
        barSet.playTogether(barAlpha, barScaleX);
        barSet.setStartDelay(1100);

        // Version fade
        if (version != null) {
            ObjectAnimator verAlpha = ObjectAnimator.ofFloat(version, "alpha", 0f, 1f).setDuration(400);
            verAlpha.setStartDelay(1300);
            verAlpha.start();
        }

        logoSet.start();
        titleSet.start();
        subSet.start();
        barSet.start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(this, MainActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2500);
    }
}
