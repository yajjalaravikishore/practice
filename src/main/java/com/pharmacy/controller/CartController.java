package com.pharmacy.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pharmacy.dto.ApiResponse;
import com.pharmacy.dto.CartItemDTO;
import com.pharmacy.dto.CartResponseDTO;
import com.pharmacy.repository.CartRepository;
import com.pharmacy.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;
    
    @Autowired
    private CartRepository cartRepository;

    // ── POST /api/cart  → Add item ────────────────────────────────────────────
    @PostMapping("/addCart")
    public ResponseEntity<ApiResponse<CartResponseDTO>> addToCart(
            @RequestBody CartItemDTO dto) {
        CartResponseDTO response = cartService.addToCart(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ApiResponse<>("201", "Item added to cart", response));
    }

    // ── GET /api/cart/{patientId}  → Full cart + breakdown ───────────────────
    @GetMapping("/getpatient")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCartByPatient(
    		@RequestParam Long patientId) {

        return ResponseEntity.ok(
                new ApiResponse<>("200", "Cart fetched successfully",
                        cartService.getCartByPatient(patientId))
        );
    }
    @GetMapping("/getByCart")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getByCart(
    		@RequestParam Long cartId) {

        return ResponseEntity.ok(
                new ApiResponse<>("200", "Cart fetched successfully",
                        cartService.getCart(cartId))
        );
    }

    // ── PUT /api/cart/{cartId}/quantity?qty=2  → Update qty ──────────────────
    @PutMapping("/Updatecartquantity")
    public ResponseEntity<ApiResponse<CartResponseDTO>> updateQuantity(
    		@RequestParam Long cartId,
            @RequestParam int qty) {
        return ResponseEntity.ok(
            new ApiResponse<>("200", "Quantity updated",
                cartService.updateQuantity(cartId, qty)));
    }

    // ── DELETE /api/cart/{cartId}  → Remove single item ──────────────────────
    @DeleteMapping("/RemoveCart")
    public ResponseEntity<ApiResponse<Void>> removeItem(
    		@RequestParam Long cartId) {
        cartService.removeItem(cartId);
        return ResponseEntity.ok(
            new ApiResponse<>("200", "Item removed from cart", null));
    }

    // ── DELETE /api/cart/clear/{patientId}  → Clear entire cart ──────────────
    @DeleteMapping("/RemoveCartIdAndpatientId")
    public ResponseEntity<ApiResponse<Void>> removeCart(
    		@RequestParam Long cartId,
            @RequestParam Long patientId) {

        cartService.removeCart(cartId, patientId);

        return ResponseEntity.ok(
                new ApiResponse<>("200", "Cart removed successfully", null)
        );
    }
    
    @GetMapping("/review-products")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReviewProducts(
    		@RequestParam Long patientId) {

        return ResponseEntity.ok(
                new ApiResponse<>("200", "Reviewable products fetched",
                		cartService.getReviewableProducts(patientId))
        );
    }
}