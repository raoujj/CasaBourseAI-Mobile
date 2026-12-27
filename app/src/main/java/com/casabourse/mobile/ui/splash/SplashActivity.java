/*
 * Projet : CasaBourse AI
 * Fichier : SplashActivity.java
 * Description : Écran de démarrage professionnel avec animation 3D du logo (rotationY), halo turquoise pulsant, et fondu vers MainActivity
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.splash;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.casabourse.mobile.MainActivity;
import com.casabourse.mobile.R;

public class SplashActivity extends AppCompatActivity {

    private static final int TOTAL_SPLASH_DELAY_MS = 2000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable splashRunnable;
    private AnimatorSet animatorSet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView ivLogo = findViewById(R.id.iv_splash_logo);
        View viewHalo = findViewById(R.id.view_logo_halo);
        TextView tvTitle = findViewById(R.id.tv_splash_title);
        TextView tvSlogan = findViewById(R.id.tv_splash_slogan);

        float density = getResources().getDisplayMetrics().density;

        // 1. Réglage de la distance caméra pour une vraie perspective 3D sans déformation
        if (ivLogo != null) {
            ivLogo.setCameraDistance(8000 * density);
            ivLogo.setAlpha(0f);
            ivLogo.setScaleX(0.8f);
            ivLogo.setScaleY(0.8f);
        }

        if (viewHalo != null) {
            viewHalo.setAlpha(0f);
            viewHalo.setScaleX(1.0f);
            viewHalo.setScaleY(1.0f);
        }

        // Décalage vertical initial de 24dp pour la montée fluide des textes
        float shiftYPx = 24 * density;
        if (tvTitle != null) {
            tvTitle.setAlpha(0f);
            tvTitle.setTranslationY(shiftYPx);
        }
        if (tvSlogan != null) {
            tvSlogan.setAlpha(0f);
            tvSlogan.setTranslationY(shiftYPx);
        }

        // 2. Animation du Logo : Fondu + Zoom (600 ms)
        ObjectAnimator fadeInLogo = ObjectAnimator.ofFloat(ivLogo, "alpha", 0f, 1f).setDuration(600);
        ObjectAnimator scaleXLogo = ObjectAnimator.ofFloat(ivLogo, "scaleX", 0.8f, 1.0f).setDuration(600);
        ObjectAnimator scaleYLogo = ObjectAnimator.ofFloat(ivLogo, "scaleY", 0.8f, 1.0f).setDuration(600);

        // 3. Rotation 3D du Logo autour de l'axe Y (1200 ms) avec Décélération Douce
        ObjectAnimator rotateYLogo = ObjectAnimator.ofFloat(ivLogo, "rotationY", 0f, 360f).setDuration(1200);
        rotateYLogo.setInterpolator(new DecelerateInterpolator());

        // 4. Animation du Halo Turquoise : Pulsation alpha et échelle (1.0 à 1.15)
        ObjectAnimator fadeInHalo = ObjectAnimator.ofFloat(viewHalo, "alpha", 0f, 0.7f, 0.2f).setDuration(1400);
        ObjectAnimator scaleXHalo = ObjectAnimator.ofFloat(viewHalo, "scaleX", 1.0f, 1.15f, 1.0f).setDuration(1400);
        ObjectAnimator scaleYHalo = ObjectAnimator.ofFloat(viewHalo, "scaleY", 1.0f, 1.15f, 1.0f).setDuration(1400);

        // 5. Animation des Textes (Titre & Slogan) : Fondu + Montée de 24dp décalés de 300 ms
        ObjectAnimator fadeInTitle = ObjectAnimator.ofFloat(tvTitle, "alpha", 0f, 1f).setDuration(800);
        ObjectAnimator moveYTitle = ObjectAnimator.ofFloat(tvTitle, "translationY", shiftYPx, 0f).setDuration(800);
        fadeInTitle.setStartDelay(300);
        moveYTitle.setStartDelay(300);

        ObjectAnimator fadeInSlogan = ObjectAnimator.ofFloat(tvSlogan, "alpha", 0f, 1f).setDuration(800);
        ObjectAnimator moveYSlogan = ObjectAnimator.ofFloat(tvSlogan, "translationY", shiftYPx, 0f).setDuration(800);
        fadeInSlogan.setStartDelay(400);
        moveYSlogan.setStartDelay(400);

        // Jouer la séquence d'animations
        animatorSet = new AnimatorSet();
        animatorSet.playTogether(
                fadeInLogo, scaleXLogo, scaleYLogo, rotateYLogo,
                fadeInHalo, scaleXHalo, scaleYHalo,
                fadeInTitle, moveYTitle,
                fadeInSlogan, moveYSlogan
        );
        animatorSet.start();

        // 6. Transition douce vers MainActivity après 2000 ms
        splashRunnable = () -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish(); // empécher le retour vers l'écran splash
        };

        handler.postDelayed(splashRunnable, TOTAL_SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        // Annuler les animations et le Handler pour éviter les fuites de mémoire
        if (animatorSet != null) {
            animatorSet.cancel();
        }
        if (handler != null && splashRunnable != null) {
            handler.removeCallbacks(splashRunnable);
        }
        super.onDestroy();
    }
}