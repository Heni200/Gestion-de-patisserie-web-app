package com.DK_Soft.Stock_management.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.*;

public enum BusinessErrorCodes {

    NO_CODE(0, NOT_IMPLEMENTED, "Aucun code"),
    INCORRECT_CURRENT_PASSWORD(300, BAD_REQUEST, "Le mot de passe actuel est incorrect"),
    NEW_PASSWORD_DOES_NOT_MATCH(301, BAD_REQUEST, "Le nouveau mot de passe ne correspond pas"),
    ACCOUNT_LOCKED(302, FORBIDDEN, "Le compte utilisateur est verrouillé"),
    ACCOUNT_DISABLED(303, FORBIDDEN, "Le compte utilisateur est désactivé"),
    BAD_CREDENTIALS(304, FORBIDDEN, "L'email et/ou le mot de passe est incorrect"),
    
    // Stock related errors
    INSUFFICIENT_STOCK(400, BAD_REQUEST, "Stock insuffisant"),
    STOCK_NOT_FOUND(401, NOT_FOUND, "Stock non trouvé"),
    
    // Entity not found errors
    SUPPLIER_NOT_FOUND(500, NOT_FOUND, "Fournisseur non trouvé"),
    CUSTOMER_NOT_FOUND(501, NOT_FOUND, "Client non trouvé"),
    PRODUCT_NOT_FOUND(502, NOT_FOUND, "Produit non trouvé"),
    RAW_MATERIAL_NOT_FOUND(503, NOT_FOUND, "Matière première non trouvée"),
    CATEGORY_NOT_FOUND(504, NOT_FOUND, "Catégorie non trouvée"),
    PURCHASE_NOT_FOUND(505, NOT_FOUND, "Achat non trouvé"),
    SALE_NOT_FOUND(506, NOT_FOUND, "Vente non trouvée"),
    
    // Duplicate errors
    SUPPLIER_EMAIL_EXISTS(600, CONFLICT, "Un fournisseur avec cet email existe déjà"),
    CUSTOMER_EMAIL_EXISTS(601, CONFLICT, "Un client avec cet email existe déjà"),
    PRODUCT_NAME_EXISTS(602, CONFLICT, "Un produit avec ce nom existe déjà"),
    RAW_MATERIAL_NAME_EXISTS(603, CONFLICT, "Une matière première avec ce nom existe déjà"),
    CATEGORY_NAME_EXISTS(604, CONFLICT, "Une catégorie avec ce nom existe déjà");

    @Getter
    private final int code;
    @Getter
    private final String description;
    @Getter
    private final HttpStatus httpStatus;

    BusinessErrorCodes(int code, HttpStatus status, String description) {
        this.code = code;
        this.description = description;
        this.httpStatus = status;
    }
}
