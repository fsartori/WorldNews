package com.unimib.worldnews.source;

// Classe astratta che definisce il comportamento
// delle sorgenti di dati remote
public abstract class BaseArticleRemoteDataSource {

    protected ArticleCallback articleCallback;

    public void setArticleCallback(ArticleCallback articleCallback) {
        this.articleCallback = articleCallback;
    }

    public abstract void getArticles(String country);
}