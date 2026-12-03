/*
Questa classe ci servirà per trasformare la data di pubblicazione restituita da News API in un'informazione più leggibile per l'utente.

Ad esempio, anziché visualizzare una data nel formato ISO 8601:
2026-12-02T15:30:00Z
potremo visualizzare il tempo trascorso dalla pubblicazione.
 */

package com.unimib.worldnews.util;

import android.text.format.DateUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateTimeUtil {

    // Esercitazione 8 - Calcolo del tempo trascorso
    // dalla pubblicazione di un articolo
    public static String getTimeAgo(String publishedAt) {

        if (publishedAt == null) {
            return "";
        }
//Interpretazione della stringa contenente la data
        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);

        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC")); //Gestione del fuso orario UTC
        dateFormat.setLenient(false);

        try {
            Date date = dateFormat.parse(publishedAt); //Rappresentazione dell'istante di pubblicazione

            if (date != null) {
                return DateUtils.getRelativeTimeSpanString(
                        date.getTime(),
                        System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS // Generazione di una descrizione temporale relativa
                ).toString();
            }

        } catch (ParseException e) { //Gestione delle date non interpretabiliok

            return publishedAt;
        }

        return publishedAt;
    }
}
