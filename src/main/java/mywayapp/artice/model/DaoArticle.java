package mywayapp.artice.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Classe DAO pour gérer les opérations CRUD sur les articles en mémoire
 */
public class DaoArticle {
    private static DaoArticle instance;
    private List<Article> articles;
    private AtomicLong idGenerator;

    // Constructeur privé pour le pattern Singleton
    private DaoArticle() {
        this.articles = new ArrayList<>();
        this.idGenerator = new AtomicLong(1);
        // Ajouter quelques articles de test
        initTestData();
    }

    // Méthode pour obtenir l'instance unique (Singleton)
    public static synchronized DaoArticle getInstance() {
        if (instance == null) {
            instance = new DaoArticle();
        }
        return instance;
    }

    // Initialiser quelques données de test
    private void initTestData() {
        addArticle(new Article("ART001", "Ordinateur portable", 899.99));
        addArticle(new Article("ART002", "Souris sans fil", 29.99));
        addArticle(new Article("ART003", "Clavier mécanique", 79.99));
    }

    // CREATE - Ajouter un article
    public Article addArticle(Article article) {
        if (article != null) {
            articles.add(article);
            return article;
        }
        return null;
    }

    // READ - Récupérer tous les articles
    public List<Article> getAllArticles() {
        return new ArrayList<>(articles);
    }

    // READ - Récupérer un article par son code
    public Article getArticleByCode(String code) {
        if (code != null) {
            for (Article article : articles) {
                if (code.equals(article.getCode())) {
                    return article;
                }
            }
        }
        return null;
    }

    // UPDATE - Mettre à jour un article
    public boolean updateArticle(Article updatedArticle) {
        if (updatedArticle != null && updatedArticle.getCode() != null) {
            for (int i = 0; i < articles.size(); i++) {
                if (updatedArticle.getCode().equals(articles.get(i).getCode())) {
                    articles.set(i, updatedArticle);
                    return true;
                }
            }
        }
        return false;
    }

    // DELETE - Supprimer un article par son code
    public boolean deleteArticle(String code) {
        if (code != null) {
            return articles.removeIf(article -> code.equals(article.getCode()));
        }
        return false;
    }

    // Vérifier si un code existe déjà
    public boolean codeExists(String code) {
        return getArticleByCode(code) != null;
    }

    // Obtenir le nombre d'articles
    public int getArticleCount() {
        return articles.size();
    }
}

