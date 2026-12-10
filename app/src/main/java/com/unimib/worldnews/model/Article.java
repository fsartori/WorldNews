package com.unimib.worldnews.model;

import java.util.List;
import java.util.Objects;
import androidx.room.Embedded;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.unimib.worldnews.util.Constants;

//Esercoitazione 9
import android.os.Parcel;
import android.os.Parcelable;
import androidx.room.Ignore; //permetterà a Room di ignorare il nuovo costruttore usato da Parcelable

/* Questa classe è particolarmente interessante, perché svolge una duplice funzione:
- Rappresenta un articolo deserializzato dal file JSON mediante Gson.
- Rappresenta un'entità persistente del database SQLite gestito da Room.
In particolare:
@Entity:Indica che la classe corrisponde a una tabella del database.
@PrimaryKey(autoGenerate = true): Definisce una chiave primaria il cui valore viene generato automaticamente.
@Embedded(prefix = "source_"): Incorpora gli attributi di un altro oggetto nelle colonne della stessa tabella.
Due attributi aggiuntivi rispetto al JSON
- uid: identificatore interno utilizzato per la persistenza nel database.
- liked: informazione relativa alle preferenze dell'utente, inizialmente false.
E' un buon esempio di come il modello dei dati di un'applicazione possa arricchire le informazioni ricevute da un servizio esterno.

Inoltre, Room rappresenta il valore booleano liked in SQLite mediante un intero (0 oppure 1).
 */
@Entity
//public class Article {
public class Article implements Parcelable { //Esercitazione 9

    @PrimaryKey(autoGenerate = true)
    private long uid;

    @Embedded(prefix = "source_")
    private ArticleSource source;

    private String author;
    private String title;
    private String description;
    private String url;
    private String urlToImage;
    private String publishedAt;
    private String content;
    private boolean liked;

    public Article() {}
    // Esercitazione 9 - Ricostruzione dell'articolo dal Parcel
    @Ignore
    protected Article(Parcel in) {

        uid = in.readLong();

        source = in.readParcelable(
                ArticleSource.class.getClassLoader());

        author = in.readString();
        title = in.readString();
        description = in.readString();
        url = in.readString();
        urlToImage = in.readString();
        publishedAt = in.readString();
        content = in.readString();

        liked = in.readByte() != 0;
    }

    public ArticleSource getSource() {
        return source;
    }

    public void setSource(ArticleSource source) {
        this.source = source;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUrlToImage() {
        return urlToImage;
    }

    public void setUrlToImage(String urlToImage) {
        this.urlToImage = urlToImage;
    }

    public String getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(String publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getUid() {
        return uid;
    }

    public void setUid(long uid) {
        this.uid = uid;
    }

    public boolean getLiked() {
        return liked;
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
    }


    // Esercitazione 8 - Uguaglianza tra articoli
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Article article = (Article) o;

        return Objects.equals(author, article.author)
                && Objects.equals(title, article.title)
                && Objects.equals(source, article.source)
                && Objects.equals(description, article.description)
                && Objects.equals(url, article.url)
                && Objects.equals(urlToImage, article.urlToImage)
                && Objects.equals(publishedAt, article.publishedAt)
                && Objects.equals(content, article.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(author, title, source, description,
                url, urlToImage, publishedAt, content);
    }


    // Esercitazione 8 - Rimozione degli articoli non disponibili
    public static void filterArticles(List<Article> articleList) {
        for (int i = 0; i < articleList.size(); i++) {
            if (articleList.get(i).getTitle()
                    .equals(Constants.REMOVED_ARTICLE_TITLE)) {
                articleList.remove(i);
                i--; //Quando eliminiamo un elemento da una lista, gli elementi successivi vengono spostati di una posizione.
                     // Senza decrementare l'indice, rischieremmo di saltare un elemento.
            }
        }
    }

    /*
    // Esercitazione 8 - Versione semplificata con remove e gestione automatica dei titoli null
    public static void filterArticles(List<Article> articleList) {
        articleList.removeIf(article ->
                Constants.REMOVED_ARTICLE_TITLE.equals(article.getTitle()));
    }
    */

    // Esercitazione 9 - Scrittura degli attributi nel Parcel
    @Override
    public void writeToParcel(Parcel dest, int flags) {

        dest.writeLong(uid);

        dest.writeParcelable(source, flags);

        dest.writeString(author);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(url);
        dest.writeString(urlToImage);
        dest.writeString(publishedAt);
        dest.writeString(content);

        dest.writeByte((byte) (liked ? 1 : 0));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Esercitazione 9 - Ricostruzione degli oggetti Article
    public static final Parcelable.Creator<Article> CREATOR =
            new Parcelable.Creator<Article>() {

                @Override
                public Article createFromParcel(Parcel in) {
                    return new Article(in);
                }

                @Override
                public Article[] newArray(int size) {
                    return new Article[size];
                }
            };

}