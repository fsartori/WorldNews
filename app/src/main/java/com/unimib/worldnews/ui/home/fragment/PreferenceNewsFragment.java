
package com.unimib.worldnews.ui.home.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.unimib.worldnews.R;
import com.unimib.worldnews.adapter.ArticleRecyclerAdapter;
import com.unimib.worldnews.database.ArticleRoomDatabase;
import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.model.ArticleAPIResponse;
import com.unimib.worldnews.util.Constants;
import com.unimib.worldnews.util.JSONParserUtils;

import java.io.IOException;
import java.util.List;
// Esercitazione 8: import
import com.unimib.worldnews.repository.IArticleRepository;
import com.unimib.worldnews.repository.ArticleAPIRepository;
import com.unimib.worldnews.repository.ArticleMockRepository;
import com.unimib.worldnews.util.ResponseCallback;
import com.unimib.worldnews.util.SharedPreferencesUtils;
import android.os.Handler;
import android.os.Looper;
import com.google.android.material.snackbar.Snackbar;
import androidx.annotation.NonNull;
import com.facebook.shimmer.ShimmerFrameLayout;

/*
 * Esercitazione 8:
 * Il Fragment delega al Repository il recupero e la
 * memorizzazione degli articoli.
 *
 * Il Repository può utilizzare un file JSON locale
 * (Mock Repository) oppure un servizio REST (API Repository).
 *
 * Il Fragment riceve i risultati attraverso una callback
 * e visualizza gli articoli mediante la RecyclerView.
 */
//public class PreferenceNewsFragment extends Fragment {
//Esercitazione 8: implementiamo l'interfaccia ResponseCallback
public class PreferenceNewsFragment extends Fragment implements ResponseCallback{

    public static final String TAG =
            PreferenceNewsFragment.class.getName();
    // Esercitazione 8 - Riferimento al Repository
    private IArticleRepository articleRepository;

    // Componenti per la visualizzazione degli articoli
    private RecyclerView recyclerView;
    private ArticleRecyclerAdapter adapter;
    private ShimmerFrameLayout shimmerFrameLayout; //Esercitazione 8

    // Gestione delle preferenze e della cache
    private SharedPreferencesUtils sharedPreferencesUtils;

    // Esercitazione 8 - Parametri per il recupero delle notizie
    private String country; // counry selezionata;
    private long lastUpdate; //timestamp ultimo update

    public PreferenceNewsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Esercitazione 8 - Accesso alle preferenze persistenti
        sharedPreferencesUtils =
                new SharedPreferencesUtils(requireContext());

        // Recupero del Paese selezionato dall'utente
        country = sharedPreferencesUtils.readStringData(
                Constants.SHARED_PREFERENCES_FILENAME,
                Constants.SHARED_PREFERENCES_COUNTRY_OF_INTEREST);

        // Recupero del timestamp dell'ultimo aggiornamento
        lastUpdate = sharedPreferencesUtils.readLongData(
                Constants.SHARED_PREFERENCES_FILENAME,
                Constants.SHARED_PREFERENCES_LAST_UPDATE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        recyclerView = null;
        adapter = null;
        shimmerFrameLayout = null;
    }


    // Esercitazione 8 - Selezione dell'implementazione
    // del Repository in base alla configurazione dell'app
    private void initializeRepository(ResponseCallback responseCallback) {

        if (getResources().getBoolean(R.bool.debug_mode)) {

            articleRepository = new ArticleMockRepository(
                    requireActivity().getApplication(),
                    responseCallback);

        } else {

            articleRepository = new ArticleAPIRepository(
                    requireActivity().getApplication(),
                    responseCallback);
        }
    }

    /*@Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_preference_news,
                container, false);
    */
        /* RecyclerView recyclerView =
                view.findViewById(R.id.recyclerView);
        */
    /*
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(view.getContext())); //Definisce la disposizione lineare verticale degli articoli.

        DividerItemDecoration dividerItemDecoration =
                new DividerItemDecoration(
                        recyclerView.getContext(),
                        DividerItemDecoration.VERTICAL); //Permette di inserire un separatore grafico tra gli elementi della RecyclerView senza modificare il layout delle singole card.

        recyclerView.addItemDecoration(dividerItemDecoration);

        JSONParserUtils jsonParserUtils =
                new JSONParserUtils(getContext());

        try {
            ArticleRoomDatabase database =
                    ArticleRoomDatabase.getDatabase(getContext()); //introduciamo la variabile database per evitare di ripetere la chiamata a getDatabase().

            // Esercitazione 7: caricamento del JSON soltanto
            // se il database è vuoto, per evitare duplicazioni
            // e preservare gli articoli preferiti.
            if (database.newsDao().getAll().isEmpty()) {  //introduciamo il controllo isEmpty() per leggere il JSON e inserire gli articoli soltanto quando il database è vuoto.

                ArticleAPIResponse response =
                        jsonParserUtils.parseJSONFileWithGSon(
                                Constants.SAMPLE_JSON_FILENAME);

                database.newsDao().insertAll(response.getArticles());
            }

            List<Article> articleList =
                    database.newsDao().getAll();
     */
/*
Istanziazione dell'adapter: I tre parametri corrispondono esattamente a quelli del costruttore che abbiamo implementato
durante l'implementazione di ArticleRecyclerAdapter.java
Parametro	            Significato
R.layout.card_article	Layout della singola notizia.
articleList	            Lista degli articoli recuperati dal database.
true	                Il cuore dei preferiti deve essere visibile.
 */
            /*ArticleRecyclerAdapter adapter =
                    new ArticleRecyclerAdapter(
                            R.layout.card_article,
                            articleList, true);
            */
    /*        adapter = new ArticleRecyclerAdapter(
                    R.layout.card_article,
                    articleList, true);

            recyclerView.setAdapter(adapter);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return view;
    }*/


    @Override
     /*
    Esercitazione 8: nuova implementazione di onCreateView
     */
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_preference_news,
                container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        shimmerFrameLayout =
                view.findViewById(R.id.shimmerViewContainer);

        // Definisce la disposizione lineare verticale degli articoli
        recyclerView.setLayoutManager(
                new LinearLayoutManager(view.getContext()));

        // Inserisce un separatore grafico tra gli elementi
        DividerItemDecoration dividerItemDecoration =
                new DividerItemDecoration(
                        recyclerView.getContext(),
                        DividerItemDecoration.VERTICAL);

        recyclerView.addItemDecoration(dividerItemDecoration);

        return view;
    }

    // Avvio dell'animazione di caricamento
    private void showLoading() {
        recyclerView.setVisibility(View.GONE);
        shimmerFrameLayout.setVisibility(View.VISIBLE);
        shimmerFrameLayout.startShimmer();
    }

    // Arresto dell'animazione di caricamento
    private void hideLoading() {
        shimmerFrameLayout.stopShimmer();
        shimmerFrameLayout.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }


    // Esercitazione 8 - Ricezione degli articoli dal Repository
    /*
    Looper.getMainLooper()	Individua il Looper del thread principale.
    Handler	Permette di accodare operazioni sul thread associato.
    post()	Accoda il codice da eseguire.
    Espressione lambda	Definisce il Runnable da eseguire.
    getView() != null	Verifica che la View del Fragment esista ancora.
     */

    // Esercitazione 8 - Inizializzazione del Repository e richiesta degli articoli
    @Override
    public void onViewCreated(@NonNull View view,
                              Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        initializeRepository(this);

        showLoading(); //aggiunta Shimmer

        articleRepository.fetchArticles(country, 1, lastUpdate);
    }

    @Override
    public void onSuccess(List<Article> articlesList, long lastUpdate) {

        new Handler(Looper.getMainLooper()).post(() -> {

            // Verifica che la View del Fragment esista ancora
            if (getView() == null) {
                return;
            }

            // Aggiornamento del timestamp
            this.lastUpdate = lastUpdate;

            sharedPreferencesUtils.writeLongData(
                    Constants.SHARED_PREFERENCES_FILENAME,
                    Constants.SHARED_PREFERENCES_LAST_UPDATE,
                    lastUpdate);

            // Aggiornamento della RecyclerView
            adapter = new ArticleRecyclerAdapter(
                    R.layout.card_article,
                    articlesList,
                    true);

            recyclerView.setAdapter(adapter);
            hideLoading();
        });
    }


    // Esercitazione 8 - Gestione degli errori del Repository
    @Override
    public void onFailure(String errorMessage) {

        new Handler(Looper.getMainLooper()).post(() -> {

            if (getView() != null) {
                hideLoading();
                Snackbar.make(
                        getView(),
                        errorMessage,
                        Snackbar.LENGTH_LONG
                ).show();
            }
        });
    }


}
