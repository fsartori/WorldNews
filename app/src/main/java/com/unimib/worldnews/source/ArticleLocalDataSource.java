package com.unimib.worldnews.source;

import static com.unimib.worldnews.util.Constants.UNEXPECTED_ERROR;

import com.unimib.worldnews.database.ArticleDAO;
import com.unimib.worldnews.database.ArticleRoomDatabase;
import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.util.Constants;
import com.unimib.worldnews.util.SharedPreferencesUtils;

import java.util.List;

public class ArticleLocalDataSource
        extends BaseArticleLocalDataSource {

    private final ArticleDAO articleDAO;

    private final SharedPreferencesUtils sharedPreferencesUtil;

    public ArticleLocalDataSource(
            ArticleRoomDatabase newsRoomDatabase,
            SharedPreferencesUtils sharedPreferencesUtil) {

        this.articleDAO = newsRoomDatabase.newsDao();

        this.sharedPreferencesUtil = sharedPreferencesUtil;
    }

    // Recupera tutti gli articoli dal database locale
    @Override
    public void getArticles() {

        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            articleCallback.onSuccessFromLocal(
                    articleDAO.getAll());
        });
    }

    // Recupera gli articoli contrassegnati come preferiti
    @Override
    public void getFavoriteArticles() {

        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            List<Article> favoriteNews = articleDAO.getLiked();

            articleCallback.onNewsFavoriteStatusChanged(favoriteNews);
        });
    }

    // Aggiorna un articolo nel database locale
    @Override
    public void updateArticle(Article article) {

        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            int rowUpdatedCounter = articleDAO.updateArticle(article);

            // L'aggiornamento deve interessare esattamente una riga
            if (rowUpdatedCounter == 1) {

                // Rilettura dell'articolo aggiornato dal database
                Article updatedNews =
                        articleDAO.getArticle(article.getUid());

                articleCallback.onNewsFavoriteStatusChanged(
                        updatedNews,
                        articleDAO.getLiked());

            } else {

                articleCallback.onFailureFromLocal(
                        new Exception(UNEXPECTED_ERROR));
            }
        });
    }

    // Rimuove tutti gli articoli dall'elenco dei preferiti
    @Override
    public void deleteFavoriteArticles() {

        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            List<Article> favoriteArticles = articleDAO.getLiked();

            // Modifica lo stato degli articoli
            for (Article article : favoriteArticles) {
                article.setLiked(false);
            }

            // Aggiorna gli articoli nel database
            int updatedRowsNumber =
                    articleDAO.updateListFavoriteArticles(favoriteArticles);

            // Verifica che tutti gli articoli siano stati aggiornati
            if (updatedRowsNumber == favoriteArticles.size()) {

                articleCallback.onDeleteFavoriteNewsSuccess(favoriteArticles);

            } else {

                articleCallback.onFailureFromLocal(
                        new Exception(UNEXPECTED_ERROR));
            }
        });
    }

    // Memorizza nel database gli articoli ricevuti
// dalla sorgente remota, preservando i preferiti
    @Override
    public void insertArticles(List<Article> articlesList) {

        ArticleRoomDatabase.databaseWriteExecutor.execute(() -> {

            // Recupera gli articoli già presenti nel database
            List<Article> allArticles = articleDAO.getAll();

            if (articlesList != null) {

                // Preserva le chiavi primarie e lo stato dei preferiti
                for (Article article : allArticles) {

                    if (articlesList.contains(article)) {

                        articlesList.set(
                                articlesList.indexOf(article),
                                article);
                    }
                }

                // Inserisce gli articoli nel database
                List<Long> insertedNewsIds =
                        articleDAO.insertNewsList(articlesList);

                // Assegna agli articoli le chiavi primarie
                // restituite da Room
                for (int i = 0; i < articlesList.size(); i++) {

                    articlesList.get(i).setUid(insertedNewsIds.get(i));
                }

                // Memorizza l'istante dell'ultimo aggiornamento
                /*sharedPreferencesUtil.writeStringData(
                        Constants.SHARED_PREFERENCES_FILENAME,
                        Constants.SHARED_PREFERENCES_LAST_UPDATE,
                        String.valueOf(System.currentTimeMillis()));*/
                //Esercitazione 9: evitiamo un possibile ClassCastException
                sharedPreferencesUtil.writeStringData(
                        Constants.SHARED_PREFERENCES_FILENAME,
                        Constants.SHARED_PREFERENCES_LAST_UPDATE,
                        String.valueOf(System.currentTimeMillis()));

                // Rilegge gli articoli dal database e notifica il Repository
                articleCallback.onSuccessFromLocal(articleDAO.getAll());

            } else {

                articleCallback.onFailureFromLocal(
                        new Exception(UNEXPECTED_ERROR));
            }
        });
    }
}