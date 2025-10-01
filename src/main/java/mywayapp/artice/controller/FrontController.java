package mywayapp.artice.controller;

import mywayapp.artice.model.Article;
import mywayapp.artice.model.DaoArticle;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Front Controller central pour gérer toutes les actions CRUD des articles
 * Mappé sur /app/*
 */
@WebServlet(name = "FrontController", value = "/app/*")
public class FrontController extends HttpServlet {
    private DaoArticle daoArticle;

    @Override
    public void init() throws ServletException {
        super.init();
        daoArticle = DaoArticle.getInstance();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = getAction(request);
        
        switch (action) {
            case "list":
                handleList(request, response);
                break;
            case "new":
                handleNew(request, response);
                break;
            case "edit":
                handleEdit(request, response);
                break;
            case "delete":
                handleDelete(request, response);
                break;
            default:
                // Rediriger vers la liste par défaut
                response.sendRedirect(request.getContextPath() + "/app/list");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = getAction(request);
        
        switch (action) {
            case "create":
                handleCreate(request, response);
                break;
            case "update":
                handleUpdate(request, response);
                break;
            default:
                // Rediriger vers la liste par défaut
                response.sendRedirect(request.getContextPath() + "/app/list");
                break;
        }
    }

    /**
     * Extraire l'action de l'URL
     */
    private String getAction(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            return "list";
        }
        // Enlever le "/" du début
        return pathInfo.substring(1);
    }

    /**
     * Afficher la liste de tous les articles
     * GET /app/list
     */
    private void handleList(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        List<Article> articles = daoArticle.getAllArticles();
        request.setAttribute("articles", articles);
        request.getRequestDispatcher("/view/listeArticles.jsp").forward(request, response);
    }

    /**
     * Afficher le formulaire de création d'un nouvel article
     * GET /app/new
     */
    private void handleNew(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setAttribute("isEdit", false);
        request.getRequestDispatcher("/view/articleForm.jsp").forward(request, response);
    }

    /**
     * Afficher le formulaire d'édition d'un article existant
     * GET /app/edit?code=ART001
     */
    private void handleEdit(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String code = request.getParameter("code");
        
        if (code == null || code.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "Code d'article manquant");
            response.sendRedirect(request.getContextPath() + "/app/list");
            return;
        }
        
        Article article = daoArticle.getArticleByCode(code);
        
        if (article == null) {
            request.getSession().setAttribute("errorMessage", "Article non trouvé");
            response.sendRedirect(request.getContextPath() + "/app/list");
            return;
        }
        
        request.setAttribute("article", article);
        request.setAttribute("isEdit", true);
        request.getRequestDispatcher("/view/articleForm.jsp").forward(request, response);
    }

    /**
     * Supprimer un article
     * GET /app/delete?code=ART001
     */
    private void handleDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String code = request.getParameter("code");
        String message = "";
        String errorMessage = "";
        
        if (code == null || code.trim().isEmpty()) {
            errorMessage = "Code d'article manquant";
        } else {
            if (daoArticle.deleteArticle(code)) {
                message = "Article supprimé avec succès";
            } else {
                errorMessage = "Article non trouvé ou erreur lors de la suppression";
            }
        }
        
        if (!message.isEmpty()) {
            request.getSession().setAttribute("message", message);
        } else {
            request.getSession().setAttribute("errorMessage", errorMessage);
        }
        
        response.sendRedirect(request.getContextPath() + "/app/list");
    }

    /**
     * Créer un nouvel article
     * POST /app/create
     */
    private void handleCreate(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String code = request.getParameter("code");
        String designation = request.getParameter("designation");
        String prixStr = request.getParameter("prix");
        
        String message = "";
        String errorMessage = "";
        
        try {
            // Validation des données
            if (code == null || code.trim().isEmpty()) {
                errorMessage = "Le code est obligatoire";
            } else if (designation == null || designation.trim().isEmpty()) {
                errorMessage = "La désignation est obligatoire";
            } else if (prixStr == null || prixStr.trim().isEmpty()) {
                errorMessage = "Le prix est obligatoire";
            } else {
                // Vérifier si le code existe déjà
                if (daoArticle.codeExists(code)) {
                    errorMessage = "Un article avec ce code existe déjà";
                } else {
                    // Convertir le prix
                    double prix = Double.parseDouble(prixStr);
                    if (prix < 0) {
                        errorMessage = "Le prix doit être positif";
                    } else {
                        // Créer et ajouter l'article
                        Article article = new Article(code.trim(), designation.trim(), prix);
                        if (daoArticle.addArticle(article) != null) {
                            message = "Article ajouté avec succès";
                        } else {
                            errorMessage = "Erreur lors de l'ajout de l'article";
                        }
                    }
                }
            }
        } catch (NumberFormatException e) {
            errorMessage = "Le prix doit être un nombre valide";
        }
        
        if (!errorMessage.isEmpty()) {
            request.setAttribute("errorMessage", errorMessage);
            request.setAttribute("code", code);
            request.setAttribute("designation", designation);
            request.setAttribute("prix", prixStr);
            request.setAttribute("isEdit", false);
            request.getRequestDispatcher("/view/articleForm.jsp").forward(request, response);
        } else {
            request.getSession().setAttribute("message", message);
            response.sendRedirect(request.getContextPath() + "/app/list");
        }
    }

    /**
     * Mettre à jour un article existant
     * POST /app/update
     */
    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String code = request.getParameter("code");
        String designation = request.getParameter("designation");
        String prixStr = request.getParameter("prix");
        
        String message = "";
        String errorMessage = "";
        
        try {
            // Validation des données
            if (code == null || code.trim().isEmpty()) {
                errorMessage = "Le code est obligatoire";
            } else if (designation == null || designation.trim().isEmpty()) {
                errorMessage = "La désignation est obligatoire";
            } else if (prixStr == null || prixStr.trim().isEmpty()) {
                errorMessage = "Le prix est obligatoire";
            } else {
                // Convertir le prix
                double prix = Double.parseDouble(prixStr);
                if (prix < 0) {
                    errorMessage = "Le prix doit être positif";
                } else {
                    // Créer l'article modifié
                    Article updatedArticle = new Article(code.trim(), designation.trim(), prix);
                    
                    // Mettre à jour l'article
                    if (daoArticle.updateArticle(updatedArticle)) {
                        message = "Article modifié avec succès";
                    } else {
                        errorMessage = "Erreur lors de la modification de l'article";
                    }
                }
            }
        } catch (NumberFormatException e) {
            errorMessage = "Le prix doit être un nombre valide";
        }
        
        if (!errorMessage.isEmpty()) {
            request.setAttribute("errorMessage", errorMessage);
            request.setAttribute("article", new Article(code, designation, 
                prixStr != null && !prixStr.isEmpty() ? Double.parseDouble(prixStr) : 0));
            request.setAttribute("isEdit", true);
            request.getRequestDispatcher("/view/articleForm.jsp").forward(request, response);
        } else {
            request.getSession().setAttribute("message", message);
            response.sendRedirect(request.getContextPath() + "/app/list");
        }
    }
}
