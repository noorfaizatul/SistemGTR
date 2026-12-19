package com.example.sistemgtr;

import android.os.Bundle;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.sistemgtr.publicuser.CheckStatusActivity;
import com.example.sistemgtr.publicuser.CategoryActivity;
import com.example.sistemgtr.admin.AdminLoginActivity;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    private void setupFaq(int cardId, int answerId) {
        setupFaq(cardId, answerId, 0);
    }

    private void setupFaq(int cardId, int answerId, int iconId) {

        View card = findViewById(cardId);
        TextView answer = findViewById(answerId);

        TextView icon = null;

        if (iconId != 0) {
            icon = findViewById(iconId);
        }

        TextView finalIcon = icon;

        card.setOnClickListener(v -> {

            if (answer.getVisibility() == View.GONE) {

                answer.setVisibility(View.VISIBLE);

                if (finalIcon != null) {
                    finalIcon.setText("−");
                }

            } else {

                answer.setVisibility(View.GONE);

                if (finalIcon != null) {
                    finalIcon.setText("＋");
                }
            }
        });
    }

    private void scrollToMaklumat(View sectionMaklumat) {

        sectionMaklumat.post(() -> {

            ViewParent parent = sectionMaklumat.getParent();

            while (parent != null && !(parent instanceof ScrollView)) {
                parent = parent.getParent();
            }

            if (parent instanceof ScrollView) {
                ((ScrollView) parent).smoothScrollTo(
                        0, sectionMaklumat.getTop()
                );
            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // FAQ Dropdown
        setupFaq(R.id.faq1Card, R.id.faq1Answer, R.id.faq1Icon);
        setupFaq(R.id.faq2Card, R.id.faq2Answer, R.id.faq2Icon);
        setupFaq(R.id.faq3Card, R.id.faq3Answer, R.id.faq3Icon);
        setupFaq(R.id.faq4Card, R.id.faq4Answer, R.id.faq4Icon);

        // Drawer Layout
        drawerLayout = findViewById(R.id.drawerLayout);

        // Hamburger Button
        TextView btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START)
        );

        // Sidebar Menu - Home
        TextView menuHome = findViewById(R.id.menuHome);

        menuHome.setOnClickListener(v ->
                drawerLayout.closeDrawer(GravityCompat.START)
        );

        // Sidebar Menu - Permohonan
        TextView menuPermohonan = findViewById(R.id.menuPermohonan);

        menuPermohonan.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);

            startActivity(new Intent(
                    MainActivity.this,
                    CategoryActivity.class
            ));
        });

        // Sidebar Menu - Semak Status
        TextView menuStatus = findViewById(R.id.menuStatus);

        menuStatus.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);

            startActivity(new Intent(
                    MainActivity.this,
                    CheckStatusActivity.class
            ));
        });

        // Sidebar Menu - Maklumat Sistem
        View sectionMaklumat = findViewById(R.id.sectionMaklumat);

        TextView menuMaklumatSistem =
                findViewById(R.id.menuMaklumatSistem);

        menuMaklumatSistem.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);
            scrollToMaklumat(sectionMaklumat);
        });

        // Sidebar Menu - Tentang Sistem
        TextView menuAbout = findViewById(R.id.menuAbout);

        menuAbout.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);

            startActivity(new Intent(
                    MainActivity.this,
                    AboutActivity.class
            ));
        });

        // Sidebar Menu - Admin Login
        TextView menuAdminLogin = findViewById(R.id.menuAdminLogin);

        menuAdminLogin.setOnClickListener(v -> {
            drawerLayout.closeDrawer(GravityCompat.START);

            startActivity(new Intent(
                    MainActivity.this,
                    AdminLoginActivity.class
            ));
        });

        // Navigate to Category Page
        LinearLayout navPermohonan =
                findViewById(R.id.navPermohonan);

        Button btnPermohonan =
                findViewById(R.id.btnPermohonan);

        View.OnClickListener openCategory = v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    CategoryActivity.class
            );

            startActivity(intent);
        };

        navPermohonan.setOnClickListener(openCategory);
        btnPermohonan.setOnClickListener(openCategory);

        // Navigate to Check Status
        LinearLayout navStatus =
                findViewById(R.id.navStatus);

        Button btnSemakStatus =
                findViewById(R.id.btnSemakStatus);

        View.OnClickListener openCheckStatus = v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    CheckStatusActivity.class
            );

            startActivity(intent);
        };

        navStatus.setOnClickListener(openCheckStatus);
        btnSemakStatus.setOnClickListener(openCheckStatus);

        // Navigate to Maklumat Sistem
        Button btnMaklumat =
                findViewById(R.id.btnMaklumat);

        btnMaklumat.setOnClickListener(v ->
                scrollToMaklumat(sectionMaklumat)
        );

        // Bottom Navigation - About
        LinearLayout navMaklumat =
                findViewById(R.id.navMaklumat);

        navMaklumat.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }
}
