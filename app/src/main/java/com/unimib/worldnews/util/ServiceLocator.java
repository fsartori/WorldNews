
package com.unimib.worldnews.util;

import android.app.Application;

import com.unimib.worldnews.database.ArticleRoomDatabase;
import com.unimib.worldnews.service.ArticleAPIService;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
//Import per Esercitazione 9
import android.app.Application;

import com.unimib.worldnews.R;
import com.unimib.worldnews.database.ArticleRoomDatabase;
import com.unimib.worldnews.repository.ArticleRepository;
import com.unimib.worldnews.source.ArticleLocalDataSource;
import com.unimib.worldnews.source.ArticleMockDataSource;
import com.unimib.worldnews.source.ArticleRemoteDataSource;
import com.unimib.worldnews.source.BaseArticleLocalDataSource;
import com.unimib.worldnews.source.BaseArticleRemoteDataSource;

public class ServiceLocator {

    private static volatile ServiceLocator INSTANCE = null;

    private ServiceLocator() {
    }

    public static ServiceLocator getInstance() {
        if (INSTANCE == null) {
            synchronized (ServiceLocator.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ServiceLocator();
                }
            }
        }
        return INSTANCE;
    }
    // User-Agent che identifica il client come Chrome su Windows.
    /*OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(chain -> {
                Request request = chain.request().newBuilder()
                        .header("User-Agent",
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                        .build();
                return chain.proceed(request);
            })
            .build();*/

    // Esercitazione 8 - Identificazione del client HTTP: User-Agent che identifica il client come WorldNews su Android, con attributo client dichiarato private final.
    private final OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(chain -> {
                Request request = chain.request().newBuilder()
                        .header("User-Agent", "WorldNews/1.0 (Android)")
                        .build();

                return chain.proceed(request);
            })
            .build();

    public ArticleAPIService getArticleAPIService() {
        Retrofit retrofit = new Retrofit.Builder()  //Avvia la costruzione dell'oggetto.
                .baseUrl(Constants.NEWS_API_BASE_URL) // Imposta l'indirizzo di base della News API.
                .client(client) //Configura il client HTTP OkHttp.
                .addConverterFactory(GsonConverterFactory.create()) //Configura la conversione JSON attraverso Gson.
                .build(); //Costruisce l'oggetto Retrofit.

        return retrofit.create(ArticleAPIService.class); //Fornisce l'implementazione dell'interfaccia Java.
    }

    // Esercitazione 9 - Recupera l'istanza del database Room
    public ArticleRoomDatabase getNewsDao(Application application) {

        return ArticleRoomDatabase.getDatabase(application);
    }

    // Esercitazione 9 - Costruisce il Repository iniettando le sorgenti dati locale e remota
    public ArticleRepository getArticlesRepository(
            Application application, boolean debugMode) {

        BaseArticleRemoteDataSource newsRemoteDataSource;
        BaseArticleLocalDataSource newsLocalDataSource;

        SharedPreferencesUtils sharedPreferencesUtil =
                new SharedPreferencesUtils(application);

        if (debugMode) {

            JSONParserUtils jsonParserUtil =
                    new JSONParserUtils(application);

            newsRemoteDataSource =
                    new ArticleMockDataSource(jsonParserUtil);

        } else {

            newsRemoteDataSource =
                    new ArticleRemoteDataSource(
                            application.getString(R.string.news_api_key));
        }

        newsLocalDataSource = new ArticleLocalDataSource(
                getNewsDao(application),
                sharedPreferencesUtil);

        return new ArticleRepository(
                newsRemoteDataSource,
                newsLocalDataSource);
    }

    public ArticleRoomDatabase getArticlesDB(Application application) {
        return ArticleRoomDatabase.getDatabase(application);
    }
}
