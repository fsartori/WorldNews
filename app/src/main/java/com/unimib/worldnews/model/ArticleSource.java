package com.unimib.worldnews.model;
import java.util.Objects;
//Esercitazione 9
import android.os.Parcel;
import android.os.Parcelable;
import androidx.room.Ignore;
/* Questa classe rappresenta la fonte di una notizia. Nel file sample_api_response.json incontreremo oggetti con una struttura di questo tipo:
"source": {
    "id": "bbc-news",
    "name": "BBC News"
}
La classe ArticleSource è un POJO (Plain Old Java Object), esattamente come le classi Country e Category che abbiamo introdotto nell'Esercitazione 6.
La novità consiste nel fatto che gli oggetti potranno essere popolati automaticamente a partire dal JSON, anziché essere costruiti manualmente.
 */
//public class ArticleSource {
// Esercitazione 9 - Supporto al trasferimento tramite Bundle
public class ArticleSource implements Parcelable {
    private String id;
    private String name;

    public ArticleSource() {}
    // Esercitazione 9 - Ricostruzione della sorgente dal Parcel
    @Ignore
    protected ArticleSource(Parcel in) {
        id = in.readString();
        name = in.readString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Esercitazione 8 - Uguaglianza tra sorgenti
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ArticleSource that = (ArticleSource) o;

        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
    // Esercitazione 9 - Scrittura degli attributi nel Parcel
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Esercitazione 9 - Factory per la ricostruzione della sorgente
    public static final Parcelable.Creator<ArticleSource> CREATOR =
            new Parcelable.Creator<ArticleSource>() {

                @Override
                public ArticleSource createFromParcel(Parcel in) {
                    return new ArticleSource(in);
                }

                @Override
                public ArticleSource[] newArray(int size) {
                    return new ArticleSource[size];
                }
            };
}