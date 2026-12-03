
package com.unimib.worldnews.ui.home.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.snackbar.Snackbar;
import com.unimib.worldnews.R;
import com.unimib.worldnews.adapter.ArticleRecyclerAdapter;
import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.repository.IArticleRepository;
import com.unimib.worldnews.repository.ArticleAPIRepository;
import com.unimib.worldnews.repository.ArticleMockRepository;
import com.unimib.worldnews.util.ResponseCallback;

import java.util.List;

/*
 * Esercitazione 8:
 * Rispetto a PreferenceNewsFragment, questo Fragment
 * non deve gestire il Paese selezionato, la cache
 * o il recupero delle notizie da News API.
 *
 * Delega al Repository il recupero degli articoli
 * per cui l'attributo liked vale true.
 *
 * Riutilizziamo l'Adapter, il ViewHolder
 * e il layout card_article.xml.
 */
public class FavoriteNewsFragment extends Fragment
        implements ResponseCallback {

    private IArticleRepository articleRepository;
    private RecyclerView recyclerView;
    private ArticleRecyclerAdapter adapter;

    public FavoriteNewsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    // Selezione dinamica del Repository
    private void initializeRepository() {

        if (getResources().getBoolean(R.bool.debug_mode)) {

            articleRepository = new ArticleMockRepository(
                    requireActivity().getApplication(),
                    this);

        } else {

            articleRepository = new ArticleAPIRepository(
                    requireActivity().getApplication(),
                    this);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_favorite_news,
                container, false);

        recyclerView = view.findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(view.getContext()));

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        initializeRepository();

        // Recupero asincrono degli articoli preferiti
        articleRepository.getFavoriteArticles();
    }

    // Ricezione degli articoli dal Repository
    @Override
    public void onSuccess(List<Article> articlesList,
                          long lastUpdate) {

        new Handler(Looper.getMainLooper()).post(() -> {

            if (getView() == null || recyclerView == null) {
                return;
            }

            adapter = new ArticleRecyclerAdapter(
                    R.layout.card_article,
                    articlesList,
                    false);

            // false: nasconde il cuore nella schermata
            // dei preferiti, come nell'Esercitazione 7.

            recyclerView.setAdapter(adapter);
        });
    }

    // Gestione degli eventuali errori
    @Override
    public void onFailure(String errorMessage) {

        new Handler(Looper.getMainLooper()).post(() -> {

            if (getView() != null) {
                Snackbar.make(
                        getView(),
                        errorMessage,
                        Snackbar.LENGTH_LONG
                ).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        recyclerView = null;
        adapter = null;
    }
}
