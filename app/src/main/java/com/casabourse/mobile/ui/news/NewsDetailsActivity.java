/*
 * Projet : CasaBourse AI
 * Fichier : NewsDetailsActivity.java
 * Description : Écran d'affichage détaillé d'un article d'actualité financière connecté à l'API C# ASP.NET Core (F8)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.news;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.NewsDto;
import com.casabourse.mobile.data.repository.NewsRepository;

public class NewsDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_ARTICLE_ID = "articleId";

    private NewsRepository repository;
    private Toolbar toolbar;
    private TextView tvCategory;
    private TextView tvSourceTime;
    private TextView tvTitle;
    private TextView tvContent;

    private String articleId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_news_details);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        repository = new NewsRepository();

        if (getIntent() != null) {
            articleId = getIntent().getStringExtra(EXTRA_ARTICLE_ID);
        }

        initViews();
        setupToolbar();
        loadNewsArticle();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvCategory = findViewById(R.id.tv_news_detail_category);
        tvSourceTime = findViewById(R.id.tv_news_detail_source_time);
        tvTitle = findViewById(R.id.tv_news_detail_title);
        tvContent = findViewById(R.id.tv_news_detail_content);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadNewsArticle() {
        if (articleId == null) {
            tvTitle.setText("Identifiant d'article manquant");
            tvContent.setText("Aucune information d'actualité disponible.");
            return;
        }

        repository.getNewsById(articleId).observe(this, resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                bindArticle(resource.data);
            } else if (resource.status == Resource.Status.ERROR) {
                tvTitle.setText("Actualité indisponible");
                tvContent.setText(resource.message != null ? resource.message : "Impossible de contacter le serveur d'actualités.");
            }
        });
    }

    private void bindArticle(NewsDto article) {
        tvCategory.setText(article.getCategory() != null ? article.getCategory() : "Bourse");
        String srcTime = (article.getSource() != null ? article.getSource() : "Source Bourse") +
                " • " + (article.getTimestamp() != null ? article.getTimestamp() : "");
        tvSourceTime.setText(srcTime);
        tvTitle.setText(article.getTitle() != null ? article.getTitle() : "Sans titre");
        String text = article.getContent() != null ? article.getContent() : article.getSnippet();
        tvContent.setText(text != null ? text : "Contenu indisponible.");
    }
}