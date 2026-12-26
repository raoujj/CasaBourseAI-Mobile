/*
 * Projet : CasaBourse AI
 * Fichier : NewsDetailsActivity.java
 * Description : Écran de lecture détaillée d'un article financier géré via NewsDetailsViewModel (F8, MVVM)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.news;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.Resource;

public class NewsDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_ARTICLE_ID = "articleId";

    private NewsDetailsViewModel viewModel;

    private Toolbar toolbar;
    private TextView tvCategory;
    private TextView tvTitle;
    private TextView tvSourceTime;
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

        viewModel = new ViewModelProvider(this).get(NewsDetailsViewModel.class);

        if (getIntent() != null) {
            articleId = getIntent().getStringExtra(EXTRA_ARTICLE_ID);
        }
        if (articleId == null) articleId = "n1";

        initViews();
        setupToolbar();
        loadArticle();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvCategory = findViewById(R.id.tv_news_detail_category);
        tvTitle = findViewById(R.id.tv_news_detail_title);
        tvSourceTime = findViewById(R.id.tv_news_detail_source_time);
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

    private void loadArticle() {
        viewModel.getNewsById(articleId).observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null) {
                var dto = resource.data;
                tvCategory.setText(dto.getCategory() != null ? dto.getCategory() : "Bourse");
                tvTitle.setText(dto.getTitle() != null ? dto.getTitle() : "Article financier");

                String source = dto.getSource() != null ? dto.getSource() : "CasaFinance";
                String time = dto.getTimestamp() != null ? dto.getTimestamp() : "Aujourd'hui";
                tvSourceTime.setText(source + " • " + time);

                tvContent.setText(dto.getContent() != null ? dto.getContent() : (dto.getSnippet() != null ? dto.getSnippet() : ""));
            }
        });
    }
}