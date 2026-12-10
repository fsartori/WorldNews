package com.unimib.worldnews.model;

public abstract class Result {

    private Result() {}

    // Verifica se l'operazione è andata a buon fine
    public boolean isSuccess() {
        return this instanceof Success;
    }

    // Rappresenta l'esito positivo di un'operazione
    // con un Web Service o con il database locale
    public static final class Success extends Result {

        private final ArticleAPIResponse articleAPIResponse;

        public Success(ArticleAPIResponse articleAPIResponse) {
            this.articleAPIResponse = articleAPIResponse;
        }

        public ArticleAPIResponse getData() {
            return articleAPIResponse;
        }
    }

    // Rappresenta un errore verificatosi durante
    // l'interazione con una sorgente di dati
    public static final class Error extends Result {

        private final String message;

        public Error(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}