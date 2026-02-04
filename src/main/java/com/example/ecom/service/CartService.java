package com.example.ecom.service;

import com.example.ecom.exceptions.APIException;
import com.example.ecom.exceptions.ResourceNotFoundException;
import com.example.ecom.payload.CartDTO;

import java.util.List;

/**
 * Interface de service pour la gestion des paniers d'achat.
 * Gère l'ajout, la mise à jour, la suppression d'articles et la réinitialisation des paniers pour les utilisateurs authentifiés.
 */
public interface CartService {

    /**
     * Ajoute un produit au panier de l'utilisateur actuel.
     *
     * @param productId l'ID du produit à ajouter
     * @param quantity  la quantité à ajouter (doit être > 0)
     * @return DTO du panier mis à jour
     * @throws APIException si le produit est déjà dans le panier, stock insuffisant ou quantité invalide
     */
    CartDTO addProductToCart(Long productId, Integer quantity);

    /**
     * Récupère tous les paniers du système (usage administrateur uniquement).
     *
     * @return liste de tous les paniers
     * @throws APIException si aucun panier n'existe
     */
    List<CartDTO> getAllCarts();

    /**
     * Récupère le panier d'un utilisateur spécifique par e-mail et ID de panier.
     *
     * @param emailId l'e-mail de l'utilisateur
     * @param cartId  l'ID du panier
     * @return DTO du panier
     * @throws ResourceNotFoundException si le panier n'est pas trouvé
     */
    CartDTO getCart(String emailId, Long cartId);

    /**
     * Met à jour la quantité d'un produit dans le panier de l'utilisateur actuel.
     * Prend en charge l'augmentation (+) et la diminution (-) via la valeur delta.
     *
     * @param productId ID du produit à mettre à jour
     * @param delta     changement de quantité (positif = augmentation, négatif = diminution)
     * @return DTO du panier mis à jour
     * @throws APIException si le produit n'est pas dans le panier, delta invalide ou stock insuffisant
     */
    CartDTO updateProductQuantityInCart(Long productId, Integer delta);

    /**
     * Supprime un produit du panier spécifié.
     *
     * @param cartId    ID du panier
     * @param productId ID du produit à supprimer
     * @return DTO du panier mis à jour après suppression
     * @throws ResourceNotFoundException si le panier ou le produit n'est pas trouvé dans le panier
     */
    CartDTO deleteProductFromCart(Long cartId, Long productId);

    /**
     * Vide tous les articles du panier spécifié (définit totalPrice à 0).
     *
     * @param cartId ID du panier à vider
     * @throws ResourceNotFoundException si le panier n'est pas trouvé
     */
    void clearCart(Long cartId);

    /**
     * Met à jour le prix et la remise du produit dans tous les paniers où il apparaît.
     * Appelé lorsqu'un produit est modifié (ex: changement de prix/remise).
     *
     * @param cartId    ID du panier contenant le produit
     * @param productId ID du produit mis à jour
     */
    void updateProductInCarts(Long cartId, Long productId);
}