package com.zeytinova.cart;

import com.zeytinova.cart.dto.CartResponse;
import com.zeytinova.product.Product;
import com.zeytinova.product.ProductService;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sepet işlemleri. Her metot yalnızca verilen kullanıcının sepetine dokunur (sahiplik kullanıcı id'siyle sağlanır). */
@Service
@Transactional
public class CartService {

    private final CartItemRepository cartItems;
    private final ProductService productService;
    private final Clock clock;

    CartService(CartItemRepository cartItems, ProductService productService, Clock clock) {
        this.cartItems = cartItems;
        this.productService = productService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(UUID userId) {
        return CartResponse.from(toLines(cartItems.findAllByUserIdOrderByAddedAtAsc(userId)));
    }

    public CartResponse addItem(UUID userId, UUID productId, int quantity) {
        productService.requireById(productId);
        cartItems.addOrIncrease(UUID.randomUUID(), userId, productId, quantity, clock.instant(),
                CartItem.MAX_QUANTITY);
        return getCart(userId);
    }

    public CartResponse setQuantity(UUID userId, UUID productId, int quantity) {
        if (cartItems.updateQuantity(userId, productId, quantity) == 0) {
            throw new CartItemNotFoundException();
        }
        return getCart(userId);
    }

    /** Olmayan satırı silmek hata değildir (idempotent). */
    public CartResponse removeItem(UUID userId, UUID productId) {
        cartItems.deleteItem(userId, productId);
        return getCart(userId);
    }

    /**
     * Sipariş için sepeti kilitleyerek okur ve boşaltır. Çağıran işlem hata alırsa
     * aynı transaction içinde olduğundan sepet geri yüklenir.
     */
    public List<CartLine> takeForCheckout(UUID userId) {
        List<CartLine> lines = toLines(cartItems.findAllForUpdate(userId));
        cartItems.deleteAllByUser(userId);
        return lines;
    }

    private List<CartLine> toLines(List<CartItem> items) {
        Map<UUID, Product> products = productService
                .findAllByIds(items.stream().map(CartItem::getProductId).toList())
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        return items.stream()
                .map(item -> new CartLine(products.get(item.getProductId()), item.getQuantity()))
                .toList();
    }
}
