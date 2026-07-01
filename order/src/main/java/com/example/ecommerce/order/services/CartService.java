package com.example.ecommerce.order.services;


import com.example.ecommerce.order.clents.ProductServiceClient;
import com.example.ecommerce.order.clents.UserServiceClient;
import com.example.ecommerce.order.dtos.CartItemRequest;
import com.example.ecommerce.order.dtos.ProductResponse;
import com.example.ecommerce.order.dtos.UserResponse;
import com.example.ecommerce.order.model.CartItem;
import com.example.ecommerce.order.repositories.CartItemRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final ProductServiceClient productServiceClient;
    private final UserServiceClient userServiceClient;
    int attempt = 0;

//        @CircuitBreaker(name = "productService", fallbackMethod = "addToCartFallBack")
//    @Retry(name = "retryBreaker", fallbackMethod = "addToCartFallBack")
//    public boolean addToCart(String userId, CartItemRequest request) {
//        System.out.println("ATTEMPT COUNT: " + ++attempt);
//        // Look for product
//        ProductResponse productResponse = productServiceClient.getProductDetails(request.getProductId());
//        if (productResponse == null || productResponse.getStockQuantity() < request.getQuantity())
//            return false;
//
//        UserResponse userResponse = userServiceClient.getUserDetails(userId);
//        if (userResponse == null)
//            return false;
//
//        CartItem existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());
//        if (existingCartItem != null) {
//            // Update the quantity
//            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
//            existingCartItem.setPrice(BigDecimal.valueOf(1000.00));
//            cartItemRepository.save(existingCartItem);
//        } else {
//            // Create new cart item
//            CartItem cartItem = new CartItem();
//            cartItem.setUserId(userId);
//            cartItem.setProductId(request.getProductId());
//            cartItem.setQuantity(request.getQuantity());
//            cartItem.setPrice(BigDecimal.valueOf(1000.00));
//            cartItemRepository.save(cartItem);
//        }
//        return true;
//    }


    public boolean addToCart(String userId, CartItemRequest request) {

        // Fetch product details from Product Service
        ProductResponse productResponse = productServiceClient.getProductDetails(request.getProductId());

        // Validate product availability and stock
        if (productResponse == null || productResponse.getStockQuantity() < request.getQuantity()) {
            return false;
        }

        // Fetch user details from User Service
        UserResponse userResponse = userServiceClient.getUserDetails(userId);

        // Validate user existence
        if (userResponse.getId() == null) {
            return false;
        }

        // Check if the product already exists in the user's cart
        CartItem existingCartItem =
                cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());

        if (existingCartItem != null) {

            // Update the quantity of the existing cart item
            existingCartItem.setQuantity(
                    existingCartItem.getQuantity() + request.getQuantity()
            );

            // Update price (replace with actual product price if available)
            existingCartItem.setPrice(BigDecimal.valueOf(1000.00));

            cartItemRepository.save(existingCartItem);

        } else {

            // Create a new cart item
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());

            // Set price (replace with actual product price if available)
            cartItem.setPrice(BigDecimal.valueOf(1000.00));

            cartItemRepository.save(cartItem);
        }

        return true;
    }


    public boolean addToCartFallBack(String userId,
                                     CartItemRequest request,
                                     Exception exception) {
        exception.printStackTrace();
        return false;
    }

    public boolean deleteItemFromCart(String userId, String productId) {
        CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);

        if (cartItem != null){
            cartItemRepository.delete(cartItem);
            return true;
        }
        return false;
    }

    public List<CartItem> getCart(String userId) {
        return cartItemRepository.findByUserId(userId);
    }

    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}