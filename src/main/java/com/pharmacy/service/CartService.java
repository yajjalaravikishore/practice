package com.pharmacy.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pharmacy.dto.CartItemDTO;
import com.pharmacy.dto.CartResponseDTO;
import com.pharmacy.entity.Cart;
import com.pharmacy.entity.Patient;
import com.pharmacy.entity.Product;
import com.pharmacy.exception.InvalidReviewException;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.repository.CartRepository;
import com.pharmacy.repository.PatientRepository;
import com.pharmacy.repository.ProductRepository;

@Service
public class CartService {

    // Fixed fee constants (match your UI)
    private static final double HANDLING_FEE        = 4.0;
    private static final double PLATFORM_FEE        = 6.0;
    private static final double SUBSIDISED_DELIVERY = 20.0;

    @Autowired private CartRepository    cartRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private PatientRepository patientRepository;

 // ── POST: Add to Cart ────────────────────────────────────────────────────
    @Transactional
    public CartResponseDTO addToCart(CartItemDTO dto) {

        if (dto.getProductId() == null || dto.getPatientId() == null) {
            throw new InvalidReviewException("productId and patientId are required");
        }
        if (dto.getQuantity() < 1) {
            throw new InvalidReviewException("Quantity must be at least 1");
        }

        Product product = productRepository.findById(dto.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Product not found with id: " + dto.getProductId()));

        // ── Stock string check ───────────────────────────────────────────────
        if ("OUT_OF_STOCK".equalsIgnoreCase(product.getStock())) {
            throw new InvalidReviewException(
                "Product '" + product.getProductName() + "' is out of stock");
        }

        // ── Unit availability check ──────────────────────────────────────────
        if (product.getUnit() <= 0) {
            throw new InvalidReviewException(
                "Product '" + product.getProductName() + "' is out of stock (0 units left)");
        }
        if (dto.getQuantity() > product.getUnit()) {
            throw new InvalidReviewException(
                "Only " + product.getUnit() + " unit(s) available for '"
                + product.getProductName() + "'");
        }

        Patient patient = patientRepository.findById(dto.getPatientId())
            .orElseThrow(() -> new ResourceNotFoundException(
                "Patient not found with id: " + dto.getPatientId()));

        // ── Merge if same product already in cart ────────────────────────────
        Cart cart = cartRepository
            .findByPatient_IdAndProduct_ProductId(dto.getPatientId(), dto.getProductId())
            .orElse(new Cart());

        boolean isNew = cart.getCartId() == null;
        int previousQty = isNew ? 0 : cart.getQuantity();
        int newQty = previousQty + dto.getQuantity();

        // ── Re-check total qty against available units ───────────────────────
        if (newQty > product.getUnit() + previousQty) {
            int canAdd = product.getUnit();
            throw new InvalidReviewException(
                "Cannot add " + dto.getQuantity() + " more. Only "
                + canAdd + " unit(s) available for '" + product.getProductName() + "'");
        }

        // ── Deduct units from Product ────────────────────────────────────────
        product.setUnit(product.getUnit() - dto.getQuantity());

        // ── Auto mark OUT_OF_STOCK if units reach 0 ──────────────────────────
        if (product.getUnit() == 0) {
            product.setStock("OUT_OF_STOCK");
        }
        productRepository.save(product);

        // ── Save cart ────────────────────────────────────────────────────────
        cart.setPatient(patient);
        cart.setProduct(product);
        cart.setQuantity(newQty);
        cart.setPrice(product.getPrice());
        cart.setOldPriceAtAdded(product.getProductOldPrice());
        cart.setDiscountPercent(product.getDiscountPercent());
        cart.setAddedAt(isNew ? LocalDateTime.now() : cart.getAddedAt());

        return mapToResponse(cartRepository.save(cart));
    }
    public Map<String, Object> getCartByPatient(Long patientId) {

        List<Cart> carts = cartRepository.findByPatient_Id(patientId);

        if (carts.isEmpty()) {
            throw new ResourceNotFoundException("No cart found for patient: " + patientId);
        }

        Map<String, Object> res = new LinkedHashMap<>();

        res.put("patientId", patientId);
        res.put("cartCount", carts.size());

        List<Map<String, Object>> cartList = new ArrayList<>();

        for (Cart cart : carts) {

            Map<String, Object> cartMap = new LinkedHashMap<>();

            // ── Cart fields ──
            cartMap.put("cartId", cart.getCartId());
            cartMap.put("quantity", cart.getQuantity());
            cartMap.put("price", cart.getPrice());
            cartMap.put("oldPriceAtAdded", cart.getOldPriceAtAdded());
            cartMap.put("discountPercent", cart.getDiscountPercent());
            cartMap.put("addedAt", cart.getAddedAt());

            // ── Patient ──
            Map<String, Object> patientMap = new LinkedHashMap<>();
            patientMap.put("id", cart.getPatient().getId());
            patientMap.put("firstName", cart.getPatient().getFirstName());
            patientMap.put("lastName", cart.getPatient().getLastName());
            patientMap.put("emailAddress", cart.getPatient().getEmailAddress());

            cartMap.put("patient", patientMap);

            // ── Product ──
            Map<String, Object> productMap = new LinkedHashMap<>();
            productMap.put("productId", cart.getProduct().getProductId());
            productMap.put("productName", cart.getProduct().getProductName());
            productMap.put("price", cart.getProduct().getPrice());
            productMap.put("productOldPrice", cart.getProduct().getProductOldPrice());
            productMap.put("discountPercent", cart.getProduct().getDiscountPercent());

            // ── Category inside Product ──
            Map<String, Object> categoryMap = new LinkedHashMap<>();
            categoryMap.put("categoryId", cart.getProduct().getCategory().getCategoryId());
            categoryMap.put("categoryName", cart.getProduct().getCategory().getCategoryName());

            productMap.put("category", categoryMap);

            cartMap.put("product", productMap);

            cartList.add(cartMap);
        }

        res.put("cartItems", cartList);

        return res;
    }
    public Map<String, Object> getCart(Long cartId) {

        Optional<Cart> carts = cartRepository.findById(cartId);

        if (carts.isEmpty()) {
            throw new ResourceNotFoundException("No cart found : " + cartId);
        }

        Map<String, Object> res = new LinkedHashMap<>();

        //res.put("patientId", patientId);
       // res.put("cartCount", carts.size());

        List<Map<String, Object>> cartList = new ArrayList<>();

       // for (Cart cart : carts.get()) {
        
        Cart cart=carts.get();

            Map<String, Object> cartMap = new LinkedHashMap<>();

            // ── Cart fields ──
            cartMap.put("cartId", cart.getCartId());
            cartMap.put("quantity", cart.getQuantity());
            cartMap.put("price", cart.getPrice());
            cartMap.put("oldPriceAtAdded", cart.getOldPriceAtAdded());
            cartMap.put("discountPercent", cart.getDiscountPercent());
            cartMap.put("addedAt", cart.getAddedAt());

            // ── Patient ──
            Map<String, Object> patientMap = new LinkedHashMap<>();
            patientMap.put("id", cart.getPatient().getId());
            patientMap.put("firstName", cart.getPatient().getFirstName());
            patientMap.put("lastName", cart.getPatient().getLastName());
            patientMap.put("emailAddress", cart.getPatient().getEmailAddress());

            cartMap.put("patient", patientMap);

            // ── Product ──
            Map<String, Object> productMap = new LinkedHashMap<>();
            productMap.put("productId", cart.getProduct().getProductId());
            productMap.put("productName", cart.getProduct().getProductName());
            productMap.put("price", cart.getProduct().getPrice());
            productMap.put("productOldPrice", cart.getProduct().getProductOldPrice());
            productMap.put("discountPercent", cart.getProduct().getDiscountPercent());

            // ── Category inside Product ──
            Map<String, Object> categoryMap = new LinkedHashMap<>();
            categoryMap.put("categoryId", cart.getProduct().getCategory().getCategoryId());
            categoryMap.put("categoryName", cart.getProduct().getCategory().getCategoryName());

            productMap.put("category", categoryMap);

            cartMap.put("product", productMap);

            cartList.add(cartMap);
        

        res.put("cartItems", cartList);

        return res;
    }
   

    // ── PUT: Update Quantity by CartId ────────────────────────────────────────
    @Transactional
    public CartResponseDTO updateQuantity(Long cartId, int newQuantity) {
        if (newQuantity < 1) {
            throw new InvalidReviewException("Quantity must be at least 1");
        }

        Cart cart = cartRepository.findById(cartId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Cart item not found with id: " + cartId));

        Product product = cart.getProduct();
        int oldQty = cart.getQuantity();
        int diff   = newQuantity - oldQty;

        if (diff > 0 && diff > product.getUnit()) {
            throw new InvalidReviewException(
                "Only " + product.getUnit() + " more unit(s) available for '"
                + product.getProductName() + "'");
        }

        product.setUnit(product.getUnit() - diff);
        if (product.getUnit() == 0) {
            product.setStock("OUT_OF_STOCK");
        } else if ("OUT_OF_STOCK".equalsIgnoreCase(product.getStock())) {
            product.setStock("inStock");
        }
        productRepository.save(product);

        cart.setQuantity(newQuantity);
        return mapToResponse(cartRepository.save(cart));
    }


    // ── DELETE: Single Item from Cart ─────────────────────────────────────────
    public void removeItem(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Cart item not found with id: " + cartId));
        cartRepository.delete(cart);
    }

    // ── DELETE: Clear Entire Cart for Patient ─────────────────────────────────
    public void removeCart(Long cartId, Long patientId) {

        Cart cart = cartRepository.findByCartIdAndPatient_Id(cartId, patientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found for this patient"));

        cartRepository.delete(cart);
    }

    // ── Mapper ────────────────────────────────────────────────────────────────
    private CartResponseDTO mapToResponse(Cart c) {
        CartResponseDTO dto = new CartResponseDTO();
        dto.setCartId(c.getCartId());
        dto.setPatientId(c.getPatient().getId());
        dto.setProductId(c.getProduct().getProductId());
        dto.setProductName(c.getProduct().getProductName());
        dto.setPicture1Url(c.getProduct().getPicture1Url());
        dto.setMrp(c.getOldPriceAtAdded());
        dto.setPrice(c.getPrice());
        dto.setDiscountPercent(c.getDiscountPercent());
        dto.setQuantity(c.getQuantity());
        dto.setLineTotal(c.getPrice() * c.getQuantity());
        dto.setCartTotal(c.getPrice() * c.getQuantity());
        dto.setLineSaving((c.getOldPriceAtAdded() - c.getPrice()) * c.getQuantity());
        dto.setAddedAt(c.getAddedAt());
        return dto;
    }
    
    public Map<String, Object> getReviewableProducts(Long patientId) {

        List<Cart> carts = cartRepository.findByPatient_Id(patientId);

        if (carts.isEmpty()) {
            throw new ResourceNotFoundException("No cart products found for patient");
        }

        Map<String, Object> response = new LinkedHashMap<>();

        Map<String, List<Map<String, Object>>> categoryMap = new LinkedHashMap<>();

        for (Cart cart : carts) {

            Product product = cart.getProduct();
            String categoryName = product.getCategory().getCategoryName();

            Map<String, Object> productMap = new LinkedHashMap<>();
            productMap.put("productId", product.getProductId());
            productMap.put("productName", product.getProductName());
            productMap.put("price", product.getPrice());
            productMap.put("quantityInCart", cart.getQuantity());

            categoryMap
                .computeIfAbsent(categoryName, k -> new ArrayList<>())
                .add(productMap);
        }

        response.put("patientId", patientId);
        response.put("categories", categoryMap);

        return response;
    }
}