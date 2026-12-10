package com.unimib.worldnews.ui.home.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.unimib.worldnews.repository.ArticleRepository;

public class ArticleViewModelFactory
        implements ViewModelProvider.Factory {

    private final ArticleRepository articleRepository;

    public ArticleViewModelFactory(
            ArticleRepository articleRepository) {

        this.articleRepository = articleRepository;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(
            @NonNull Class<T> modelClass) {

        if (modelClass.isAssignableFrom(ArticleViewModel.class)) {

            return (T) new ArticleViewModel(articleRepository);
        }

        throw new IllegalArgumentException(
                "Unknown ViewModel class");
    }
}
