package com.unimib.worldnews.ui.home.fragment;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.unimib.worldnews.R;
import com.unimib.worldnews.model.Article;
import com.unimib.worldnews.util.Constants;

public class ArticleVisualizeFragment extends Fragment {

    private static final String TAG =
            ArticleVisualizeFragment.class.getSimpleName();

    private Article currentArticle;

    public ArticleVisualizeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // Recupera l'articolo passato dal Fragment precedente
        if (getArguments() != null) {

            currentArticle = getArguments().getParcelable(
                    Constants.BUNDLE_KEY_CURRENT_ARTICLE);
        }
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_article_visualize,
                container, false);

        if (currentArticle != null) {

            // Visualizzazione del titolo
            ((TextView) view.findViewById(R.id.textViewTitle))
                    .setText(currentArticle.getTitle());

            // Visualizzazione del contenuto
            ((TextView) view.findViewById(R.id.textViewBody))
                    .setText(currentArticle.getContent());

            ImageView imageView =
                    view.findViewById(R.id.imageView);

            // Caricamento asincrono dell'immagine
            Glide.with(view)
                    .load(currentArticle.getUrlToImage())
                    .placeholder(new ColorDrawable(
                            requireContext().getColor(
                                    R.color.placeholder_gray)))
                    .into(imageView);

            // Aggiornamento del titolo della Toolbar
            AppCompatActivity activity =
                    (AppCompatActivity) requireActivity();

            if (activity.getSupportActionBar() != null) {

                activity.getSupportActionBar()
                        .setTitle(currentArticle.getTitle());
            }
        }

        return view;
    }
}