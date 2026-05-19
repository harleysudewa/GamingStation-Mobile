package com.example.gamingstation;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class HomeActivity extends AppCompatActivity {

    private static final int COLOR_ACTIVE = 0xFFFFFFFF;  // #FFFFFF (putih)
    private static final int COLOR_INACTIVE = 0xFF9E9E9E; // #9E9E9E

    private View navHome, navHistory, navProfile;
    private ImageView navHomeIcon, navHistoryIcon, navProfileIcon;
    private TextView navHomeText, navHistoryText, navProfileText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        navHome = findViewById(R.id.navHome);
        navHistory = findViewById(R.id.navHistory);
        navProfile = findViewById(R.id.navProfile);
        navHomeIcon = findViewById(R.id.navHomeIcon);
        navHistoryIcon = findViewById(R.id.navHistoryIcon);
        navProfileIcon = findViewById(R.id.navProfileIcon);
        navHomeText = findViewById(R.id.navHomeText);
        navHistoryText = findViewById(R.id.navHistoryText);
        navProfileText = findViewById(R.id.navProfileText);

        if (savedInstanceState == null) {
            String navigateTo = getIntent().getStringExtra("NAVIGATE_TO");
            if ("HISTORY".equals(navigateTo)) {
                showFragment(new HistoryFragment());
                setNavHighlight(1);
            } else {
                showFragment(new HomeFragment());
                setNavHighlight(0); // Home selected
            }
        }

        navHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFragment(new HomeFragment());
                setNavHighlight(0);
            }
        });

        navHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFragment(new HistoryFragment());
                setNavHighlight(1);
            }
        });

        navProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFragment(new ProfileFragment());
                setNavHighlight(2);
            }
        });
    }

    private void showFragment(Fragment fragment) {
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.replace(R.id.fragment_container, fragment);
        ft.commit();
    }

    private void setNavHighlight(int index) {
        int active = COLOR_ACTIVE;
        int inactive = COLOR_INACTIVE;

        navHomeIcon.setColorFilter(index == 0 ? active : inactive);
        navHistoryIcon.setColorFilter(index == 1 ? active : inactive);
        navProfileIcon.setColorFilter(index == 2 ? active : inactive);

        navHomeText.setTextColor(index == 0 ? active : inactive);
        navHistoryText.setTextColor(index == 1 ? active : inactive);
        navProfileText.setTextColor(index == 2 ? active : inactive);
    }
}
