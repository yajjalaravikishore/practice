package com.pharmacy.controller;
 
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pharmacy.dto.ApiResponse;
import com.pharmacy.dto.ProductRequestDTO;
import com.pharmacy.dto.ProductResponseDTO;
import com.pharmacy.entity.Category;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.exception.UnauthorizedVendorException;
import com.pharmacy.service.ProductService;
 
@RestController
@RequestMapping("/api/products")
public class ProductController {
 
    @Autowired
    private ProductService productService;
 
    // POST http://localhost:8483/api/products/add
    // Body: { "vendorId": 1, "categoryId": 2, "productName": "Paracetamol", "price": 50.0 ... }
   

    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addProduct(@ModelAttribute ProductRequestDTO requestDTO) {
        ProductResponseDTO response = productService.addProduct(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ApiResponse<>("201", "Product added successfully", response));
    }
    // GET http://localhost:8483/api/products/all
    @GetMapping("/all")
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
 
    // GET http://localhost:8483/api/products/{productId}
    @GetMapping("/getByProductId")
    public ResponseEntity<ProductResponseDTO> getProductById(
    		@RequestParam Long productId) {
        return ResponseEntity.ok(productService.getProductById(productId));
    }
 
    // GET http://localhost:8483/api/products/vendor/{vendorId}
    @GetMapping("/getByvendor")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByVendor(
    		@RequestParam Long vendorId) {
        return ResponseEntity.ok(productService.getProductsByVendor(vendorId));
    }
 
    // GET http://localhost:8483/api/products/category/{categoryId}
    @GetMapping("/getBycategory")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByCategory(
    		@RequestParam Long categoryId) {
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId));
    }
 
    // PUT http://localhost:8483/api/products/update/{productId}
    @PutMapping(
            value = "/productUpdate",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProduct(
            @RequestParam Long productId,
            @ModelAttribute ProductRequestDTO requestDTO) {

        try {

            ProductResponseDTO response =
                    productService.updateProduct(productId, requestDTO);

            return ResponseEntity.ok(
                    new ApiResponse<>(
                            "200",
                            "Product updated successfully",
                            response));

            } catch (ResourceNotFoundException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(
                            "404",
                            e.getMessage(),
                            null));

            } catch (UnauthorizedVendorException e) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>(
                            "403",
                            e.getMessage(),
                            null));

            } catch (IllegalArgumentException e) {
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(
                            "400",
                            e.getMessage(),
                            null));

           } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.status(
                            HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(
                            "500",
                            e.getMessage(),
                            null));
        }
    }
 
    // DELETE http://localhost:8483/api/products/delete/{productId}?vendorId=1
    @DeleteMapping("/deleteproduct")
    public ResponseEntity<String> deleteProduct(
    		@RequestParam Long productId,
            @RequestParam Long vendorId) {
        productService.deleteProduct(productId, vendorId);
        return ResponseEntity.ok("Product deleted successfully.");
    }
    @GetMapping("/getCategoryByName")
    public ResponseEntity<?>getCategoryByName(@RequestParam String categoryName){

    	        try {

    	            Category category =
    	            		productService.getCategoryWithProducts(categoryName);

    	            ApiResponse<Category> response =
    	                    new ApiResponse<>(
    	                            "true",
    	                            "Category fetched successfully",
    	                            category
    	                    );

    	            return ResponseEntity.ok(response);

    	        } catch (Exception e) {

    	            ApiResponse<?> response =
    	                    new ApiResponse<>(
    	                            "false",
    	                            "Data not found",
    	                            null
    	                    );

    	            return ResponseEntity
    	                    .status(HttpStatus.BAD_REQUEST)
    	                    .body(response);
    	        }
    	    }
    }
    
