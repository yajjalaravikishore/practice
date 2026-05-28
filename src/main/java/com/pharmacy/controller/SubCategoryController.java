package com.pharmacy.controller;

import java.io.File;
import java.util.HashMap;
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
import com.pharmacy.entity.MainCategory;
import com.pharmacy.entity.SubCategory;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.MainCategoryRepository;
import com.pharmacy.repository.SubCategoryRepository;



@RestController
@RequestMapping("/SubCategory")
public class SubCategoryController {
	@Autowired
    private SubCategoryRepository subCategoryRepository;

    @Autowired
    private MainCategoryRepository mainCategoryRepository;

    @Autowired
    private FileUploadUtilityClass fileUploadUtility;
    
    

    // ✅ Create SubCategory with file upload
    @PostMapping(value = "/postSubCategory", consumes = "multipart/form-data")
    public ResponseEntity<?> createSubCategory(
    		@RequestParam("file") MultipartFile file,
    		@RequestParam("subCategoryName") String subCategoryName,
    		@RequestParam(value = "subCategoryDescription", required = false) String subCategoryDescription,
    		@RequestParam(value = "tagTitle", required = false) String tagTitle,
    		@RequestParam(value = "tagDescription", required = false) String tagDescription,
    		@RequestParam(value = "tagKeywords", required = false) String tagKeywords,
    		@RequestParam(value = "status", required = false) String status,
    		@RequestParam("mainCategoryId") Long mainCategoryId
    ) {
        try {
            Optional<MainCategory> mainCategoryOpt = mainCategoryRepository.findById(mainCategoryId);
            if (!mainCategoryOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse("404", "Main category not found",null));
            }

            // ✅ Upload image
            String imageUrl = fileUploadUtility.uploadImage(file);

            // ✅ Build subcategory object
            SubCategory subCategory = new SubCategory();
            subCategory.setSubCategoryName(subCategoryName);
            subCategory.setSubCategoryImageUrl(imageUrl);
            subCategory.setSubCategoryDescription(subCategoryDescription);
            subCategory.setTagTitle(tagTitle);
            subCategory.setTagDescription(tagDescription);
            subCategory.setTagKeywords(tagKeywords);
            subCategory.setStatus(status);
            subCategory.setMainCategory(mainCategoryOpt.get());

            SubCategory saved = subCategoryRepository.save(subCategory);

//            Map<String, Object> response = new HashMap<>();
//            response.put("message", "Subcategory created successfully");
//            response.put("subCategoryId", saved.getSubCategoryId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>("201","Subcategory created successfully",saved));

//            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("500", "Error creating subcategory: " + e.getMessage(),null));
        }
    }
    
    
    //  Get All SubCategories
    @GetMapping("/getAllSubCategories")
    public ResponseEntity<?> getAllSubCategories() {
        try {
            List<Map<String, Object>> result = subCategoryRepository.findAll().stream().map(sub -> {
                Map<String, Object> map = new HashMap<>();
                map.put("subCategoryId", sub.getSubCategoryId());
                map.put("subCategoryName", sub.getSubCategoryName());
                map.put("subCategoryImageUrl", sub.getSubCategoryImageUrl());
                map.put("subCategoryDescription", sub.getSubCategoryDescription());
                map.put("tagTitle", sub.getTagTitle());
                map.put("tagDescription", sub.getTagDescription());
                map.put("tagKeywords", sub.getTagKeywords());
                map.put("status", sub.getStatus());
                map.put("mainCategoryId", sub.getMainCategory().getMainCategoryId());
                map.put("mainCategoryName", sub.getMainCategory().getMainCategoryName());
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

    //  Get SubCategory by ID
    @GetMapping("/GetSubCategoryByID")
    public ResponseEntity<?> getSubCategoryById(@RequestParam Long id) {
        Optional<SubCategory> subOpt = subCategoryRepository.findById(id);
        if (subOpt.isPresent()) {
            SubCategory sub = subOpt.get();
            Map<String, Object> map = new HashMap<>();
            map.put("subCategoryId", sub.getSubCategoryId());
            map.put("subCategoryName", sub.getSubCategoryName());
            map.put("subCategoryImageUrl", sub.getSubCategoryImageUrl());
            map.put("subCategoryDescription", sub.getSubCategoryDescription());
            map.put("tagTitle", sub.getTagTitle());
            map.put("tagDescription", sub.getTagDescription());
            map.put("tagKeywords", sub.getTagKeywords());
            map.put("status", sub.getStatus());
            map.put("mainCategoryId", sub.getMainCategory().getMainCategoryId());
            map.put("mainCategoryName", sub.getMainCategory().getMainCategoryName());
             return ResponseEntity.ok(map);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("404", "Subcategory not found",null));
        }
    }

    @PutMapping(value = "/updateSubCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateSubCategory(
            @RequestParam Long id,
            @RequestParam(required = false) String subCategoryName,
            @RequestParam(required = false) String subCategoryDescription,
            @RequestParam(required = false) String tagTitle,
            @RequestParam(required = false) String tagDescription,
            @RequestParam(required = false) String tagKeywords,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long mainCategoryId,
            @RequestParam(required = false) MultipartFile file // ✅ handle file upload
    ) {
        try {
            Optional<SubCategory> subOpt = subCategoryRepository.findById(id);
            if (!subOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse("404", "Subcategory not found",null));
            }

            SubCategory sub = subOpt.get();

            if (subCategoryName != null) sub.setSubCategoryName(subCategoryName);
            if (subCategoryDescription != null) sub.setSubCategoryDescription(subCategoryDescription);
            if (tagTitle != null) sub.setTagTitle(tagTitle);
            if (tagDescription != null) sub.setTagDescription(tagDescription);
            if (tagKeywords != null) sub.setTagKeywords(tagKeywords);
            if (status != null) sub.setStatus(status);

            if (mainCategoryId != null) {
                Optional<MainCategory> mainCat = mainCategoryRepository.findById(mainCategoryId);
                if (!mainCat.isPresent()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ApiResponse("404", "Main category not found",null));
                }
                sub.setMainCategory(mainCat.get());
            }

            // ✅ Replace image if new file is uploaded
            if (file != null && !file.isEmpty()) {
                String oldImageUrl = sub.getSubCategoryImageUrl();

                // Step 1: Delete old image from disk
                if (oldImageUrl != null && !oldImageUrl.isEmpty()) {
                    String oldFileName = oldImageUrl.substring(oldImageUrl.lastIndexOf("/") + 1);
                    File oldFile = new File(fileUploadUtility.BASE_PATH + File.separator + oldFileName);
                    if (oldFile.exists()) {
                        oldFile.delete();
                    }
                }

                // Step 2: Upload new image and set URL
                String newImageUrl = fileUploadUtility.uploadImage(file);
                sub.setSubCategoryImageUrl(newImageUrl);
            }

            subCategoryRepository.save(sub);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Subcategory updated successfully");
            response.put("subCategoryId", sub.getSubCategoryId());
            response.put("subCategoryName", sub.getSubCategoryName());
            response.put("subCategoryImageUrl", sub.getSubCategoryImageUrl());
            response.put("subCategoryDescription", sub.getSubCategoryDescription());
            response.put("tagTitle", sub.getTagTitle());
            response.put("tagDescription", sub.getTagDescription());
            response.put("tagKeywords", sub.getTagKeywords());
            response.put("status", sub.getStatus());
            response.put("mainCategoryId", sub.getMainCategory().getMainCategoryId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("500", "Error updating subcategory: " + e.getMessage(),null));
        }
    }


    //  Delete SubCategory
    @DeleteMapping("/deleteSubCategory")
    public ResponseEntity<?> deleteSubCategory(@RequestParam Long id) {
        try {
            Optional<SubCategory> subOpt = subCategoryRepository.findById(id);
            if (!subOpt.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse("404", "Subcategory not found",null));
            }

            subCategoryRepository.deleteById(id);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Subcategory deleted successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("500", "Error deleting subcategory: " + e.getMessage(),null));
        }
    }
}