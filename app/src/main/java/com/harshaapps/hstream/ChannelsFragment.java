package com.harshaapps.hstream;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.harshaapps.hstream.auth.AuthProvider;
import com.harshaapps.hstream.channels.*;


import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ChannelsFragment extends Fragment implements ChannelAdapter.OnChannelClickListener {
    private static final String TAG = "ChannelsFragment";
    private List<Channel> allChannels;
    private ChannelRepository repository;
    private ChannelAdapter adapter;
    private TabLayout languageTabs, genreTabs;
    private RecyclerView channelsRecyclerView;
    private Toolbar toolbar;
    private String selectedLanguage = "All";
    private String selectedGenre = "All";
    private AuthProvider authProvider;
    private ChannelService channelService;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        repository = new ChannelRepository(requireContext());
        authProvider = new AuthProvider(requireContext());
        channelService = new ChannelService(requireContext());
        Log.d(TAG, "ChannelsFragment created");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View cView = inflater.inflate(R.layout.fragment_channels, container, false);
        Log.d(TAG, "Fragment view created");
        return cView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "View created, setting up UI");
        setupToolbar(view);
        initializeViews(view);
        loadInitialData();

        // Check if there's a channel to play after login
        checkChannelToPlayAfterLogin();
    }

    private void setupToolbar(View view) {
        toolbar = view.findViewById(R.id.toolbar);
        if (getActivity() != null) {
            ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);
            Log.d(TAG, "Toolbar setup complete");
        } else {
            Log.e(TAG, "Activity is null, cannot setup toolbar");
        }
    }

    private void initializeViews(View view) {
        languageTabs = view.findViewById(R.id.languageTabs);
        genreTabs = view.findViewById(R.id.genreTabs);
        channelsRecyclerView = view.findViewById(R.id.channelsRecyclerView);

        if (languageTabs == null) Log.e(TAG, "languageTabs is null");
        if (genreTabs == null) Log.e(TAG, "genreTabs is null");
        if (channelsRecyclerView == null) Log.e(TAG, "channelsRecyclerView is null");

        adapter = new ChannelAdapter();
        adapter.setOnChannelClickListener(this); // Set the click listener
        channelsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        channelsRecyclerView.setAdapter(adapter);

        setupTabListeners();
        Log.d(TAG, "Views initialized");
    }

    private void loadInitialData() {
        Log.d(TAG, "Loading initial data from repository");
        repository.loadChannels(new ChannelRepository.DataLoadCallback() {
            @Override
            public void onChannelsLoaded(List<Channel> channels) {
                Log.d(TAG, "Channels loaded callback: " + (channels != null ? channels.size() : "null") + " channels");
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (channels != null && !channels.isEmpty()) {
                            allChannels = channels;
                            Log.d(TAG, "Setting up tabs with " + channels.size() + " channels");
                            setupTabs();
                            filterChannels();
                            Toast.makeText(getContext(), "Loaded " + channels.size() + " channels", Toast.LENGTH_SHORT).show();
                        } else {
                            Log.e(TAG, "No channels received or empty list");
                            Toast.makeText(getContext(), "No channels found", Toast.LENGTH_LONG).show();
                        }
                    });
                } else {
                    Log.e(TAG, "Activity is null, cannot update UI");
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error loading channels: " + error);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
    }

    private void setupTabs() {
        if (getActivity() == null || allChannels == null) {
            Log.e(TAG, "Cannot setup tabs - activity or channels null");
            return;
        }

        Log.d(TAG, "Setting up tabs with " + allChannels.size() + " channels");

        // Setup language tabs
        languageTabs.removeAllTabs();
        TabLayout.Tab allLanguageTab = languageTabs.newTab().setText("All");
        languageTabs.addTab(allLanguageTab, true);

        Set<String> languages = new HashSet<>();
        for (Channel channel : allChannels) {
            String language = channel.getChannelLanguage();
            if (language != null && !language.isEmpty()) {
                languages.add(language);
            }
        }

        Log.d(TAG, "Found " + languages.size() + " unique languages");
        for (String language : languages) {
            languageTabs.addTab(languageTabs.newTab().setText(language));
        }

        // Setup genre tabs
        genreTabs.removeAllTabs();
        TabLayout.Tab allGenreTab = genreTabs.newTab().setText("All");
        genreTabs.addTab(allGenreTab, true);

        Set<String> categories = new HashSet<>();
        for (Channel channel : allChannels) {
            String category = channel.getChannelCategory();
            if (category != null && !category.isEmpty()) {
                categories.add(category);
            }
        }

        Log.d(TAG, "Found " + categories.size() + " unique categories");
        for (String category : categories) {
            genreTabs.addTab(genreTabs.newTab().setText(category));
        }

        Log.d(TAG, "Tabs setup complete");
    }

    private void setupTabListeners() {
        languageTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedLanguage = tab.getText().toString();
                Log.d(TAG, "Language tab selected: " + selectedLanguage);
                filterChannels();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        genreTabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                selectedGenre = tab.getText().toString();
                Log.d(TAG, "Genre tab selected: " + selectedGenre);
                filterChannels();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void filterChannels() {
        Log.d(TAG, "Filtering channels. All channels: " + (allChannels != null ? allChannels.size() : "null") +
                ", Language: " + selectedLanguage + ", Genre: " + selectedGenre);

        if (allChannels == null) {
            Log.e(TAG, "Cannot filter - allChannels is null");
            return;
        }

        List<Channel> filteredChannels = new ArrayList<>();
        for (Channel channel : allChannels) {
            boolean languageMatch = "All".equals(selectedLanguage) ||
                    (channel.getChannelLanguage() != null &&
                            channel.getChannelLanguage().equals(selectedLanguage));
            boolean genreMatch = "All".equals(selectedGenre) ||
                    (channel.getChannelCategory() != null &&
                            channel.getChannelCategory().equals(selectedGenre));

            if (languageMatch && genreMatch) {
                filteredChannels.add(channel);
            }
        }

        Log.d(TAG, "Filtered to " + filteredChannels.size() + " channels");
        adapter.setChannels(filteredChannels);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.main_menu, menu);

        // Setup search functionality
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterChannelsBySearch(newText);
                return true;
            }
        });

        // Add login/logout menu item
        MenuItem authItem = menu.findItem(R.id.action_auth);
        if (authItem != null) {
            updateAuthMenuItem(authItem);
        }

        super.onCreateOptionsMenu(menu, inflater);
        Log.d(TAG, "Options menu created");
    }

    private void updateAuthMenuItem(MenuItem authItem) {
        if (authProvider.isLoggedIn()) {
            authItem.setTitle("Logout");
            authItem.setIcon(R.drawable.ic_logout);
        } else {
            authItem.setTitle("Login");
            authItem.setIcon(R.drawable.ic_login);
        }
    }

    private void filterChannelsBySearch(String query) {
        Log.d(TAG, "Searching for: " + query);
        if (allChannels == null) return;

        List<Channel> filteredChannels = new ArrayList<>();
        for (Channel channel : allChannels) {
            if (channel.getChannelName() != null &&
                    channel.getChannelName().toLowerCase().contains(query.toLowerCase())) {
                filteredChannels.add(channel);
            }
        }
        Log.d(TAG, "Search found " + filteredChannels.size() + " channels");
        adapter.setChannels(filteredChannels);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_refresh) {
            Log.d(TAG, "Refresh action selected");
            refreshChannels();
            return true;
        } else if (itemId == R.id.action_auth) {
            Log.d(TAG, "Auth action selected");
            handleAuthAction();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void handleAuthAction() {
        if (authProvider.isLoggedIn()) {
            // User is logged in, show logout confirmation
            showLogoutConfirmation();
        } else {
            // User is not logged in, show login
            showLoginFragment(null);
        }
    }

    private void showLogoutConfirmation() {
        if (getActivity() == null) return;

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    authProvider.logout();
                    Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
                    requireActivity().invalidateOptionsMenu(); // Refresh menu
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshChannels() {
        Log.d(TAG, "Refreshing channels");
        repository.refreshChannels(new ChannelRepository.DataLoadCallback() {
            @Override
            public void onChannelsLoaded(List<Channel> channels) {
                Log.d(TAG, "Refresh successful: " + (channels != null ? channels.size() : "null") + " channels");
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (channels != null && !channels.isEmpty()) {
                            allChannels = channels;
                            setupTabs();
                            filterChannels();
                            Toast.makeText(getContext(), "Refreshed " + channels.size() + " channels", Toast.LENGTH_SHORT).show();
                        } else {
                            Log.e(TAG, "No channels found after refresh");
                            Toast.makeText(getContext(), "No channels found after refresh", Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Refresh error: " + error);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Refresh error: " + error, Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
    }

    // Implement the channel click listener
    @Override
    public void onChannelClick(Channel channel) {
        Log.d(TAG, "Channel clicked: " + channel.getChannelName());

        // Check if user is logged in
        if (!authProvider.isLoggedIn()) {
            // Show login fragment with channel info
            showLoginFragment(channel);
        } else {
            // User is logged in, fetch channel URL and play
            fetchAndPlayChannel(channel);
        }
    }

    private void showLoginFragment(Channel channel) {
        if (channel != null) {
            // Show login for specific channel
            LoginFragment loginFragment = LoginFragment.newInstance(
                    channel.getChannelId(),
                    channel.getChannelName()
            );
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_hstream, loginFragment)
                    .addToBackStack("login")
                    .commit();

            Log.d(TAG, "Login fragment shown for channel: " + channel.getChannelName());
        } else {
            // Show general login
            LoginFragment loginFragment = LoginFragment.newInstance();
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_hstream, loginFragment)
                    .addToBackStack("login")
                    .commit();

            Log.d(TAG, "General login fragment shown");
        }
    }

    private void fetchAndPlayChannel(Channel channel) {
        Log.d(TAG, "Fetching channel URL for: " + channel.getChannelName());

        // Show loading message
        Toast.makeText(getContext(), "Fetching stream URL for " + channel.getChannelName() + "...", Toast.LENGTH_SHORT).show();

        channelService.getChannelUrl(channel.getChannelId(), new ChannelService.ChannelUrlCallback() {
            @Override
            public void onSuccess(String channelUrl) {
                requireActivity().runOnUiThread(() -> {
                    Log.d(TAG, "Successfully fetched channel URL: " + channelUrl);

                    // Set the channel URL and play
                    channel.setChannelUrl(channelUrl);

                    // Show success message with URL (for debugging)
                    String debugMessage = "Stream URL fetched!\nChannel: " + channel.getChannelName();
                    if (channelUrl.length() > 50) {
                        debugMessage += "\nURL: " + channelUrl.substring(0, 50) + "...";
                    } else {
                        debugMessage += "\nURL: " + channelUrl;
                    }

                    Toast.makeText(getContext(), debugMessage, Toast.LENGTH_LONG).show();

                    // Now play the channel with the actual URL
                    playChannelImplementation(channel);
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    Log.e(TAG, "Error fetching channel URL: " + error);

                    String errorMessage = "Failed to get stream URL";
                    if (error.contains("419")) {
                        errorMessage = "Session expired. Please login again.";
                        // Optionally force logout or show login
                        authProvider.logout();
                        requireActivity().invalidateOptionsMenu();
                    } else if (error.contains("403")) {
                        errorMessage = "Channel not available in your subscription";
                    } else if (error.contains("not logged in")) {
                        errorMessage = "Please login to watch channels";
                        showLoginFragment(channel);
                    }

                    Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void playChannel(Channel channel) {
        // This method is now just a wrapper that starts the fetch process
        fetchAndPlayChannel(channel);
    }

    private void playChannelImplementation(Channel channel) {
        if (channel.getChannelUrl() == null || channel.getChannelUrl().isEmpty()) {
            Log.e(TAG, "Channel URL is null or empty for: " + channel.getChannelName());
            Toast.makeText(getContext(), "Unable to play channel: No stream URL", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Starting playback for channel: " + channel.getChannelName() +
                " | URL: " + channel.getChannelUrl());

        // Show playing message
        Toast.makeText(getContext(), "Playing: " + channel.getChannelName(), Toast.LENGTH_SHORT).show();

        // TODO: Implement your actual player here
        // This is where you would start your video player with the channel URL

        // Example implementation (uncomment and modify as needed):
        /*
        try {
            Intent playerIntent = new Intent(getContext(), PlayerActivity.class);
            playerIntent.putExtra("channel_name", channel.getChannelName());
            playerIntent.putExtra("channel_url", channel.getChannelUrl());
            playerIntent.putExtra("channel_id", channel.getChannelId());
            playerIntent.putExtra("is_hd", channel.isHD());
            startActivity(playerIntent);
        } catch (Exception e) {
            Log.e(TAG, "Error starting player: " + e.getMessage());
            Toast.makeText(getContext(), "Error playing channel: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        */

        // For now, just log the URL and show a message
        Log.i(TAG, "READY TO PLAY - Channel: " + channel.getChannelName() +
                ", URL: " + channel.getChannelUrl() +
                ", HD: " + channel.isHD());
    }

    private void checkChannelToPlayAfterLogin() {
        // Check if there's a channel that was requested to play after login
        String channelIdToPlay = authProvider.getChannelToPlayAfterLogin();
        if (channelIdToPlay != null && allChannels != null) {
            Log.d(TAG, "Found channel to play after login: " + channelIdToPlay);

            // Find the channel by ID
            Channel channelToPlay = findChannelById(channelIdToPlay);
            if (channelToPlay != null) {
                Log.d(TAG, "Playing channel after login: " + channelToPlay.getChannelName());

                // Clear the stored channel ID
                authProvider.clearChannelToPlayAfterLogin();

                // Fetch and play the channel
                fetchAndPlayChannel(channelToPlay);
            } else {
                Log.e(TAG, "Channel not found with ID: " + channelIdToPlay);
                authProvider.clearChannelToPlayAfterLogin();
                Toast.makeText(getContext(), "Channel not found", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private Channel findChannelById(String channelId) {
        if (allChannels == null || channelId == null) {
            return null;
        }

        for (Channel channel : allChannels) {
            if (channelId.equals(channel.getChannelId())) {
                return channel;
            }
        }
        return null;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "ChannelsFragment resumed");

        // Refresh auth status in menu
        if (getActivity() != null) {
            getActivity().invalidateOptionsMenu();
        }

        // Check if we need to play a channel after returning from login
        checkChannelToPlayAfterLogin();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (repository != null) {
            repository.cleanup();
        }
        Log.d(TAG, "ChannelsFragment destroyed");
    }
}