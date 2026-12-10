
package com.unimib.worldnews.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
//import android.widget.CompoundButton; inutilizzato in Esercitazione 9
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.unimib.worldnews.R;
//import com.unimib.worldnews.database.ArticleRoomDatabase; da questo momento l'adatper non dovrà più conoscere Room
import com.unimib.worldnews.model.Article;

import java.util.List;
//Esercitazione 8: caricamento immagini con Glide
import android.widget.ImageView;
import com.bumptech.glide.Glide;
//Esercitazione 8: visualizzazione tempo effettivamente trascorso dalla pubblicazione dell'articolo
import com.unimib.worldnews.util.DateTimeUtil;

import android.content.Intent;
import android.widget.Button;
import com.google.android.material.bottomsheet.BottomSheetDialog;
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
    // Esercitazione 9 - Interfaccia per notificare al Fragment gli eventi generati dall'utente
    public interface OnItemClickListener {

        void onArticleItemClick(Article article);

        void onFavoriteButtonPressed(int position);
    }
    private int layout;
    private List<Article> articleList;
    private boolean heartVisible;

    private final OnItemClickListener onItemClickListener;

    public static class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView textViewTitle;
        private final TextView textViewAuthor;
        private final CheckBox favoriteCheckbox;
        //Esercitazione 8
        private final ImageView imageView;
        private final TextView textViewTime;
        private final Button menuButton; //Esercitazione 9

        public ViewHolder(View view) {
            super(view);

            textViewTitle = view.findViewById(R.id.textViewTitle);
            textViewAuthor = view.findViewById(R.id.textViewAuthor);
            favoriteCheckbox = view.findViewById(R.id.favoriteButton);
            imageView = view.findViewById(R.id.imageView); //Esercitazione 8
            textViewTime = view.findViewById(R.id.textViewTime); //Esercitazione 8
            menuButton = view.findViewById(R.id.buttonMenu); //Esercitazione 9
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
        public Button getMenuButton() {
            return menuButton; //Esercitazione 9
        }
    }

    /*public ArticleRecyclerAdapter(int layout,
                                  List<Article> articleList,
                                  boolean heartVisible) {
        this.layout = layout;
        this.articleList = articleList;
        this.heartVisible = heartVisible;
    }*/
   //Esercitazione 9: nuovo costruttore
    public ArticleRecyclerAdapter(
            int layout,
            List<Article> articleList,
            boolean heartVisible,
            OnItemClickListener onItemClickListener) {

        this.layout = layout;
        this.articleList = articleList;
        this.heartVisible = heartVisible;

        // Esercitazione 9 - Registrazione del listener
        this.onItemClickListener = onItemClickListener;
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
        Glide.with(viewHolder.itemView)
                .load(articleList.get(position).getUrlToImage())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .centerCrop()
                .into(viewHolder.getImageView());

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

        // Esercitazione 9 - Visualizzazione dello stato del preferito ricevuto attraverso LiveData

        viewHolder.getFavoriteCheckbox()
                .setOnCheckedChangeListener(null);

        viewHolder.getFavoriteCheckbox()
                .setOnClickListener(null);

        viewHolder.getFavoriteCheckbox()
                .setChecked(articleList.get(position).getLiked());

// Notifica al Fragment la pressione del cuore
        viewHolder.getFavoriteCheckbox().setOnClickListener(v -> {

            int currentPosition = viewHolder.getAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION) {

                onItemClickListener.onFavoriteButtonPressed(
                        currentPosition);
            }
        });

// Notifica al Fragment la selezione dell'articolo
        viewHolder.itemView.setOnClickListener(v -> {

            int currentPosition = viewHolder.getAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION) {

                onItemClickListener.onArticleItemClick(
                        articleList.get(currentPosition));
            }
        });

        viewHolder.getFavoriteCheckbox().setVisibility(
                heartVisible ? View.VISIBLE : View.INVISIBLE);

        // Esercitazione 9 - Apertura del BottomSheet
        viewHolder.getMenuButton().setOnClickListener(v -> {

            int currentPosition = viewHolder.getAdapterPosition();

            if (currentPosition == RecyclerView.NO_POSITION) {
                return;
            }

            Article article = articleList.get(currentPosition);

            BottomSheetDialog bottomSheetDialog =
                    new BottomSheetDialog(v.getContext());

            View bottomSheetView = LayoutInflater
                    .from(v.getContext())
                    .inflate(R.layout.bottom_sheet_card_article, null);

            bottomSheetDialog.setContentView(bottomSheetView);

            Button shareButton =
                    bottomSheetView.findViewById(R.id.shareButton);

            Button deleteFavoritesButton =
                    bottomSheetView.findViewById(R.id.deleteFavoritesButton);

            // Condivisione attraverso un Intent implicito
            shareButton.setOnClickListener(shareView -> {

                Intent intent = new Intent(Intent.ACTION_SEND);

                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT, article.getUrl());

                shareView.getContext().startActivity(
                        Intent.createChooser(intent, null));

                bottomSheetDialog.dismiss();
            });

            // Mostra la rimozione soltanto per gli articoli preferiti
            deleteFavoritesButton.setVisibility(
                    article.getLiked() ? View.VISIBLE : View.GONE);
            //Apertura del Bottom Sheet
            deleteFavoritesButton.setOnClickListener(deleteView -> {

                int clickedPosition = viewHolder.getAdapterPosition();

                if (clickedPosition != RecyclerView.NO_POSITION
                        && articleList.get(clickedPosition).getLiked()) {

                    onItemClickListener.onFavoriteButtonPressed(
                            clickedPosition);
                }

                bottomSheetDialog.dismiss();
            });

            bottomSheetDialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return articleList.size();
    }

}
