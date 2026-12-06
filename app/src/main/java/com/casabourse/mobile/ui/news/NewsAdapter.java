/*
 * Projet : CasaBourse AI
 * Fichier : NewsAdapter.java
 * Description : Adaptateur RecyclerView pour les articles d'actualités financières avec clic d'ouverture (F8)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.news;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.casabourse.mobile.R;
import com.casabourse.mobile.data.model.NewsArticle;

import java.util.ArrayList;
import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    public interface OnNewsClickListener {
        void onNewsClick(NewsArticle article);
    }

    private final List<NewsArticle> articles = new ArrayList<>();
    private final OnNewsClickListener listener;

    public NewsAdapter(OnNewsClickListener listener) {
        this.listener = listener;
    }

    public void setArticles(List<NewsArticle> newArticles) {
        this.articles.clear();
        if (newArticles != null) {
            this.articles.addAll(newArticles);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_news, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        NewsArticle article = articles.get(position);
        holder.bind(article, listener);
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    static class NewsViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCategory;
        private final TextView tvSource;
        private final TextView tvTime;
        private final TextView tvTitle;
        private final TextView tvSnippet;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_news_category);
            tvSource = itemView.findViewById(R.id.tv_news_source);
            tvTime = itemView.findViewById(R.id.tv_news_time);
            tvTitle = itemView.findViewById(R.id.tv_news_title);
            tvSnippet = itemView.findViewById(R.id.tv_news_snippet);
        }

        public void bind(NewsArticle article, OnNewsClickListener listener) {
            tvCategory.setText(article.getCategory());
            tvSource.setText(article.getSource());
            tvTime.setText(article.getTimestamp());
            tvTitle.setText(article.getTitle());
            tvSnippet.setText(article.getSnippet());

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onNewsClick(article);
            });
        }
    }
}