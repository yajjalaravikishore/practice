package com.pharmacy.controller;

import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pharmacy.dto.ApiResponse;
import com.pharmacy.entity.Category;
import com.pharmacy.entity.MainCategory;
import com.pharmacy.entity.SubCategory;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.CategoryRepository;
import com.pharmacy.repository.SubCategoryRepository;



@RestController
@RequestMapping("/Category")
public class CategoryController {
	
	 
	    @Autowired
	    private CategoryRepository categoryRepository;
	    
	    @Autowired
	    private SubCategoryRepository subCategoryRepository;
	    
	    @Autowired
	    private FileUploadUtilityClass fileUploadUtilityClass;
	    
	    
	    @PostMapping(value = "/postCategory", consumes = "multipart/form-data")
	    public ResponseEntity<?> createCategory(
	            @RequestParam String categoryName,
	            @RequestParam(required = false) String categoryDescription,
	            @RequestParam(required = false) String tagTitle,
	            @RequestParam(required = false) String tagDescription,
	            @RequestParam(required = false) String tagKeywords,
	            @RequestParam(required = false) String status,
	            @RequestParam(required = false) Long subCategoryId,
	            @RequestParam(required = false) MultipartFile file 
	           ) {
	        try
	        {
	        	Optional<SubCategory> subCategoryOpt = subCategoryRepository.findById(subCategoryId);
	            if (!subCategoryOpt.isPresent()) {
	                 return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                         .body(new ApiResponse("404", "Sub category not found",null));
	            }

	             //  Upload image if file is present
	            
	            String imageUrl = fileUploadUtilityClass.uploadImage(file);
	             
	             // ✅ Build category object
	            Category category = new Category();
		        category.setCategoryName(categoryName);
//		        category.setSubCategoryDescription(categoryDescription);
		        category.setTagTitle(tagTitle);
		        category.setTagDescription(tagDescription);
		        category.setTagKeywords(tagKeywords);
		        category.setStatus(status);
	            category.setCategoryUrl(imageUrl); // Store image URL 
	            category.setSubCategory(subCategoryOpt.get());

	            Category saved = categoryRepository.save(category);
	            
	       return ResponseEntity.status(HttpStatus.CREATED)
	                        .body(new ApiResponse<>("201","Category created successfully",saved));

	        } catch (Exception e) {
	        	 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                     .body(new ApiResponse("500", "Error creating subcategory: " + e.getMessage(),null));
	            
	        }
	    }
	            
	//  Get All Categories
	    @GetMapping("/getAllCategories")
	    public ResponseEntity<?> getAllSubCategories() {
	        try {
	            List<Map<String, Object>> result = categoryRepository.findAll().stream().map(sub -> {
	                Map<String, Object> map = new HashMap<>();
	                map.put("categoryId", sub.getCategoryId());
	                map.put("categoryName", sub.getCategoryName());
	                map.put("categoryUrl", sub.getCategoryUrl());
//	                map.put("subCategoryDescription", sub.getSubCategoryDescription());
	                map.put("tagTitle", sub.getTagTitle());
	                map.put("tagDescription", sub.getTagDescription());
	                map.put("tagKeywords", sub.getTagKeywords());
	                map.put("status", sub.getStatus());
	                map.put("subCategoryId", sub.getSubCategory().getSubCategoryId());
	                map.put("subCategoryName", sub.getSubCategory().getSubCategoryName());
	                 return map;
	            }).collect(Collectors.toList());

	            if (result.isEmpty()) {
	                return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                        .body(new ApiResponse("404", "No subcategories found",null));
	            }

	            return ResponseEntity.ok(result);
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body(new ApiResponse("500", "Error fetching subcategories: " + e.getMessage(),null));
	        }
	    }
	    
	    //  Get Category by ID
	    @GetMapping("/GetCategoryByID")
	    public ResponseEntity<?> getCategoryById(@RequestParam Long id) {
	        Optional<Category> subOpt = categoryRepository.findById(id);
	        if (subOpt.isPresent()) {
	            Category sub = subOpt.get();
	            Map<String, Object> map = new HashMap<>();
	            map.put("categoryId", sub.getCategoryId());
	            map.put("categoryName", sub.getCategoryName());
	            map.put("categoryUrl", sub.getCategoryUrl());
//	            map.put("subCategoryDescription", sub.getSubCategoryDescription());
	            map.put("tagTitle", sub.getTagTitle());
	            map.put("tagDescription", sub.getTagDescription());
	            map.put("tagKeywords", sub.getTagKeywords());
	            map.put("status", sub.getStatus());
	            map.put("subCategoryId", sub.getSubCategory().getSubCategoryId());
	            map.put("subCategoryName", sub.getSubCategory().getSubCategoryName());
	             return ResponseEntity.ok(map);
	        } else {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                    .body(new ApiResponse("404", "Category not found",null));
	        }
	    }
	    
	//  update Category by ID
	    @PutMapping(value = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	    public ResponseEntity<?> updateCategory(
	            @RequestParam Long id,
	            @RequestParam(required = false) String CategoryName,
	            
	            @RequestParam(required = false) String tagTitle,
	            @RequestParam(required = false) String tagDescription,
	            @RequestParam(required = false) String tagKeywords,
	            @RequestParam(required = false) String status,
	            @RequestParam(required = false) Long subCategoryId,
	            @RequestParam(required = false) MultipartFile file // ✅ handle file upload
	    ) {
	        try {
	            Optional<Category> subOpt = categoryRepository.findById(id);
	            if (!subOpt.isPresent()) {
	                return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                        .body(new ApiResponse("404", "Category not found",null));
	            }

	            Category sub = subOpt.get();

	            if (CategoryName != null) sub.setCategoryName(CategoryName);
	            
	            if (tagTitle != null) sub.setTagTitle(tagTitle);
	            if (tagDescription != null) sub.setTagDescription(tagDescription);
	            if (tagKeywords != null) sub.setTagKeywords(tagKeywords);
	            if (status != null) sub.setStatus(status);

	            if (subCategoryId != null) {
	                Optional<SubCategory> subCat = subCategoryRepository.findById(subCategoryId);
	                if (!subCat.isPresent()) {
	                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                            .body(new ApiResponse("404", "Sub category not found",null));
	                }
	                sub.setSubCategory(subCat.get());
	            }

	            // ✅ Replace image if new file is uploaded
	            if (file != null && !file.isEmpty()) {
	                String oldImageUrl = sub.getCategoryUrl();

	                // Step 1: Delete old image from disk
	                if (oldImageUrl != null && !oldImageUrl.isEmpty()) {
	                    String oldFileName = oldImageUrl.substring(oldImageUrl.lastIndexOf("/") + 1);
	                    File oldFile = new File(fileUploadUtilityClass.BASE_PATH + File.separator + oldFileName);
	                    if (oldFile.exists()) {
	                        oldFile.delete();
	                    }
	                }

	                // Step 2: Upload new image and set URL
	                String newImageUrl = fileUploadUtilityClass.uploadImage(file);
	                sub.setCategoryUrl(newImageUrl);
	            }

	            categoryRepository.save(sub);

	            Map<String, Object> response = new HashMap<>();
	            response.put("message", "Category updated successfully");
	            response.put("categoryId", sub.getCategoryId());
	            response.put("categoryName", sub.getCategoryName());
	            response.put("categoryImageUrl", sub.getCategoryUrl());
	           
	            response.put("tagTitle", sub.getTagTitle());
	            response.put("tagDescription", sub.getTagDescription());
	            response.put("tagKeywords", sub.getTagKeywords());
	            response.put("status", sub.getStatus());
	            response.put("subCategoryId", sub.getSubCategory().getSubCategoryId());

	            return ResponseEntity.ok(response);

	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body(new ApiResponse("500", "Error updating subcategory: " + e.getMessage(),null));
	        }
	    }

	    // 5. Delete Category
	    @DeleteMapping("/deleteCategory")
	    public ResponseEntity<?> deleteCategory(@RequestParam Long id) {
	        Optional<Category> optionalCategory = categoryRepository.findById(id);

	        if (optionalCategory.isPresent()) {
	            categoryRepository.deleteById(id);
	            Map<String, Object> map = new LinkedHashMap<>();
	            map.put("status", "200");
	            map.put("message", "Category deleted successfully");
	            map.put("categoryId", id);
	            return ResponseEntity.ok(map);
	        } else {
	            Map<String, Object> error = new LinkedHashMap<>();
	            error.put("status", "404");
	            error.put("message", "Category not found with ID: " + id);
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	        }
	    }
	    
	    
}