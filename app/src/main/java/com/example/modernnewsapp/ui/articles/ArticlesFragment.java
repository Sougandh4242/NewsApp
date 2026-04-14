package com.example.modernnewsapp.ui.articles;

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
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.modernnewsapp.R;
import com.example.modernnewsapp.adapters.NewsAdapter;
import com.example.modernnewsapp.api.ApiClient;
import com.example.modernnewsapp.api.NewsApiService;
import com.example.modernnewsapp.models.NewsArticle;
import com.example.modernnewsapp.models.NewsResponse;
import com.example.modernnewsapp.ui.BaseNewsFragment; // <-- NEW IMPORT
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

//
// --- STEP 1: This now "extends BaseNewsFragment" ---
//
public class ArticlesFragment extends BaseNewsFragment {

    private final String API_KEY = "128db9ab5a5dc301fa49896e0514321f" +
            "3";

    private boolean isLoading = false;
    private int currentPage = 1;
    private final int pageSize = 10;
    private String currentCategory = "general";
    private boolean canLoadMore = true;

    private RecyclerView newsRecyclerView;
    private ProgressBar progressBar;
    private NewsAdapter adapter;
    private final List<NewsArticle> articles = new ArrayList<>();

    private StaggeredGridLayoutManager staggeredGridLayoutManager;
    private LinearLayoutManager linearLayoutManager;
    private SwitchMaterial headlinesSwitch;
    private TabLayout tabLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_articles, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- STEP 2: We no longer call "setHasOptionsMenu(true)" ---
        // (Our BaseNewsFragment does this for us)

        newsRecyclerView = view.findViewById(R.id.newsRecyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        tabLayout = view.findViewById(R.id.tabLayout);
        headlinesSwitch = view.findViewById(R.id.headlinesSwitch);

        staggeredGridLayoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        linearLayoutManager = new LinearLayoutManager(requireContext());

        setupRecyclerView();
        setupTabLayout();
        setupSwitchListener();

        if (API_KEY.equals("YOUR_GNEWS_API_KEY")) {
            Toast.makeText(requireContext(), "Please add your GNews.io API Key to ArticlesFragment.java", Toast.LENGTH_LONG).show();
        } else {
            fetchNews(currentCategory);
        }
    }

    //
    // --- STEP 3: ALL MENU METHODS ARE GONE ---
    // (onCreateOptionsMenu and onOptionsItemSelected are now handled by BaseNewsFragment)
    //

    // --- STEP 4: We just provide the "refreshList" method ---
    @Override
    public void refreshList() {
        articles.clear();
        adapter.notifyDataSetChanged();
        currentPage = 1;
        canLoadMore = true;
        fetchNews(currentCategory);
    }

    // --- All other methods are exactly the same ---

    private void setupSwitchListener() {
        headlinesSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                newsRecyclerView.setLayoutManager(linearLayoutManager);
                adapter.setHeadlinesOnly(true);
            } else {
                newsRecyclerView.setLayoutManager(staggeredGridLayoutManager);
                adapter.setHeadlinesOnly(false);
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void setupTabLayout() {
        tabLayout.addTab(tabLayout.newTab().setText("General"));
        tabLayout.addTab(tabLayout.newTab().setText("Sports"));
        tabLayout.addTab(tabLayout.newTab().setText("Technology"));
        tabLayout.addTab(tabLayout.newTab().setText("Business"));
        tabLayout.addTab(tabLayout.newTab().setText("Entertainment"));
        tabLayout.addTab(tabLayout.newTab().setText("Science"));
        tabLayout.addTab(tabLayout.newTab().setText("Health"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String selectedCategory = Objects.toString(tab.getText(), "general").toLowerCase(Locale.ROOT);
                if (!selectedCategory.equals(currentCategory)) {
                    currentCategory = selectedCategory;
                    refreshList(); // Use our new method name
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }
            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    private void setupRecyclerView() {
        newsRecyclerView.setLayoutManager(staggeredGridLayoutManager);
        adapter = new NewsAdapter(requireContext(), articles);
        newsRecyclerView.setAdapter(adapter);

        newsRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                int lastVisibleItem;
                if (recyclerView.getLayoutManager() instanceof LinearLayoutManager) {
                    lastVisibleItem = ((LinearLayoutManager) recyclerView.getLayoutManager()).findLastVisibleItemPosition();
                } else {
                    int[] lastVisibleItems = ((StaggeredGridLayoutManager) recyclerView.getLayoutManager()).findLastVisibleItemPositions(null);
                    lastVisibleItem = 0;
                    for (int pos : lastVisibleItems) {
                        if (pos > lastVisibleItem) {
                            lastVisibleItem = pos;
                        }
                    }
                }

                if (!isLoading && canLoadMore && lastVisibleItem >= adapter.getItemCount() - 3) {
                    currentPage++;
                    fetchNews(currentCategory);
                }
            }
        });
    }

    private void fetchNews(String category) {
        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);

        NewsApiService apiService = ApiClient.getClient().create(NewsApiService.class);
        Call<NewsResponse> call = apiService.getNews(API_KEY, "us", category, "en", currentPage, pageSize);

        call.enqueue(new Callback<NewsResponse>() {
            @Override
            public void onResponse(@NonNull Call<NewsResponse> call, @NonNull Response<NewsResponse> response) {
                if (!isAdded()) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null && response.body().getArticles() != null) {
                    List<NewsArticle> fetchedArticles = response.body().getArticles();
                    if (fetchedArticles.isEmpty()) {
                        canLoadMore = false;
                        Toast.makeText(requireContext(), "No more articles", Toast.LENGTH_SHORT).show();
                    } else {
                        int startPosition = articles.size();
                        articles.addAll(fetchedArticles);
                        adapter.notifyItemRangeInserted(startPosition, fetchedArticles.size());
                    }
                } else {
                    Toast.makeText(requireContext(), "Failed to get news. Check API Key.", Toast.LENGTH_LONG).show();
                    try {
                        Log.e("ArticlesFragment", "API Error: " + response.errorBody().string());
                    } catch (Exception e) {
                        Log.e("ArticlesFragment", "Error parsing error body", e);
                    }
                }
                progressBar.setVisibility(View.GONE);
                isLoading = false;
            }

            @Override
            public void onFailure(@NonNull Call<NewsResponse> call, @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }
                Log.e("ArticlesFragment", "Error fetching news", t);
                Toast.makeText(requireContext(), "An error occurred.", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                isLoading = false;
            }
        });
    }
}