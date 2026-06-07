package com.example.countdown;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class EventStore {
    private static final String PREFS = "countdown_events";
    private static final String KEY_PREFIX = "event_";

    private EventStore() {
    }

    public static List<Event> getEvents(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        List<Event> events = new ArrayList<>();

        for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (!key.startsWith(KEY_PREFIX) || !(value instanceof String)) {
                continue;
            }

            try {
                JSONObject json = new JSONObject((String) value);
                events.add(new Event(
                        key.substring(KEY_PREFIX.length()),
                        json.getString("name"),
                        json.getString("date")
                ));
            } catch (JSONException ignored) {
            }
        }

        Collections.sort(events, new Comparator<Event>() {
            @Override
            public int compare(Event left, Event right) {
                return left.date.compareTo(right.date);
            }
        });
        return events;
    }

    public static Event addEvent(Context context, String name, String date) {
        String id = String.valueOf(System.currentTimeMillis());
        Event event = new Event(id, name, date);
        JSONObject json = new JSONObject();
        try {
            json.put("name", name);
            json.put("date", date);
        } catch (JSONException ignored) {
        }

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_PREFIX + id, json.toString())
                .apply();
        return event;
    }

    public static void deleteEvent(Context context, String id) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_PREFIX + id)
                .apply();
    }
}
