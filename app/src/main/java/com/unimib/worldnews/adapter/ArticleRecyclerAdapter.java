
package com.unimib.worldnews.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.unimib.worldnews.R;
import com.unimib.worldnews.database.ArticleRoomDatabase;
import com.unimib.worldnews.model.Article;

import java.util.List;
//Esercitazione 8: caricamento immagini con Glide
import android.widget.ImageView;
import com.bumptech.glide.Glide;
//Esercitazione 8: visualizzazione tempo effettivamente trascorso dalla pubblicazione dell'articolo
import com.unimib.worldnews.util.DateTimeUtil;
/*
Il principio è simile a quello degli Adapter delle GridView che abbiamo utilizzato nell'esercitazione precedente,
ma con una gestione più strutturata del riutilizzo delle View.

Metodo	                Responsabilità
onCreateViewHolder()	Crea una nuova View a partire dal layout XML.
onBindViewHolder()	    Associa a una View i dati di uno specifico articolo.
getItemCount()	        Restituisce il numero complessivo degli articoli.

Una View viene creata quando necessario, ma può essere associata a diversi articoli nel corso della sua esistenza.
 */
public class ArticleRecyclerAdapter extends
        RecyclerView.Adapter<ArticleRecyclerAdapter.ViewHolder> {

    private int layout;
    private List<Article> articleList;
    private boolean heartVisible;

    public static class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView textViewTitle;
        private final TextView textViewAuthor;
        private final CheckBox favoriteCheckbox;
        //Esercitazione 8
        private final ImageView imageView;
        private final TextView textViewTime;

        public ViewHolder(View view) {
            super(view);

            textViewTitle = view.findViewById(R.id.textViewTitle);
            textViewAuthor = view.findViewById(R.id.textViewAuthor);
            favoriteCheckbox = view.findViewById(R.id.favoriteButton);
            imageView = view.findViewById(R.id.imageView); //Esercitazione 8
            textViewTime = view.findViewById(R.id.textViewTime); //Esercitazione 8
        }

        public TextView getTextViewTitle() {
            return textViewTitle;
        }

        public TextView getTextViewAuthor() {
            return textViewAuthor;
        }

        public CheckBox getFavoriteCheckbox() {
            return favoriteCheckbox;
        }
        public ImageView getImageView() {
            return imageView;
        }
        public TextView getTextViewTime() {
            return textViewTime;
        }
    }

    public ArticleRecyclerAdapter(int layout,
                                  List<Article> articleList,
                                  boolean heartVisible) {
        this.layout = layout;
        this.articleList = articleList;
        this.heartVisible = heartVisible;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup,
                                         int viewType) {

        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(layout, viewGroup, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder,
                                 final int position) {

        viewHolder.getTextViewTitle()
                .setText(articleList.get(position).getTitle());

        viewHolder.getTextViewAuthor()
                .setText(articleList.get(position).getAuthor());


// Esercitazione 8 - Caricamento asincrono delle immagini
        /*
        with()	Associa il caricamento al contesto della View.
        load()	Specifica l'URL dell'immagine.
        placeholder()	Immagine temporanea durante il caricamento.
         error()	Immagine alternativa in caso di errore.
         centerCrop()	Adatta l'immagine alle dimensioni della View.
         into()	Specifica la ImageView di destinazione.
         */
        /*Glide.with(viewHolder.itemView)
                .load(articleList.get(position).getUrlToImage())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .centerCrop()
                .into(viewHolder.getImageView());*/

        // Esercitazione 8 - Visualizzazione del tempo trascorso dalla pubblicazione dell'articolo
        viewHolder.getTextViewTime().setText(
                DateTimeUtil.getTimeAgo(
                        articleList.get(position).getPublishedAt()
                )
        );


        viewHolder.getFavoriteCheckbox()
                .setOnCheckedChangeListener(null);

        viewHolder.getFavoriteCheckbox()
                .setChecked(articleList.get(position).getLiked());

        viewHolder.getFavoriteCheckbox()
                .setOnCheckedChangeListener(
                        new CompoundButton.OnCheckedChangeListener() {

                            @Override
                            public void onCheckedChanged(
                                    CompoundButton compoundButton, boolean b) {

                                int currentPosition =
                                        viewHolder.getAdapterPosition(); //dalla versione 1.2.0 RecyclerView, metodo sostituito da getBindingAdapterPosition()

                                if (currentPosition == RecyclerView.NO_POSITION) {
                                    return;
                                }

                                Article currentArticle =
                                        articleList.get(currentPosition);

                                currentArticle.setLiked(b);

                                ArticleRoomDatabase.getDatabase(
                                                compoundButton.getContext())
                                        .newsDao().updateArticle(currentArticle);
                            }
                        });

        viewHolder.getFavoriteCheckbox().setVisibility(
                heartVisible ? View.VISIBLE : View.INVISIBLE);
    }

    @Override
    public int getItemCount() {
        return articleList.size();
    }

}
