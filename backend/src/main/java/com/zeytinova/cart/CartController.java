package com.zeytinova.cart;

import com.zeytinova.cart.dto.AddCartItemRequest;
import com.zeytinova.cart.dto.CartResponse;
import com.zeytinova.cart.dto.UpdateCartItemRequest;
import com.zeytinova.security.CurrentUserId;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cart")
class CartController {

    private final CartService cartService;

    CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    CartResponse get(@CurrentUserId UUID userId) {
        return cartService.getCart(userId);
    }

    /** Ürün sepette varsa adet artar (en fazla 99). */
    @PostMapping("/items")
    CartResponse add(@CurrentUserId UUID userId, @Valid @RequestBody AddCartItemRequest request) {
        return cartService.addItem(userId, request.productId(), request.quantity());
    }

    @PatchMapping("/items/{productId}")
    CartResponse updateQuantity(@CurrentUserId UUID userId, @PathVariable UUID productId,
                                @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.setQuantity(userId, productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    CartResponse remove(@CurrentUserId UUID userId, @PathVariable UUID productId) {
        return cartService.removeItem(userId, productId);
    }
}
