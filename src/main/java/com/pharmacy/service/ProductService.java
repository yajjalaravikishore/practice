package com.pharmacy.service;
 
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pharmacy.Enum.VendorStatus;
import com.pharmacy.dto.ProductRequestDTO;
import com.pharmacy.dto.ProductResponseDTO;
import com.pharmacy.entity.Category;
import com.pharmacy.entity.Product;
import com.pharmacy.entity.Vendor;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.exception.UnauthorizedVendorException;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.CategoryRepository;
import com.pharmacy.repository.ProductRepository;
import com.pharmacy.repository.VendorRepository;
 
@Service
public class ProductService {
 
    @Autowired
    private ProductRepository productRepository;
    @Autowired 
    private VendorRepository vendorRepository;
    @Autowired 
    private CategoryRepository categoryRepository;
    @Autowired
    private FileUploadUtilityClass fileUploadUtilityClass;
 
    // ═══════════════════════════════════════════════════════════════════════
    // ADD PRODUCT — Only APPROVED vendors can add products
    // POST /api/products/add
    // ═══════════════════════════════════════════════════════════════════════
    public ProductResponseDTO addProduct(ProductRequestDTO req) {
 
        // VALIDATION 1: Vendor must exist
        Vendor vendor = vendorRepository.findById(req.getVendorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Vendor not found with ID: " + req.getVendorId()));
 
        // VALIDATION 2: Vendor must be APPROVED to add products
        // PENDING vendors cannot add products until admin approves them
        if (vendor.getStatus() != VendorStatus.APPROVED) {
            throw new ResourceNotFoundException(
                "Your vendor account is " + vendor.getStatus() +
                ". Only APPROVED vendors can add products. Please wait for admin approval.");
        }
 
        // VALIDATION 3: Vendor must be active
        if (vendor.getIsActive() == null || !vendor.getIsActive()) {
            throw new UnauthorizedVendorException(
                "Your vendor account is inactive. Please contact admin.");
        }
 
        // VALIDATION 4: Category must exist
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Category not found with ID: " + req.getCategoryId()));
 
        // VALIDATION 5: Expiry date must be after purchase date
        if (req.getPurchaseDate() != null && req.getExpiryDate() != null) {
            if (req.getExpiryDate().isBefore(req.getPurchaseDate())) {
                throw new ResourceNotFoundException(
                    "Expiry date cannot be before purchase date.");
            }
        }
 
        
        // Build product
        Product product = new Product();
        product.setProductName(req.getProductName());
        product.setProductOldPrice(req.getProductOldPrice());
        product.setPrice(req.getPrice());
        product.setPurchaseDate(req.getPurchaseDate());
        product.setExpiryDate(req.getExpiryDate());
        product.setUnit(req.getUnit());
        product.setStock(req.getStock());
        product.setDescription(req.getDescription());
        product.setDiscountPercent(req.getDiscountPercent());
        product.setAddDate(LocalDateTime.now());
        product.setExpiryDate(LocalDateTime.now().plusMonths(1));
        
        try {
			product.setPicture1Url(fileUploadUtilityClass.uploadImage(req.getPicture1Url()));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        try {
        product.setPicture2Url(fileUploadUtilityClass.uploadImage(req.getPicture2Url()));
        }catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        try {
        product.setPicture3Url(fileUploadUtilityClass.uploadImage(req.getPicture3Url()));
        }catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}try {
        product.setPicture4Url(fileUploadUtilityClass.uploadImage(req.getPicture4Url()));
		}catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}try {
        product.setPicture5Url(fileUploadUtilityClass.uploadImage(req.getPicture5Url()));
		}catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        product.setStatus(req.getStatus() != null ? req.getStatus() : "ACTIVE");
        product.setIsDealActive(req.getIsDealActive());
        product.setProductReturn(req.getProductReturn());
        product.setProductExchange(req.getProductExchange());
        product.setReturnDays(req.getReturnDays());
 
        // Link vendor and category
        product.setVendor(vendor);
        product.setCategory(category);
 
        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }
 
    // ═══════════════════════════════════════════════════════════════════════
    // GET ALL PRODUCTS BY VENDOR
    // GET /api/products/vendor/{vendorId}
    // ═══════════════════════════════════════════════════════════════════════
    public List<ProductResponseDTO> getProductsByVendor(Long vendorId) {
        vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Vendor not found with ID: " + vendorId));
 
        return productRepository.findByVendor_Id(vendorId)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }
 
    // ═══════════════════════════════════════════════════════════════════════
    // GET ALL PRODUCTS BY CATEGORY
    // GET /api/products/category/{categoryId}
    // ═══════════════════════════════════════════════════════════════════════
    public List<ProductResponseDTO> getProductsByCategory(Long categoryId) {
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Category not found with ID: " + categoryId));
 
        return productRepository.findByCategory_CategoryId(categoryId)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }
 
    // ═══════════════════════════════════════════════════════════════════════
    // GET PRODUCT BY ID
    // GET /api/products/{productId}
    // ═══════════════════════════════════════════════════════════════════════
    public ProductResponseDTO getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Product not found with ID: " + productId));
        return mapToResponse(product);
    }
 
    // ═══════════════════════════════════════════════════════════════════════
    // GET ALL PRODUCTS
    // GET /api/products/all
    // ═══════════════════════════════════════════════════════════════════════
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll()
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }
 
    // ═══════════════════════════════════════════════════════════════════════
    // UPDATE PRODUCT — Only the vendor who owns it can update
    // PUT /api/products/update/{productId}
    // ═══════════════════════════════════════════════════════════════════════
    public ProductResponseDTO updateProduct(
            Long productId,
            ProductRequestDTO req) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + productId));

        // Ownership validation
        if (!product.getVendor().getId().equals(req.getVendorId())) {

            throw new UnauthorizedVendorException(
                    "You are not authorized to update this product.");
        }

        // Category update
        if (!product.getCategory().getCategoryId()
                .equals(req.getCategoryId())) {

            Category category = categoryRepository
                    .findById(req.getCategoryId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Category not found with ID: "
                                            + req.getCategoryId()));

            product.setCategory(category);
        }

        // Date validation
        if (req.getPurchaseDate() != null &&
            req.getExpiryDate() != null &&
            req.getExpiryDate().isBefore(req.getPurchaseDate())) {

            throw new IllegalArgumentException(
                    "Expiry date cannot be before purchase date.");
        }

        // Update fields
        product.setProductName(req.getProductName());
        product.setProductOldPrice(req.getProductOldPrice());
        product.setPrice(req.getPrice());
        product.setPurchaseDate(req.getPurchaseDate());
        product.setExpiryDate(req.getExpiryDate());
        product.setUnit(req.getUnit());
        product.setStock(req.getStock());
        product.setDescription(req.getDescription());
        product.setDiscountPercent(req.getDiscountPercent());

        // Upload images safely
        try {

            if (req.getPicture1Url() != null &&
                !req.getPicture1Url().isEmpty()) {

                product.setPicture1Url(
                        fileUploadUtilityClass
                                .uploadImage(req.getPicture1Url()));
            }

            if (req.getPicture2Url() != null &&
                !req.getPicture2Url().isEmpty()) {

                product.setPicture2Url(
                        fileUploadUtilityClass
                                .uploadImage(req.getPicture2Url()));
            }

            if (req.getPicture3Url() != null &&
                !req.getPicture3Url().isEmpty()) {

                product.setPicture3Url(
                        fileUploadUtilityClass
                                .uploadImage(req.getPicture3Url()));
            }

            if (req.getPicture4Url() != null &&
                !req.getPicture4Url().isEmpty()) {

                product.setPicture4Url(
                        fileUploadUtilityClass
                                .uploadImage(req.getPicture4Url()));
            }

            if (req.getPicture5Url() != null &&
                !req.getPicture5Url().isEmpty()) {

                product.setPicture5Url(
                        fileUploadUtilityClass
                                .uploadImage(req.getPicture5Url()));
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Image upload failed: " + e.getMessage());
        }

        product.setStatus(req.getStatus());
        product.setIsDealActive(req.getIsDealActive());
        product.setProductReturn(req.getProductReturn());
        product.setProductExchange(req.getProductExchange());
        product.setReturnDays(req.getReturnDays());

        Product updated = productRepository.save(product);

        return mapToResponse(updated);
    }
    // ═══════════════════════════════════════════════════════════════════════
    // DELETE PRODUCT — Only the vendor who owns it can delete
    // DELETE /api/products/delete/{productId}?vendorId=1
    // ═══════════════════════════════════════════════════════════════════════
    public void deleteProduct(Long productId, Long vendorId) {
 
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Product not found with ID: " + productId));
 
        if (!product.getVendor().getId().equals(vendorId)) {
            throw new UnauthorizedVendorException(
                "You are not authorized to delete this product.");
        }
 
        productRepository.delete(product);
    }
 
    // ═══════════════════════════════════════════════════════════════════════
    // Helper: Entity → Response DTO
    // ═══════════════════════════════════════════════════════════════════════
    private ProductResponseDTO mapToResponse(Product p) {
        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setProductId(p.getProductId());
        dto.setProductName(p.getProductName());
        dto.setProductOldPrice(p.getProductOldPrice());
        dto.setPrice(p.getPrice());
 
        // Calculate discount percent
        if (p.getProductOldPrice() > 0 && p.getProductOldPrice() > p.getPrice()) {
            double discount = ((p.getProductOldPrice() - p.getPrice()) / p.getProductOldPrice()) * 100;
            dto.setDiscountPercent(Math.round(discount * 100.0) / 100.0); // round to 2 decimals
        }
 
        dto.setPurchaseDate(p.getPurchaseDate());
        dto.setExpiryDate(p.getExpiryDate());
        dto.setAddDate(p.getAddDate());
        dto.setUnit(p.getUnit());
        dto.setStock(p.getStock());
        dto.setDescription(p.getDescription());
        dto.setPicture1Url(p.getPicture1Url());
        dto.setPicture2Url(p.getPicture2Url());
        dto.setPicture3Url(p.getPicture3Url());
        dto.setPicture4Url(p.getPicture4Url());
        dto.setPicture5Url(p.getPicture5Url());
        dto.setStatus(p.getStatus());
        dto.setIsDealActive(p.getIsDealActive());
        dto.setProductReturn(p.getProductReturn());
        dto.setProductExchange(p.getProductExchange());
        dto.setReturnDays(p.getReturnDays());
 
        // Vendor info
        dto.setVendorId(p.getVendor().getId());
        dto.setVendorName(p.getVendor().getFirstName() + " " + p.getVendor().getLastName());
        dto.setShopName(p.getVendor().getShopName());
        dto.setVendorStatus(p.getVendor().getStatus().name());
 
        // Category info
        dto.setCategoryId(p.getCategory().getCategoryId());
        dto.setCategoryName(p.getCategory().getCategoryName());
        dto.setCategoryUrl(p.getCategory().getCategoryUrl());
 
        return dto;
    }

 
    public Category getCategoryWithProducts(String categoryName) {

        return categoryRepository
                .findByCategoryNameWithProducts(categoryName)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));
    }
}