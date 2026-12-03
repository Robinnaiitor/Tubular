package org.schabi.newpipe.settings;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;

import org.schabi.newpipe.R;
import org.schabi.newpipe.util.ChannelBlacklist;

import java.util.List;

/**
 * Lists the channels blacklisted from search results. Tapping a channel removes it again.
 */
public class ChannelBlacklistFragment extends BasePreferenceFragment {

    private static final String CATEGORY_KEY = "channel_blacklist_category";

    @Override
    public void onCreatePreferences(@Nullable final Bundle savedInstanceState,
                                    @Nullable final String rootKey) {
        addPreferencesFromResourceRegistry();
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        final PreferenceCategory category = findPreference(CATEGORY_KEY);
        if (category == null) {
            return;
        }
        category.removeAll();

        final List<ChannelBlacklist.Entry> entries =
                ChannelBlacklist.getAll(requireContext());

        if (entries.isEmpty()) {
            final Preference empty = new Preference(requireContext());
            empty.setKey("channel_blacklist_empty");
            empty.setTitle(R.string.channel_blacklist_empty);
            empty.setSelectable(false);
            empty.setIconSpaceReserved(false);
            category.addPreference(empty);
            return;
        }

        for (final ChannelBlacklist.Entry entry : entries) {
            final Preference pref = new Preference(requireContext());
            pref.setKey("blacklisted_" + entry.serviceId + "_" + entry.url);
            pref.setTitle(entry.name.isEmpty() ? entry.url : entry.name);
            pref.setSummary(entry.url);
            pref.setIconSpaceReserved(false);
            pref.setOnPreferenceClickListener(p -> {
                ChannelBlacklist.remove(requireContext(), entry);
                Toast.makeText(requireContext(), R.string.channel_blacklist_removed,
                        Toast.LENGTH_SHORT).show();
                refresh();
                return true;
            });
            category.addPreference(pref);
        }
    }
}
