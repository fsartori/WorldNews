package com.unimib.worldnews.ui.home.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.unimib.worldnews.R;
import com.unimib.worldnews.adapter.ArticleRecyclerAdapter;
import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.model.Result;
import com.unimib.worldnews.repository.ArticleRepository;
import com.unimib.worldnews.ui.home.viewmodel.ArticleViewModel;
import com.unimib.worldnews.ui.home.viewmodel.ArticleViewModelFactory;
import com.unimib.worldnews.util.ServiceLocator;

import java.util.ArrayList;
import java.util.List;
//Esercitazione 9
import androidx.navigation.fragment.NavHostFragment;
import com.unimib.worldnews.util.Constants;

/*
 * Esercitazione 9:
 * Il Fragment non implementa più ResponseCallback.
 *
 * Condivide il ViewModel con PreferenceNewsFragment
 * e osserva lo stato dei preferiti attraverso LiveData.
 *
 * Il database Room rappresenta la Single Source of Truth.
 */

public class FavoriteNewsFragment extends Fragment {

    private ArticleViewModel articleViewModel;

    private RecyclerView recyclerView;
    private ArticleRecyclerAdapter adapter;

    private List<Article> articleList;

    public FavoriteNewsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // Recupera il Repository attraverso ServiceLocator
        ArticleRepository articleRepository =
                ServiceLocator.getInstance().getArticlesRepository(
                        requireActivity().getApplication(),
                        getResources().getBoolean(R.bool.debug_mode));

        // Recupera il ViewModel condiviso con PreferenceNewsFragment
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
                R.layout.fragment_favorite_news,
                container, false);

        recyclerView = view.findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(view.getContext()));

        /*adapter = new ArticleRecyclerAdapter(
                R.layout.card_article,
                articleList,
                false);*/
        //Esercitazione 9: nuova istanzazione dell'adapter
        adapter = new ArticleRecyclerAdapter(
                R.layout.card_article,
                articleList,
                false,
                new ArticleRecyclerAdapter.OnItemClickListener() {
                    //Esercitazione 9: metodo implementato.
                    @Override
                    public void onArticleItemClick(Article article) {

                        // Esercitazione 9 - Passaggio dell'articolo selezionato
                        Bundle bundle = new Bundle();

                        bundle.putParcelable(
                                Constants.BUNDLE_KEY_CURRENT_ARTICLE,
                                article);

                        NavHostFragment.findNavController(
                                        FavoriteNewsFragment.this)
                                .navigate(
                                        R.id.action_favoriteNewsFragment_to_articleVisualizeFragment,
                                        bundle);
                    }
                    //Esercitazione 9: rimozione dello stato di Favorite direttamente dal Fragmet favorite, precendetemente vuoto, tramite il bottomSheet
                    @Override
                    public void onFavoriteButtonPressed(int position) {

                        Article article = articleList.get(position);

                        article.setLiked(false);

                        articleViewModel.removeFromFavorite(article);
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

        // Osserva lo stato degli articoli preferiti
        articleViewModel.getFavoriteArticlesLiveData()
                .observe(getViewLifecycleOwner(), result -> {

                    if (result == null) {
                        return;
                    }

                    if (result.isSuccess()) {

                        List<Article> favoriteArticles =
                                ((Result.Success) result)
                                        .getData()
                                        .getArticles();

                        articleList.clear();
                        articleList.addAll(favoriteArticles);

                        adapter.notifyDataSetChanged();

                    } else {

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

    @Override
    public void onDestroyView() {

        recyclerView.setAdapter(null);

        super.onDestroyView();

        recyclerView = null;
        adapter = null;
    }
}