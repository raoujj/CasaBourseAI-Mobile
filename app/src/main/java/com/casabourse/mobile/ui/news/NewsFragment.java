/*
 * Projet : CasaBourse AI
 * Fichier : NewsFragment.java
 * Description : Fragment de consultation du fil d'actualités financières avec ouverture des détails par Intent (F8)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.news;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.NewsArticle;

public class NewsFragment extends Fragment implements NewsAdapter.OnNewsClickListener {

    private NewsViewModel viewModel;
    private NewsAdapter adapter;
    private RecyclerView rvNews;
    private ProgressBar pbNews;

    public static NewsFragment newInstance() {
        return new NewsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_news, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(NewsViewModel.class);

        rvNews = view.findViewById(R.id.rv_news);
        pbNews = view.findViewById(R.id.pb_news);

        adapter = new NewsAdapter(this);
        rvNews.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvNews.setAdapter(adapter);

        viewModel.getNews().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            pbNews.setVisibility(resource.status == Resource.Status.LOADING ? View.VISIBLE : View.GONE);
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                adapter.setArticles(resource.data);
            }
        });
    }

    @Override
    public void onNewsClick(NewsArticle article) {
        if (article != null) {
            Intent intent = new Intent(requireContext(), NewsDetailsActivity.class);
            intent.putExtra(NewsDetailsActivity.EXTRA_ARTICLE_ID, article.getId());
            startActivity(intent);
        }
    }
}