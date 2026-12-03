//definisce il contratto per la gestione delle risposte asincrone

package com.unimib.worldnews.util;

import com.unimib.worldnews.model.Article;

import java.util.List;

public interface ResponseCallback {
/*
articlesList: la lista degli articoli recuperati.
lastUpdate: l'istante dell'ultimo aggiornamento, utile per la gestione della cache.
errorMessage: messaggio descrittivo dell'errore.
 */
    void onSuccess(List<Article> articlesList, long lastUpdate); //Comunica il completamento con successo dell'operazione.

    void onFailure(String errorMessage); //Comunica il verificarsi di un errore.
}
