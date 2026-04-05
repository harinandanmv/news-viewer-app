package com.example.news_launcher;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NewsFragment extends Fragment {

    private static final String TAG = "NewsFragment";
    private static final String ARG_IS_SAVED_TAB = "is_saved_tab";
    private boolean isSavedTab;
    private NewsViewModel viewModel;
    private NewsAdapter adapter;
    private ProgressBar progressBar;
    private TextView emptyText;
    private LinearLayout filterContainer;
    private Spinner countrySpinner, categorySpinner;
    private ImageButton btnRefresh;

    private final String[] countries = {"India", "USA", "UK", "Canada", "Australia", "Singapore"};
    private final String[] countryCodes = {"in", "us", "gb", "ca", "au", "sg"};
    
    private final String[] categories = {"General", "World", "Nation", "Business", "Technology", "Entertainment", "Sports", "Science", "Health"};
    private final String[] categoryCodes = {"general", "world", "nation", "business", "technology", "entertainment", "sports", "science", "health"};

    public static NewsFragment newInstance(boolean isSavedTab) {
        NewsFragment fragment = new NewsFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_IS_SAVED_TAB, isSavedTab);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            isSavedTab = getArguments().getBoolean(ARG_IS_SAVED_TAB);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_news_list, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        emptyText = view.findViewById(R.id.emptyText);
        filterContainer = view.findViewById(R.id.filterContainer);
        countrySpinner = view.findViewById(R.id.countrySpinner);
        categorySpinner = view.findViewById(R.id.categorySpinner);
        btnRefresh = view.findViewById(R.id.btnRefresh);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new NewsAdapter(new NewsAdapter.OnArticleClickListener() {
            @Override
            public void onActionClick(Article article) {
                if (isSavedTab) {
                    viewModel.removeArticle(article.getUrl());
                    Toast.makeText(getContext(), "Removed from saved", Toast.LENGTH_SHORT).show();
                } else {
                    boolean saved = viewModel.saveArticle(article);
                    if (saved) {
                        Toast.makeText(getContext(), "Article saved!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Already saved!", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onItemClick(Article article) {
                ArticleDetailFragment detailFragment = ArticleDetailFragment.newInstance(article);
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, detailFragment)
                        .addToBackStack(null)
                        .commit();
            }
        }, isSavedTab);

        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(NewsViewModel.class);

        if (isSavedTab) {
            filterContainer.setVisibility(View.GONE);
            viewModel.getSavedArticles().observe(getViewLifecycleOwner(), articles -> {
                adapter.setArticles(articles != null ? articles : new ArrayList<>());
                emptyText.setVisibility((articles == null || articles.isEmpty()) ? View.VISIBLE : View.GONE);
            });
        } else {
            filterContainer.setVisibility(View.VISIBLE);
            setupSpinners();

            btnRefresh.setOnClickListener(v -> viewModel.fetchNews("ac308eafe7e802e290dcf8ca0fcd07c9", true));

            viewModel.getArticles().observe(getViewLifecycleOwner(), articles -> {
                adapter.setArticles(articles != null ? articles : new ArrayList<>());
                emptyText.setVisibility((articles == null || articles.isEmpty()) ? View.VISIBLE : View.GONE);
            });

            viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            });

            viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
                if (error != null) {
                    Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                }
            });
        }

        return view;
    }

    private void setupSpinners() {
        // Country Spinner
        ArrayAdapter<String> countryAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, countries);
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        countrySpinner.setAdapter(countryAdapter);
        
        // Category Spinner
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        // Set initial positions
        for (int i = 0; i < countryCodes.length; i++) {
            if (countryCodes[i].equals(viewModel.getCurrentCountry())) {
                countrySpinner.setSelection(i);
                break;
            }
        }
        for (int i = 0; i < categoryCodes.length; i++) {
            if (categoryCodes[i].equals(viewModel.getCurrentCategory())) {
                categorySpinner.setSelection(i);
                break;
            }
        }

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCountry = countryCodes[countrySpinner.getSelectedItemPosition()];
                String selectedCategory = categoryCodes[categorySpinner.getSelectedItemPosition()];
                
                if (!selectedCountry.equals(viewModel.getCurrentCountry()) || !selectedCategory.equals(viewModel.getCurrentCategory()) || viewModel.getArticles().getValue() == null) {
                    viewModel.setCountry(selectedCountry);
                    viewModel.setCategory(selectedCategory);
                    viewModel.fetchNews("ac308eafe7e802e290dcf8ca0fcd07c9", false);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        countrySpinner.setOnItemSelectedListener(listener);
        categorySpinner.setOnItemSelectedListener(listener);
    }
}
