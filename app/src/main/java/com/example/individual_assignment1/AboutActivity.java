package com.example.individual_assignment1;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

public class AboutActivity extends Activity {

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_about);

        if (getActionBar() != null) {
            getActionBar().setSubtitle("About and instructions");
        }

        Button website = findViewById(R.id.website);
        String githubUrl = getString(R.string.github_url).trim();

        if (githubUrl.isEmpty()) {
            website.setVisibility(View.GONE);
            return;
        }

        website.setOnClickListener(v -> {
            Uri url = Uri.parse(getString(R.string.github_url));
            Intent intent = new Intent(Intent.ACTION_VIEW, url);

            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No web browser available",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}