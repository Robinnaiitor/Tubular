package org.schabi.newpipe.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Channels the user does not want to see in search results.
 * <p>
 * Entries are stored as a JSON array in the default shared preferences, so they are included in
 * the regular settings backup. A channel is identified by its service id and uploader URL.
 * </p>
 */
public final class ChannelBlacklist {

    public static final String PREF_KEY = "channel_blacklist_json";

    private static final String KEY_SERVICE_ID = "serviceId";
    private static final String KEY_URL = "url";
    private static final String KEY_NAME = "name";

    private ChannelBlacklist() {
    }

    // A blacklisted channel.
    public static final class Entry {
        public final int serviceId;
        @NonNull
        public final String url;
        @NonNull
        public final String name;

        public Entry(final int serviceId, @NonNull final String url, @NonNull final String name) {
            this.serviceId = serviceId;
            this.url = url;
            this.name = name;
        }
    }

    // Returns all blacklisted channels, in the order they were added.
    @NonNull
    public static List<Entry> getAll(@NonNull final Context context) {
        final List<Entry> result = new ArrayList<>();
        final String json = prefs(context).getString(PREF_KEY, "[]");
        try {
            final JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                final JSONObject o = array.getJSONObject(i);
                result.add(new Entry(o.getInt(KEY_SERVICE_ID), o.getString(KEY_URL),
                        o.optString(KEY_NAME, "")));
            }
        } catch (final JSONException e) {
            // corrupted value: treat as empty rather than crashing the search screen
            return Collections.emptyList();
        }
        return result;
    }

    // Adds the channel of the given stream to the blacklist. Does nothing if already present.
    public static void add(@NonNull final Context context, final int serviceId,
                           @NonNull final String uploaderUrl, @NonNull final String uploaderName) {
        if (uploaderUrl.isEmpty() || contains(context, serviceId, uploaderUrl)) {
            return;
        }
        final List<Entry> entries = new ArrayList<>(getAll(context));
        entries.add(new Entry(serviceId, uploaderUrl, uploaderName));
        save(context, entries);
    }

    // Removes a channel from the blacklist.
    public static void remove(@NonNull final Context context, @NonNull final Entry target) {
        final List<Entry> entries = new ArrayList<>();
        for (final Entry e : getAll(context)) {
            if (!(e.serviceId == target.serviceId && e.url.equals(target.url))) {
                entries.add(e);
            }
        }
        save(context, entries);
    }

    // Whether the uploader of the stream is blacklisted.
    public static boolean isBlacklisted(@NonNull final Context context,
                                        @NonNull final StreamInfoItem item) {
        final String uploaderUrl = item.getUploaderUrl();
        return uploaderUrl != null
                && !uploaderUrl.isEmpty()
                && contains(context, item.getServiceId(), uploaderUrl);
    }

    private static boolean contains(final Context context, final int serviceId,
                                    final String uploaderUrl) {
        for (final Entry e : getAll(context)) {
            if (e.serviceId == serviceId && e.url.equals(uploaderUrl)) {
                return true;
            }
        }
        return false;
    }

    private static void save(final Context context, final List<Entry> entries) {
        final JSONArray array = new JSONArray();
        try {
            for (final Entry e : entries) {
                final JSONObject o = new JSONObject();
                o.put(KEY_SERVICE_ID, e.serviceId);
                o.put(KEY_URL, e.url);
                o.put(KEY_NAME, e.name);
                array.put(o);
            }
        } catch (final JSONException e) {
            throw new IllegalStateException("Could not serialize channel blacklist", e);
        }
        prefs(context).edit().putString(PREF_KEY, array.toString()).apply();
    }

    private static SharedPreferences prefs(final Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context);
    }
}
