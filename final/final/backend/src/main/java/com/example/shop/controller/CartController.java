package com.example.shop.controller;

import com.example.shop.model.Cart;
import com.example.shop.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<List<Cart>> getCartItems(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(cartService.getCartItems(username));
    }

    @PostMapping("/add")
    public ResponseEntity<Cart> addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int quantity,
            Authentication authentication) {
        String username = authentication.getName();
        try {
            Cart cartItem = cartService.addToCart(username, productId, quantity);
            return ResponseEntity.ok(cartItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/update")
    public ResponseEntity<Cart> updateQuantity(
            @RequestParam Long productId,
            @RequestParam int quantity,
            Authentication authentication) {
        String username = authentication.getName();
        try {
            Cart cartItem = cartService.updateQuantity(username, productId, quantity);
            return ResponseEntity.ok(cartItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/remove")
    public ResponseEntity<?> removeItem(
            @RequestParam Long productId,
            Authentication authentication) {
        String username = authentication.getName();
        try {
            cartService.removeItem(username, productId);
            return ResponseEntity.ok().body("Item removed from cart");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(Authentication authentication) {
        String username = authentication.getName();
        try {
            cartService.clearCart(username);
            return ResponseEntity.ok().body("Cart cleared successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

}
