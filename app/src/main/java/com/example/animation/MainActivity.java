package com.example.animation;

import android.os.Bundle;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.animation.AnimatorSet;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private AnimationDrawable flameAnim;
    private ObjectAnimator floatAnim;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar la animación del fuego en el ImageView de fondo
        ImageView flameBg = findViewById(R.id.flame_bg);
        flameBg.setImageResource(R.drawable.flame_anim);

        // También obtener la vista del cohete para ajuste fino
        ImageView rocket = findViewById(R.id.rocket);

        // Obtener el contenedor
        LinearLayout rocketContainer = findViewById(R.id.rocket_container);

        // Intentar obtener la AnimationDrawable inmediatamente
        Drawable d = flameBg.getDrawable();
        if (d instanceof AnimationDrawable) {
            flameAnim = (AnimationDrawable) d;
        } else {
            // fallback por si el drawable no está listo todavía
            flameBg.post(() -> {
                Drawable dd = flameBg.getDrawable();
                if (dd instanceof AnimationDrawable) {
                    flameAnim = (AnimationDrawable) dd;
                }
            });
        }

        // Ajuste dinámico: pegar el flame_bg al borde inferior del rocket después del layout
        rocket.post(() -> {
            int rocketBottom = rocket.getBottom();
            int flameTop = flameBg.getTop();
            // Queremos mover flameBg hacia arriba la diferencia (rocketBottom - flameTop)
            int delta = rocketBottom - flameTop;
            // Obtener el solape desde dimens (en px). Puede ser negativo para solapar más.
            int extraPx = getResources().getDimensionPixelSize(R.dimen.flame_overlap);
            flameBg.setTranslationY(delta + extraPx);
        });

        // Animación de entrada: cohete sube desde abajo hasta la posición central
        rocketContainer.post(() -> {
            // Obtener la altura de la pantalla
            int screenHeight = getResources().getDisplayMetrics().heightPixels;

            // Posición inicial: fuera de la pantalla (abajo)
            rocketContainer.setTranslationY(screenHeight);

            // Animación de entrada: desde abajo (screenHeight) hasta posición 0 (centro)
            ObjectAnimator entryAnim = ObjectAnimator.ofFloat(rocketContainer, "translationY", screenHeight, 0f);
            entryAnim.setDuration(3500); // 3.5 segundos para subir
            entryAnim.setInterpolator(new AccelerateDecelerateInterpolator());

            // Después de la entrada, iniciar flotación suave
            entryAnim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    startFloatingAnimation(rocketContainer);
                }
            });

            entryAnim.start();
        });
    }

    private void startFloatingAnimation(LinearLayout rocketContainer) {
        // Animación de flotación: oscila suavemente arriba y abajo desde la posición central
        float floatDistance = 60f; // distancia en px desde el centro (arriba y abajo)

        // Va desde -floatDistance (arriba) hasta +floatDistance (abajo) pasando por el centro (0)
        floatAnim = ObjectAnimator.ofFloat(rocketContainer, "translationY", -floatDistance, floatDistance);
        floatAnim.setDuration(2500); // 2.5 segundos por ciclo completo
        floatAnim.setRepeatCount(ValueAnimator.INFINITE);
        floatAnim.setRepeatMode(ValueAnimator.REVERSE); // va y vuelve suavemente
        floatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        floatAnim.start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (flameAnim != null && !flameAnim.isRunning()) {
            flameAnim.start();
        }
        if (floatAnim != null && !floatAnim.isRunning()) {
            floatAnim.start();
        }
    }

    @Override
    protected void onPause() {
        if (flameAnim != null && flameAnim.isRunning()) {
            flameAnim.stop();
        }
        if (floatAnim != null && floatAnim.isRunning()) {
            floatAnim.cancel();
        }
        super.onPause();
    }
}