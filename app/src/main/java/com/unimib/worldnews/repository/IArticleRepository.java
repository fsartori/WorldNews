//definisce il contratto di accesso ai dati, indipendentemente dalla sorgente

package com.unimib.worldnews.repository;

import com.unimib.worldnews.model.Article;

public interface IArticleRepository {
/*
country: codice del Paese selezionato.
page: numero della pagina richiesta, previsto per la paginazione.
lastUpdate: istante dell'ultimo aggiornamento, utile per la gestione della cache.
 */
    void fetchArticles(String country, int page, long lastUpdate); //Recupera gli articoli.

    void updateArticles(Article article); //Aggiorna un articolo, ad esempio il suo stato di preferito.

    void getFavoriteArticles(); //Recupera gli articoli preferiti.

    void deleteFavoriteArticles(); //Elimina gli articoli preferiti
}
