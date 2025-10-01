<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${isEdit ? 'Modifier' : 'Nouvel'} Article</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 20px;
            background-color: #f5f5f5;
        }
        .container {
            max-width: 600px;
            margin: 0 auto;
            background: white;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        h1 {
            color: #333;
            text-align: center;
            margin-bottom: 30px;
        }
        .form-group {
            margin-bottom: 20px;
        }
        label {
            display: block;
            margin-bottom: 5px;
            font-weight: bold;
            color: #555;
        }
        input[type="text"], input[type="number"] {
            width: 100%;
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 4px;
            font-size: 16px;
            box-sizing: border-box;
        }
        input[type="text"]:focus, input[type="number"]:focus {
            outline: none;
            border-color: #007bff;
            box-shadow: 0 0 0 2px rgba(0,123,255,0.25);
        }
        .btn {
            display: inline-block;
            padding: 12px 24px;
            margin: 5px;
            text-decoration: none;
            border-radius: 4px;
            font-weight: bold;
            border: none;
            cursor: pointer;
            font-size: 16px;
            transition: background-color 0.3s;
        }
        .btn-primary {
            background-color: #007bff;
            color: white;
        }
        .btn-primary:hover {
            background-color: #0056b3;
        }
        .btn-secondary {
            background-color: #6c757d;
            color: white;
        }
        .btn-secondary:hover {
            background-color: #545b62;
        }
        .alert {
            padding: 15px;
            margin-bottom: 20px;
            border-radius: 4px;
        }
        .alert-danger {
            background-color: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
        }
        .form-actions {
            text-align: center;
            margin-top: 30px;
        }
        .required {
            color: #dc3545;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>${isEdit ? 'Modifier l\'Article' : 'Nouvel Article'}</h1>
        
        <!-- Message d'erreur -->
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger">
                ${errorMessage}
            </div>
        </c:if>
        
        <form action="${pageContext.request.contextPath}/app/${isEdit ? 'update' : 'create'}" method="post">
            <div class="form-group">
                <label for="code">Code <span class="required">*</span></label>
                <input type="text" 
                       id="code" 
                       name="code" 
                       value="${article != null ? article.code : param.code}" 
                       required
                       ${isEdit ? 'readonly' : ''}
                       placeholder="Ex: ART001">
                <c:if test="${isEdit}">
                    <small style="color: #6c757d;">Le code ne peut pas être modifié</small>
                </c:if>
            </div>
            
            <div class="form-group">
                <label for="designation">Désignation <span class="required">*</span></label>
                <input type="text" 
                       id="designation" 
                       name="designation" 
                       value="${article != null ? article.designation : param.designation}" 
                       required
                       placeholder="Ex: Ordinateur portable">
            </div>
            
            <div class="form-group">
                <label for="prix">Prix (€) <span class="required">*</span></label>
                <input type="number" 
                       id="prix" 
                       name="prix" 
                       value="${article != null ? article.prix : param.prix}" 
                       required
                       min="0"
                       step="0.01"
                       placeholder="Ex: 899.99">
            </div>
            
            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    ${isEdit ? '💾 Modifier' : '➕ Créer'}
                </button>
                <a href="${pageContext.request.contextPath}/app/list" class="btn btn-secondary">
                    ❌ Annuler
                </a>
            </div>
        </form>
    </div>
</body>
</html>
