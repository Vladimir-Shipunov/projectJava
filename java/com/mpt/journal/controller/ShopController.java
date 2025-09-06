package com.mpt.journal.controller;

import com.mpt.journal.entity.CartItem;
import com.mpt.journal.entity.ProductEntity;
import com.mpt.journal.entity.UserEntity;
import com.mpt.journal.service.CartService;
import com.mpt.journal.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/shop")
public class ShopController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CartService cartService;

    @GetMapping
    public String shopPage(Model model) {
        model.addAttribute("products", productService.getAll());
        return "shop";
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        ProductEntity product = productService.getById(id);
        if (product == null) {
            return "redirect:/shop";
        }
        model.addAttribute("product", product);
        return "product-detail";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                          @RequestParam(defaultValue = "1") int quantity,
                          @AuthenticationPrincipal UserEntity user,
                          HttpServletRequest request) {
        
        ProductEntity product = productService.getById(productId);
        if (product != null) {
            if (user != null) {
                // Пользователь авторизован - добавляем в постоянную корзину
                cartService.addToCart(user, product, quantity);
            } else {
                // Пользователь не авторизован - добавляем в сессионную корзину
                addToSessionCart(request, product, quantity);
            }
        }
        return "redirect:/shop/cart";
    }

    @GetMapping("/cart")
    public String viewCart(@AuthenticationPrincipal UserEntity user,
                          HttpServletRequest request,
                          Model model) {
        
        List<CartItem> cartItems;
        double total = 0;

        if (user != null) {
            cartItems = cartService.getUserCart(user);
            total = cartService.getCartTotal(user);
        } else {
            cartItems = getSessionCart(request);
            total = calculateSessionCartTotal(cartItems);
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long productId,
                           @RequestParam int quantity,
                           @AuthenticationPrincipal UserEntity user,
                           HttpServletRequest request) {
        
        if (user != null) {
            cartService.updateCartItemQuantity(user, productId, quantity);
        } else {
            updateSessionCartItem(request, productId, quantity);
        }
        return "redirect:/shop/cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId,
                               @AuthenticationPrincipal UserEntity user,
                               HttpServletRequest request) {
        
        if (user != null) {
            cartService.removeFromCart(user, productId);
        } else {
            removeFromSessionCart(request, productId);
        }
        return "redirect:/shop/cart";
    }

    // Вспомогательные методы для сессионной корзины
    private void addToSessionCart(HttpServletRequest request, ProductEntity product, int quantity) {
        List<CartItem> sessionCart = getSessionCart(request);
        
        Optional<CartItem> existingItem = sessionCart.stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + quantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            sessionCart.add(newItem);
        }
        
        request.getSession().setAttribute("sessionCart", sessionCart);
    }

    @SuppressWarnings("unchecked")
    private List<CartItem> getSessionCart(HttpServletRequest request) {
        List<CartItem> sessionCart = (List<CartItem>) request.getSession().getAttribute("sessionCart");
        if (sessionCart == null) {
            sessionCart = new ArrayList<>();
            request.getSession().setAttribute("sessionCart", sessionCart);
        }
        return sessionCart;
    }

    private void updateSessionCartItem(HttpServletRequest request, Long productId, int quantity) {
        List<CartItem> sessionCart = getSessionCart(request);
        sessionCart.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .ifPresent(item -> {
                    if (quantity <= 0) {
                        sessionCart.remove(item);
                    } else {
                        item.setQuantity(quantity);
                    }
                });
        request.getSession().setAttribute("sessionCart", sessionCart);
    }

    private void removeFromSessionCart(HttpServletRequest request, Long productId) {
        List<CartItem> sessionCart = getSessionCart(request);
        sessionCart.removeIf(item -> item.getProduct().getId().equals(productId));
        request.getSession().setAttribute("sessionCart", sessionCart);
    }

    private double calculateSessionCartTotal(List<CartItem> cartItems) {
        return cartItems.stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
    }
}