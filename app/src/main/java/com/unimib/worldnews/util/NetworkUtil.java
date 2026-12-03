//Questa classe di utilità ci permetterà di verificare la disponibilità della connessione di rete prima di effettuare una richiesta al servizio REST.
/*
Abbiamo già introdotto nel Manifest, al passaggio 5, il permesso necessario:
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
 */

package com.unimib.worldnews.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

public class NetworkUtil {

    // Esercitazione 8 - Verifica della connessione di rete
    public static boolean isNetworkAvailable(Context context) {

        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(
                        Context.CONNECTIVITY_SERVICE);

        if (connectivityManager == null) {
            return false;
        }

        Network network = connectivityManager.getActiveNetwork();

        if (network == null) {
            return false;
        }

        NetworkCapabilities capabilities =
                connectivityManager.getNetworkCapabilities(network);

        return capabilities != null
                && capabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET) //la rete è configurata per accedere a Internet.
                && capabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_VALIDATED);  //Android ha verificato l'effettiva connettività a Internet.
                                                                //non garantisce comunque che News API sia raggiungibile: rimane
                                                                // quindi necessaria la gestione delle callback di errore di Retrofit.
    }
}
