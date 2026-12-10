package com.unimib.worldnews.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.unimib.worldnews.model.Article;

import java.util.List;
/*
Il design pattern DAO permette di separare la logica applicativa dalla logica di accesso ai dati.
Annotazione	  Funzione
@Dao	      Identifica l'interfaccia di accesso ai dati.
@Query	      Permette di specificare direttamente un'istruzione SQL.
@Insert	      Inserisce una o più entità.
@Update	      Aggiorna un'entità esistente.
@Delete    	  Elimina un'entità esistente.

Room verifica anche la validità delle query SQL in fase di compilazione.
Attraverso l'interfaccia, dichiariamo che cosa vogliamo fare, senza specificare come implementarlo.
Durante la compilazione, l'annotation processor di Room genera automaticamente una classe che implementa l'interfaccia ArticleDAO.
A questo serve la dipendenza inserita precedentemente nel file Gradle: annotationProcessor("androidx.room:room-compiler:${roomVersion}")
 */
@Dao
public interface ArticleDAO {

    /*@Query("SELECT * FROM Article")
    List<Article> getAll();
    */

    // Esercitazione 9 - Recupero degli articoli
// dal più recente al meno recente
    @Query("SELECT * FROM Article ORDER BY publishedAt DESC")
    List<Article> getAll();

    // Esercitazione 9 - Recupero di un articolo
// attraverso la sua chiave primaria
    @Query("SELECT * FROM Article WHERE uid = :id")
    Article getArticle(long id);

    @Query("SELECT * FROM Article WHERE liked = 1")
    List<Article> getLiked();

    @Insert(onConflict = OnConflictStrategy.REPLACE) // in caso di conflitto durante l'inserimento di una notizia, Room usa la strategia di sostituzione SQLite
    void insert(Article... articles); //i ... indicano un numero variabile di parametri (varargs). Il metodo insert potrà essere invocato in vari modi

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Article> articles);

    // Esercitazione 8 - Inserimento con restituzione
// delle chiavi primarie degli articoli
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertNewsList(List<Article> newsList); //restituisce la lista degli identificatori delle righe inserite. Room genera automaticamente la chiave primaria quando inseriamo un nuovo articolo con uid non assegnato.


    /*
    @Update
    void updateArticle(Article article);
    */

    // Esercitazione 9 - Restituisce il numero di record effettivamente aggiornati
    @Update
    int updateArticle(Article article);

    // Esercitazione 9 - Aggiornamento multiplo
// con restituzione del numero di record aggiornati
    @Update
    int updateListFavoriteArticles(List<Article> articles);

    @Delete
    void delete(Article user);

    @Query("DELETE from Article WHERE liked = 0")
    void deleteCached();

    @Query("DELETE from Article")
    void deleteAll();

    // Esercitazione 8 - Aggiornamento multiplo degli articoli
    @Update
    void updateArticles(List<Article> articles);

    // Esercitazione 8 - Rimozione massiva dei preferiti
    @Query("UPDATE Article SET liked = 0 WHERE liked = 1")
    void clearFavorites();
}