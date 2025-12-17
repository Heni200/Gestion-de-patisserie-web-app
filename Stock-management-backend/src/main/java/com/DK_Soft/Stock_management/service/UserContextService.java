package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.constants.StockConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service pour gérer le contexte utilisateur
 */
@Service
@Slf4j
public class UserContextService {
    
    /**
     * Récupérer le nom de l'utilisateur connecté
     * @return Le nom de l'utilisateur ou SYSTEM_USER si non authentifié
     */
    public String getCurrentUsername() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication != null && authentication.isAuthenticated() 
                    && !"anonymousUser".equals(authentication.getPrincipal())) {
                String username = authentication.getName();
                log.debug("Utilisateur connecté: {}", username);
                return username;
            }
        } catch (Exception e) {
            log.warn("Impossible de récupérer l'utilisateur connecté: {}", e.getMessage());
        }
        
        log.debug("Aucun utilisateur connecté, utilisation de SYSTEM_USER");
        return StockConstants.SYSTEM_USER;
    }
}

