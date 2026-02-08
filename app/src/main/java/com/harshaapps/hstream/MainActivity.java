package com.harshaapps.hstream;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EdgeToEdge.enable(this);

        if(savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.fragment_hstream, ChannelsFragment.class, null)
                    .commit();
        }
    }

    // This method will be called from LoginFragment after successful login
    public void onLoginSuccess() {
        // You can add any post-login logic here if needed
        // For example, refresh channels or show a welcome message
    }
}