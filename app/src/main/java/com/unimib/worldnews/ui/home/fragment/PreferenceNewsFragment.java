package com.unimib.worldnews.ui.home.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.snackbar.Snackbar;
import com.unimib.worldnews.R;
import com.unimib.worldnews.adapter.ArticleRecyclerAdapter;
import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.model.Result;
import com.unimib.worldnews.repository.ArticleRepository;
import com.unimib.worldnews.ui.home.viewmodel.ArticleViewModel;
import com.unimib.worldnews.ui.home.viewmodel.ArticleViewModelFactory;
import com.unimib.worldnews.util.Constants;
import com.unimib.worldnews.util.ServiceLocator;
import com.unimib.worldnews.util.SharedPreferencesUtils;

import java.util.ArrayList;
import java.util.List;
//Esercitazione 9
import androidx.navigation.fragment.NavHostFragment;

/*
 * Esercitazione 9:
 * Il Fragment non implementa più ResponseCallback.
 * Osserva lo stato esposto dal ViewModel attraverso LiveData.
 *
 * Il database Room rappresenta la Single Source of Truth
 * per gli articoli visualizzati.
 */

public class PreferenceNewsFragment extends Fragment {

    public static final String TAG =
            PreferenceNewsFragment.class.getName();

    // Esercitazione 9 - ViewModel
    private ArticleViewModel articleViewModel;

    // Componenti dell'interfaccia utente
    private RecyclerView recyclerView;
    private ArticleRecyclerAdapter adapter;
    private ShimmerFrameLayout shimmerFrameLayout;

    // Lista utilizzata dall'Adapter
    private List<Article> articleList;

    // Parametri per il recupero delle notizie
    private String country;
    private long lastUpdate;

    public PreferenceNewsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        SharedPreferencesUtils sharedPreferencesUtils =
                new SharedPreferencesUtils(requireContext());

        // Recupera il Paese selezionato
        country = sharedPreferencesUtils.readStringData(
                Constants.SHARED_PREFERENCES_FILENAME,
                Constants.SHARED_PREFERENCES_COUNTRY_OF_INTEREST);

        // Recupera il timestamp dell'ultimo aggiornamento
        lastUpdate = sharedPreferencesUtils.readLongData(
                Constants.SHARED_PREFERENCES_FILENAME,
                Constants.SHARED_PREFERENCES_LAST_UPDATE);

        // Esercitazione 9 - Recupera il Repository
        ArticleRepository articleRepository =
                ServiceLocator.getInstance().getArticlesRepository(
                        requireActivity().getApplication(),
                        getResources().getBoolean(R.bool.debug_mode));

        // Esercitazione 9 - Recupera il ViewModel
        articleViewModel = new ViewModelProvider(
                requireActivity(),
                new ArticleViewModelFactory(articleRepository))
                .get(ArticleViewModel.class);

        articleList = new ArrayList<>();
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_preference_news,
                container, false);

        recyclerView = view.findViewById(R.id.recyclerView);

        shimmerFrameLayout =
                view.findViewById(R.id.shimmerViewContainer);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(view.getContext()));

        DividerItemDecoration dividerItemDecoration =
                new DividerItemDecoration(
                        recyclerView.getContext(),
                        DividerItemDecoration.VERTICAL);

        recyclerView.addItemDecoration(dividerItemDecoration);

        /*adapter = new ArticleRecyclerAdapter(
                R.layout.card_article,
                articleList,
                true);*/
        // Esercitazione 9 - Gestione degli eventi dell'Adapter
        adapter = new ArticleRecyclerAdapter(
                R.layout.card_article,
                articleList,
                true,
                new ArticleRecyclerAdapter.OnItemClickListener() {
                    //Esercitazione 9: metodo implementato
                    @Override
                    public void onArticleItemClick(Article article) {

                        // Esercitazione 9 - Passaggio dell'articolo selezionato
                        Bundle bundle = new Bundle();

                        bundle.putParcelable(
                                Constants.BUNDLE_KEY_CURRENT_ARTICLE,
                                article);

                        NavHostFragment.findNavController(
                                        PreferenceNewsFragment.this)
                                .navigate(
                                        R.id.action_preferenceNewsFragment_to_articleVisualizeFragment,
                                        bundle);
                    }

                    @Override
                    public void onFavoriteButtonPressed(int position) {

                        Article article = articleList.get(position);

                        article.setLiked(!article.getLiked());

                        articleViewModel.updateArticle(article);
                    }
                });

        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        showLoading();

        // Esercitazione 9 - Osservazione dei LiveData
        articleViewModel.getArticles(country, lastUpdate)
                .observe(getViewLifecycleOwner(), result -> {

                    if (result == null) {
                        return;
                    }

                    if (result.isSuccess()) {

                        List<Article> articles =
                                ((Result.Success) result)
                                        .getData()
                                        .getArticles();

                        articleList.clear();
                        articleList.addAll(articles);

                        adapter.notifyDataSetChanged();

                        hideLoading();

                    } else {

                        hideLoading();

                        String errorMessage =
                                ((Result.Error) result).getMessage();

                        Snackbar.make(
                                view,
                                errorMessage,
                                Snackbar.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // Avvio animazione di caricamento
    private void showLoading() {

        recyclerView.setVisibility(View.GONE);
        shimmerFrameLayout.setVisibility(View.VISIBLE);
        shimmerFrameLayout.startShimmer();
    }

    // Arresto animazione di caricamento
    private void hideLoading() {

        shimmerFrameLayout.stopShimmer();
        shimmerFrameLayout.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {

        shimmerFrameLayout.stopShimmer();
        recyclerView.setAdapter(null);

        super.onDestroyView();

        recyclerView = null;
        adapter = null;
        shimmerFrameLayout = null;
    }
}