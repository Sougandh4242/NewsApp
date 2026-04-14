package com.example.modernnewsapp.ui.videos;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.modernnewsapp.R;
import com.example.modernnewsapp.adapters.VideoAdapter;
import com.example.modernnewsapp.api.YouTubeApiClient;
import com.example.modernnewsapp.api.YouTubeApiService;
import com.example.modernnewsapp.models.VideoArticle;
import com.example.modernnewsapp.models.VideoResponse;
import com.example.modernnewsapp.ui.BaseNewsFragment; // <-- NEW IMPORT
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

//
// --- STEP 1: This now "extends BaseNewsFragment" ---
//
public class VideosFragment extends BaseNewsFragment {

    private final String API_KEY = "AIzaSyDqyOkT7Svtf1wZx8d-HmMoL1-YUoz088Y";

    private final Map<String, String> channelPlaylists = new LinkedHashMap<>();
    private String currentPlaylistId = "";

    private boolean isLoading = false;
    private final int maxResults = 20;
    private String nextPageToken = null;

    private RecyclerView videoRecyclerView;
    private ProgressBar progressBar;
    private SwitchMaterial headlinesSwitch;
    private TabLayout tabLayoutVideos;
    private VideoAdapter adapter;
    private final List<VideoArticle> videos = new ArrayList<>();
    private LinearLayoutManager linearLayoutManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_videos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- STEP 2: We no longer call "setHasOptionsMenu(true)" ---
        // (Our BaseNewsFragment does this for us)

        channelPlaylists.put("Sky News", "UUoMdktPbSTixAyNGwb-UYkQ");
        channelPlaylists.put("BBC News", "UU16niRr50-MSBwiO3YDb3RA");
        channelPlaylists.put("NBC News", "UUeY0bbntWzzVIaj2z3QigXg");
        channelPlaylists.put("Al Jazeera", "UUNye-wNBqNL5ZzHSJj3l8Bg");

        currentPlaylistId = channelPlaylists.values().iterator().next();

        videoRecyclerView = view.findViewById(R.id.videoRecyclerView);
        progressBar = view.findViewById(R.id.progressBarVideos);
        headlinesSwitch = view.findViewById(R.id.headlinesSwitchVideos);
        tabLayoutVideos = view.findViewById(R.id.tabLayoutVideos);
        linearLayoutManager = new LinearLayoutManager(requireContext());

        setupRecyclerView();
        setupSwitchListener();
        setupTabLayout();

        if (API_KEY.equals("YOUR_YOUTUBE_API_KEY_HERE")) {
            Toast.makeText(requireContext(), "Please add your YouTube API Key", Toast.LENGTH_LONG).show();
        } else {
            fetchVideos();
        }
    }

    //
    // --- STEP 3: ALL MENU METHODS ARE GONE ---
    // (onCreateOptionsMenu and onOptionsItemSelected are now handled by BaseNewsFragment)
    //

    // --- STEP 4: We just provide the "refreshList" method ---
    @Override
    public void refreshList() {
        isLoading = false;
        videos.clear();
        adapter.notifyDataSetChanged();
        nextPageToken = null; // Reset pagination to page 1
        fetchVideos();
    }

    // --- All other methods are exactly the same ---

    private void setupTabLayout() {
        tabLayoutVideos.removeAllTabs();
        for (String channelName : channelPlaylists.keySet()) {
            tabLayoutVideos.addTab(tabLayoutVideos.newTab().setText(channelName));
        }

        tabLayoutVideos.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String selectedChannelName = Objects.toString(tab.getText(), "BBC News");
                String selectedPlaylistId = channelPlaylists.get(selectedChannelName);

                if (selectedPlaylistId != null && !selectedPlaylistId.equals(currentPlaylistId)) {
                    currentPlaylistId = selectedPlaylistId;
                    refreshList(); // Use our new method name
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }
            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    private void setupSwitchListener() {
        headlinesSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            adapter.setHeadlinesOnly(isChecked);
            adapter.notifyDataSetChanged();
        });
    }

    private void setupRecyclerView() {
        videoRecyclerView.setLayoutManager(linearLayoutManager);
        adapter = new VideoAdapter(requireContext(), videos);
        videoRecyclerView.setAdapter(adapter);

        videoRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                int lastVisibleItem = linearLayoutManager.findLastVisibleItemPosition();

                if (!isLoading && nextPageToken != null && lastVisibleItem >= adapter.getItemCount() - 5) {
                    fetchVideos();
                }
            }
        });
    }

    private void fetchVideos() {
        if (isLoading) return;

        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);

        YouTubeApiService apiService = YouTubeApiClient.getClient().create(YouTubeApiService.class);

        String part = "snippet,contentDetails";

        Call<VideoResponse> call = apiService.getChannelVideos(
                part,
                currentPlaylistId,
                API_KEY,
                maxResults,
                nextPageToken
        );

        call.enqueue(new Callback<VideoResponse>() {
            @Override
            public void onResponse(@NonNull Call<VideoResponse> call, @NonNull Response<VideoResponse> response) {
                if (!isAdded()) return;

                if (response.isSuccessful() && response.body() != null && response.body().getVideos() != null) {
                    int startPosition = videos.size();
                    videos.addAll(response.body().getVideos());
                    adapter.notifyItemRangeInserted(startPosition, videos.size());

                    nextPageToken = response.body().getNextPageToken();

                } else {
                    Toast.makeText(requireContext(), "Failed to get videos. Check Logcat.", Toast.LENGTH_LONG).show();
                    try {
                        Log.e("VideosFragment", "API Error (" + currentPlaylistId + "): " + response.errorBody().string());
                    } catch (Exception e) {
                        Log.e("VideosFragment", "Error parsing error body", e);
                    }
                    nextPageToken = null;
                }
                progressBar.setVisibility(View.GONE);
                isLoading = false;
            }

            @Override
            public void onFailure(@NonNull Call<VideoResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                Log.e("VideosFragment", "Network Failure: " + t.getMessage());
                Toast.makeText(requireContext(), "An error occurred.", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                isLoading = false;
                nextPageToken = null;
            }
        });
    }
}