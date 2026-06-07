package com.example.countdown;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private static final int REQUEST_NOTIFICATIONS = 1001;

    private LinearLayout listLayout;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button addButton = findViewById(R.id.btn_add);
        listLayout = findViewById(R.id.list_layout);
        emptyView = findViewById(R.id.empty_view);

        NotificationHelper.ensureChannel(this);
        requestNotificationPermission();
        ReminderScheduler.rescheduleAll(this);

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, AddEventActivity.class));
            }
        });

        renderEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderEvents();
    }

    private void renderEvents() {
        listLayout.removeAllViews();
        List<Event> events = EventStore.getEvents(this);
        emptyView.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);

        for (final Event event : events) {
            listLayout.addView(createEventView(event));
        }
    }

    private View createEventView(final Event event) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackgroundResource(R.drawable.event_card);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);

        TextView titleView = new TextView(this);
        titleView.setText(event.name);
        titleView.setTextColor(getColorCompat(R.color.text_primary));
        titleView.setTextSize(20);
        titleView.setGravity(Gravity.START);
        card.addView(titleView);

        TextView dateView = new TextView(this);
        dateView.setText(event.date + "  ·  " + daysText(DateUtils.daysUntil(event.date)));
        dateView.setTextColor(getColorCompat(R.color.text_secondary));
        dateView.setTextSize(15);
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        dateParams.setMargins(0, dp(6), 0, dp(10));
        dateView.setLayoutParams(dateParams);
        card.addView(dateView);

        Button deleteButton = new Button(this);
        deleteButton.setText(R.string.delete_event);
        deleteButton.setAllCaps(false);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EventStore.deleteEvent(MainActivity.this, event.id);
                ReminderScheduler.cancelEvent(MainActivity.this, event);
                Toast.makeText(MainActivity.this, R.string.event_deleted, Toast.LENGTH_SHORT).show();
                renderEvents();
            }
        });
        card.addView(deleteButton);

        return card;
    }

    private String daysText(long days) {
        if (days == 0) {
            return getString(R.string.days_today);
        }
        if (days > 0) {
            return getString(R.string.days_left, days);
        }
        return getString(R.string.days_passed, Math.abs(days));
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int getColorCompat(int colorRes) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return getColor(colorRes);
        }
        return getResources().getColor(colorRes);
    }
}
