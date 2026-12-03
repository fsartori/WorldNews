
package com.unimib.worldnews.repository;

import static com.unimib.worldnews.util.Constants.FRESH_TIMEOUT;

import android.app.Application;

import androidx.annotation.NonNull;

import com.unimib.worldnews.R;
import com.unimib.worldnews.database.ArticleDAO;
import com.unimib.worldnews.database.ArticleRoomDatabase;
import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.model.ArticleAPIResponse;
import com.unimib.worldnews.service.ArticleAPIService;
import com.unimib.worldnews.service.ServiceLocator;
import com.unimib.worldnews.util.Constants;
import com.unimib.worldnews.util.ResponseCallback;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ArticleAPIRepository implements IArticleRepository {

    private static final String TAG =
            ArticleAPIRepository.class.getSimpleName();

    private final Application application;
    private final ArticleAPIService articleAPIService;
    private final ArticleDAO articleDAO;
    private final ResponseCallback responseCallback;

    public ArticleAPIRepository(
            Application application,
            ResponseCallback responseCallback) {

        this.application = application;

        this.articleAPIService = ServiceLocator.getInstance()
                .getArticleAPIService();

        this.articleDAO = ServiceLocator.getInstance()
                .getArticlesDB(application).newsDao();

        this.responseCallback = responseCallback;
    }


    @Override
    public void fetchArticles(String country, int page, long lastUpdate) {

        long currentTime = System.currentTimeMillis();

        // Verifica della validità della cache
        if (currentTime - lastUpdate > FRESH_TIMEOUT) {
/*
ritroviamo il metodo definito in ArticleAPIService, in cui confluiscono diversi passaggi svolti in precedenza:
country:	Selezione del Paese
TOP_HEADLINES_PAGE_SIZE_VALUE	5 – Costanti
R.string.news_api_key	6–7– Configurazione Gradle
getArticles()	8 – ArticleAPIService
articleAPIService	9 – Service Locator
 */
            Call<ArticleAPIResponse> articleResponseCall =
                    articleAPIService.getArticles(
                            country,
                            Constants.TOP_HEADLINES_PAGE_SIZE_VALUE,
                            application.getString(R.string.news_api_key));

            articleResponseCall.enqueue(new Callback<ArticleAPIResponse>() {

                @Override
                public void onResponse(
                        @NonNull Call<ArticleAPIResponse> call,
                        @NonNull Response<ArticleAPIResponse> response) {

                    if (response.body() != null
                            && response.isSuccessful()
                            && !response.body().getStatus().equals("error")) {

                        List<Article> articleList =
                                response.body().getArticles();

                        Article.filterArticles(articleList);

                        saveDataInDatabase(articleList);

                    } else {
                        responseCallback.onFailure(
                                application.getString(
                                        R.string.error_retrieving_news));
                    }
                }

                @Override
                public void onFailure(
                        @NonNull Call<ArticleAPIResponse> call,
                        @NonNull Throwable t) {

                    readDataFromDatabase(lastUpdate);
                }
            });

        } else {
            readDataFromDatabase(lastUpdate);
        }
    }

/*
Questo metodo aggiorna l'articolo nel database utilizzando un thread secondario.
Il TODO segnala la possibilità di introdurre una callback specifica per il cambiamento dello stato di preferito.
 */
    @Override
    public void updateArticles(Article article) {
        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {
            articleDAO.updateArticle(article);
            // TODO responseCallback.onNewsFavoriteStatusChanged(news);
        });
    }
 /*
 Il Repository recupera gli articoli preferiti e comunica il risultato attraverso la callback.
  */
    @Override
    public void getFavoriteArticles() {
        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {
            responseCallback.onSuccess(
                    articleDAO.getLiked(),
                    System.currentTimeMillis());
        });
    }
    //veresione con ciclo sugli articoli, no update sul DB
    /*
    @Override
    public void deleteFavoriteArticles() {
        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {
            List<Article> favoriteArticles = articleDAO.getLiked();

            for (Article article : favoriteArticles) {
                article.setLiked(false);
            }

            // TODO newsDao.updateListFavoriteNews(favoriteNews);

            responseCallback.onSuccess(
                    articleDAO.getLiked(),
                    System.currentTimeMillis());
        });
    }

     */
    //versione ottimizzata
    @Override
    public void deleteFavoriteArticles() {
        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            articleDAO.clearFavorites();

            responseCallback.onSuccess(
                    articleDAO.getLiked(),
                    System.currentTimeMillis());
        });
    }

    private void saveDataInDatabase(List<Article> articleList) {

        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            ArticleRoomDatabase database =
                    ServiceLocator.getInstance().getArticlesDB(application);

            // Aggiornamento atomico della cache
            database.runInTransaction(() -> {

                List<Article> allArticles = articleDAO.getAll();

                // Preserva le chiavi primarie e lo stato dei preferiti
                for (Article article : allArticles) {
                    if (articleList.contains(article)) {
                        articleList.set(
                                articleList.indexOf(article), article);
                    }
                }

                // Elimina i vecchi articoli non preferiti
                articleDAO.deleteCached();

                // Inserisce gli articoli nel database
                List<Long> insertedNewsIds =
                        articleDAO.insertNewsList(articleList);

                for (int i = 0; i < articleList.size(); i++) {
                    articleList.get(i).setUid(insertedNewsIds.get(i));
                }
            });

            // Notifica il completamento della transazione
            responseCallback.onSuccess(
                    articleList, System.currentTimeMillis());
        });
    }

    private void readDataFromDatabase(long lastUpdate) {

        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {
            responseCallback.onSuccess(
                    articleDAO.getAll(), lastUpdate);
        });
    }

}
