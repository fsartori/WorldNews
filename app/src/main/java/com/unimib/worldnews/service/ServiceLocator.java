
package com.unimib.worldnews.service;

import android.app.Application;

import com.unimib.worldnews.database.ArticleRoomDatabase;
import com.unimib.worldnews.util.Constants;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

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

    public ArticleRoomDatabase getArticlesDB(Application application) {
        return ArticleRoomDatabase.getDatabase(application);
    }
}
