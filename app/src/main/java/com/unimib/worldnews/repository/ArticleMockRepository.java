
package com.unimib.worldnews.repository;

import android.app.Application;

import com.unimib.worldnews.R;
import com.unimib.worldnews.database.ArticleDAO;
import com.unimib.worldnews.database.ArticleRoomDatabase;
import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.model.ArticleAPIResponse;
import com.unimib.worldnews.service.ServiceLocator;
import com.unimib.worldnews.util.Constants;
import com.unimib.worldnews.util.JSONParserUtils;
import com.unimib.worldnews.util.ResponseCallback;

import java.io.IOException;
import java.util.List;
/*
application:	Accesso al contesto e alle risorse dell'applicazione.
responseCallback:	Comunicazione dei risultati al chiamante.
articleDao:	Accesso ai dati persistenti attraverso Room.
 */
public class ArticleMockRepository implements IArticleRepository {

    private final Application application;
    private final ResponseCallback responseCallback;
    private final ArticleDAO articleDao;

    public ArticleMockRepository(
            Application application,
            ResponseCallback responseCallback) {

        this.application = application;
        this.responseCallback = responseCallback;

        this.articleDao = ServiceLocator.getInstance()
                .getArticlesDB(application).newsDao();
    }

/*
country	Ignorato: il file JSON è fisso.
page	Ignorato: non è prevista paginazione.
lastUpdate	Ignorato: il JSON viene sempre riletto.
 */
    @Override
    public void fetchArticles(String country, int page, long lastUpdate) {

        ArticleAPIResponse articleApiResponse = null;

        JSONParserUtils jsonParserUtils =
                new JSONParserUtils(application.getApplicationContext());

        try {
            articleApiResponse = jsonParserUtils
                    .parseJSONFileWithGSon(Constants.SAMPLE_JSON_FILENAME);

            if (articleApiResponse != null) {
                saveDataInDatabase(articleApiResponse.getArticles());
            } else {
                responseCallback.onFailure(
                        application.getString(R.string.error_retrieving_news)); // da aggiungere in strings.xml
            }

        } catch (IOException e) {
            responseCallback.onFailure(
                    application.getString(R.string.error_retrieving_news)); // da aggiungere in strings.xml

            throw new RuntimeException(e);
        }
    }


    @Override
    public void updateArticles(Article article) {
        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {
            articleDao.updateArticle(article);
        });
    }

    @Override
    public void getFavoriteArticles() {
        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {
            responseCallback.onSuccess(
                    articleDao.getLiked(),
                    System.currentTimeMillis());
        });
    }
    @Override
    public void deleteFavoriteArticles() {
        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            articleDao.clearFavorites();

            responseCallback.onSuccess(
                    articleDao.getLiked(),
                    System.currentTimeMillis());
        });
    }

/*
Aggiorna gli articoli senza perdere le preferenze dell'utente, mettendo insieme quattro elementi introdotti precedentemente:
- L'Executor per eseguire le operazioni in un thread secondario.
- equals() per riconoscere gli articoli già memorizzati.
- insertNewsList() per recuperare gli identificatori generati da Room.
- La conservazione dello stato dei preferiti.
 */
    private void saveDataInDatabase(List<Article> articleList) {

        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            // Recupera gli articoli già presenti nel database
            List<Article> allArticles = articleDao.getAll();

            // Riconosce gli articoli già memorizzati
            // per preservare la chiave primaria e i preferiti
            for (Article article : allArticles) {

                if (articleList.contains(article)) {
                    articleList.set(
                            articleList.indexOf(article), article);
                }
            }

            // Inserisce gli articoli e recupera le chiavi primarie
            List<Long> insertedNewsIds =
                    articleDao.insertNewsList(articleList);

            for (int i = 0; i < articleList.size(); i++) {
                articleList.get(i).setUid(insertedNewsIds.get(i));
            }

            // Comunica il risultato al chiamante
            responseCallback.onSuccess(
                    articleList, System.currentTimeMillis());
        });
    }
/*
recupera gli articoli già memorizzati nel database Room, senza dover leggere nuovamente il file JSON.
Anche in questo caso utilizzeremo l'Executor e la callback, mantenendo la separazione tra accesso ai dati e interfaccia grafica.
 */
    private void readDataFromDatabase(long lastUpdate) {
        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {
            responseCallback.onSuccess(articleDao.getAll(), lastUpdate);
        });
    }

}
