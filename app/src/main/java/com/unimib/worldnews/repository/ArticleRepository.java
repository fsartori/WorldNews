package com.unimib.worldnews.repository;

import static com.unimib.worldnews.util.Constants.FRESH_TIMEOUT;

import androidx.lifecycle.MutableLiveData;

import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.model.ArticleAPIResponse;
import com.unimib.worldnews.model.Result;
import com.unimib.worldnews.source.ArticleCallback;
import com.unimib.worldnews.source.BaseArticleLocalDataSource;
import com.unimib.worldnews.source.BaseArticleRemoteDataSource;

import java.util.List;

// Esercitazione 9 - Repository che coordina
// la sorgente dati locale e quella remota
public class ArticleRepository implements ArticleCallback {

    private static final String TAG =
            ArticleRepository.class.getSimpleName();

    private final MutableLiveData<Result> allArticlesMutableLiveData;

    private final MutableLiveData<Result> favoriteNewsMutableLiveData;

    private final BaseArticleRemoteDataSource articleRemoteDataSource;

    private final BaseArticleLocalDataSource articleLocalDataSource;

    public ArticleRepository(
            BaseArticleRemoteDataSource articleRemoteDataSource,
            BaseArticleLocalDataSource articleLocalDataSource) {

        allArticlesMutableLiveData = new MutableLiveData<>();
        favoriteNewsMutableLiveData = new MutableLiveData<>();

        this.articleRemoteDataSource = articleRemoteDataSource;
        this.articleLocalDataSource = articleLocalDataSource;

        this.articleRemoteDataSource.setArticleCallback(this);
        this.articleLocalDataSource.setArticleCallback(this);
    }
    // Recupera gli articoli verificando la validità della cache
    public MutableLiveData<Result> fetchArticles(
            String country, int page, long lastUpdate) {

        long currentTime = System.currentTimeMillis();

        if (currentTime - lastUpdate > FRESH_TIMEOUT) {

            // Cache scaduta: richiede un aggiornamento remoto
            articleRemoteDataSource.getArticles(country);

        } else {

            // Cache ancora valida: recupera i dati locali
            articleLocalDataSource.getArticles();
        }

        return allArticlesMutableLiveData;
    }

    // Recupera gli articoli preferiti
    public MutableLiveData<Result> getFavoriteNews() {

        articleLocalDataSource.getFavoriteArticles();

        return favoriteNewsMutableLiveData;
    }

    // Aggiorna lo stato di un articolo
    public void updateArticle(Article article) {

        articleLocalDataSource.updateArticle(article);
    }

    // Rimuove tutti gli articoli dai preferiti
    public void deleteFavoriteArticles() {

        articleLocalDataSource.deleteFavoriteArticles();
    }

    // Callback invocata quando il recupero remoto ha avuto successo
    @Override
    public void onSuccessFromRemote(
            ArticleAPIResponse articleApiResponse,
            long lastUpdate) {

        // Delega alla sorgente locale la memorizzazione
        // degli articoli ricevuti dalla sorgente remota
        articleLocalDataSource.insertArticles(
                articleApiResponse.getArticles());
    }

    // Callback invocata quando il recupero remoto fallisce
    /*@Override
    public void onFailureFromRemote(Exception exception) {

        Result.Error result =
                new Result.Error(exception.getMessage());

        allArticlesMutableLiveData.postValue(result);
    }*/

    // Esercitazione 9 - Offline-first: in caso di errore remoto recuperiamo i dati locali
    @Override
    public void onFailureFromRemote(Exception exception) {

        articleLocalDataSource.getArticles();
    }

    // Callback invocata quando il recupero dal database ha successo
    @Override
    public void onSuccessFromLocal(List<Article> articleList) {

        Result.Success result = new Result.Success(
                new ArticleAPIResponse(articleList));

        allArticlesMutableLiveData.postValue(result);
    }

    // Callback invocata in caso di errore nella sorgente locale
    @Override
    public void onFailureFromLocal(Exception exception) {

        Result.Error resultError =
                new Result.Error(exception.getMessage());

        allArticlesMutableLiveData.postValue(resultError);

        favoriteNewsMutableLiveData.postValue(resultError);
    }

    // Notifica la modifica dello stato di un singolo preferito
    @Override
    public void onNewsFavoriteStatusChanged(
            Article article, List<Article> favoriteArticles) {

        // Rilegge dal database la lista completa degli articoli
        articleLocalDataSource.getArticles();

        // Pubblica la lista aggiornata dei preferiti
        favoriteNewsMutableLiveData.postValue(
                new Result.Success(
                        new ArticleAPIResponse(favoriteArticles)));
    }

    // Notifica il recupero della lista dei preferiti
    @Override
    public void onNewsFavoriteStatusChanged(
            List<Article> favoriteArticles) {

        favoriteNewsMutableLiveData.postValue(
                new Result.Success(
                        new ArticleAPIResponse(favoriteArticles)));
    }

    // Notifica la rimozione di tutti i preferiti
    @Override
    public void onDeleteFavoriteNewsSuccess(
            List<Article> favoriteArticles) {

        // Rilegge entrambe le liste dal database
        articleLocalDataSource.getArticles();

        articleLocalDataSource.getFavoriteArticles();
    }
}