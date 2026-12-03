package com.unimib.worldnews.database;

import static com.unimib.worldnews.util.Constants.DATABASE_VERSION;

import android.content.Context;

import com.unimib.worldnews.util.Constants;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.unimib.worldnews.model.Article;
//Esercitazione 8: importazione Executor per gestione concorrenza
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Article.class},
        version = DATABASE_VERSION,
        exportSchema = true)
public abstract class ArticleRoomDatabase extends RoomDatabase {

    public abstract ArticleDAO newsDao();

    private static volatile ArticleRoomDatabase INSTANCE;

    // Esercitazione 8 - Gestione delle operazioni
// sul database mediante un pool di thread
    /*
    ExecutorService	Interfaccia per la gestione dell'esecuzione dei task.
    Executors	Classe di utilità per creare Executor.
    newFixedThreadPool()	Crea un pool con un numero fisso di thread.
    Runtime.getRuntime()	Restituisce l'oggetto Runtime della JVM.
    availableProcessors()	Restituisce il numero di processori disponibili alla JVM.
     */
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(
                    Runtime.getRuntime().availableProcessors());

    public static ArticleRoomDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (ArticleRoomDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    ArticleRoomDatabase.class,
                                    Constants.SAVED_ARTICLES_DATABASE)
                            .allowMainThreadQueries().build();
                }
            }
        }
        return INSTANCE;
    }
}