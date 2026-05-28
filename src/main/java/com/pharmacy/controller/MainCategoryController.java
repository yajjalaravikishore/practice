package com.pharmacy.controller;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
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
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacy.entity.MainCategory;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.MainCategoryRepository;

@RestController
@RequestMapping("/MainCategory")
public class MainCategoryController {
	
	@Autowired
	public MainCategoryRepository mainCategoryRepository;
	
	@Autowired
    private FileUploadUtilityClass fileUploadUtility;
	
	@PostMapping(value = "/postMainCategory", consumes = "multipart/form-data")
	public ResponseEntity<?> saveMainCategory(@RequestParam String mainCategoryName,
											  @RequestParam String mainCategoryDescription,
											  @RequestParam String tagTitle,
											  @RequestParam String tagDescription,
											  @RequestParam String tagKeywords,
											  @RequestParam String status,
											  @RequestParam MultipartFile file)throws IOException {
		MainCategory saved = new MainCategory();
        saved.setMainCategoryName(mainCategoryName);
        saved.setMainCategoryDescription(mainCategoryDescription);
        saved.setTagTitle(tagTitle);
        saved.setTagDescription(tagDescription);
        saved.setTagKeywords(tagKeywords);
        saved.setStatus(status);
        
        String imageUrl = fileUploadUtility.uploadImage(file);
        saved.setMainCategoryImageUrl(imageUrl);
        saved.setTimeStamp(LocalDateTime.now());
        mainCategoryRepository.save(saved);
         
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("status", "201");
        map.put("message", "Main category created successfully");
        map.put("data", convertToMap(saved));
        return ResponseEntity.status(HttpStatus.CREATED).body(map);
	}
	//READ ALL
    @GetMapping("/getAllMainCategories")
    public ResponseEntity<?> getAllMainCategories() {
        List<MainCategory> categories = mainCategoryRepository.findAll();

        List<Map<String, Object>> list = categories.stream()
                .map(this::convertToMap)
                .collect(Collectors.toList());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "200");
        response.put("data", list);
        return ResponseEntity.ok(response);
    }
    
 // READ BY ID
    @GetMapping("/getMainCategoryById")
    public ResponseEntity<?> getMainCategoryById(@RequestParam Long id) {
        Optional<MainCategory> optional = mainCategoryRepository.findById(id);

        Map<String, Object> response = new LinkedHashMap<>();
        if (optional.isPresent()) {
            response.put("status", "200");
            response.put("data", convertToMap(optional.get()));
        } else {
            response.put("status", "404");
            response.put("message", "Main category not found");
        }
        return ResponseEntity.status(optional.isPresent() ? 200 : 404).body(response);
    }
    
    @PutMapping(value = "/updateMainCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateMainCategory(@RequestParam Long id,
    											@RequestParam("data") String dataJson,
    											@RequestParam(value = "file", required = false) MultipartFile file) 
        {
        Map<String, Object> response = new LinkedHashMap<>();
        Optional<MainCategory> optional = mainCategoryRepository.findById(id);
 
        if (!optional.isPresent()) {
            response.put("status", "404");
            response.put("message", "Main category not found with ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
       }
 
        //  Parse the JSON string manually
        Map<String, String> data = new LinkedHashMap<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            data = mapper.readValue(dataJson, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            response.put("status", "400");
            response.put("message", "Invalid JSON in 'data': " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
 
        MainCategory category = optional.get();
 
        //  Update basic fields
        category.setMainCategoryName(data.getOrDefault("mainCategoryName", category.getMainCategoryName()));
        category.setMainCategoryDescription(data.getOrDefault("mainCategoryDescription", category.getMainCategoryDescription()));
        category.setTagTitle(data.getOrDefault("tagTitle", category.getTagTitle()));
        category.setTagDescription(data.getOrDefault("tagDescription", category.getTagDescription()));
        category.setTagKeywords(data.getOrDefault("tagKeywords", category.getTagKeywords()));
        category.setStatus(data.getOrDefault("status", category.getStatus()));
 
        // Replace image if provided
        if (file != null && !file.isEmpty()) {
            String oldImageUrl = category.getMainCategoryImageUrl();
            if (oldImageUrl != null && !oldImageUrl.isEmpty()) {
                String oldFileName = oldImageUrl.substring(oldImageUrl.lastIndexOf("/") + 1);
                File oldFile = new File(fileUploadUtility.BASE_PATH + File.separator + oldFileName);
                if (oldFile.exists()) oldFile.delete();
            }
 
            try {
                String newImageUrl = fileUploadUtility.uploadImage(file);
                category.setMainCategoryImageUrl(newImageUrl);
            } catch (IOException e) {
                response.put("status", "500");
                response.put("message", "Failed to upload new image: " + e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        }
 
        mainCategoryRepository.save(category);
 
        response.put("status", "200");
        response.put("message", "Main category updated successfully");
        response.put("data", convertToMap(category));
        return ResponseEntity.ok(response);
    }

    //DELETE
    @DeleteMapping("/deleteMainCategory")
    public ResponseEntity<?> deleteMainCategory(@RequestParam Long id) {
        Optional<MainCategory> optional = mainCategoryRepository.findById(id);
        Map<String, Object> response = new LinkedHashMap<>();

        if (!optional.isPresent()) {
            response.put("status", "404");
            response.put("message", "Main category not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        mainCategoryRepository.deleteById(id);

        response.put("status", "200");
        response.put("message", "Main category deleted successfully");
        response.put("mainCategoryId", id);
        return ResponseEntity.ok(response);
    }
	private Map<String, Object> convertToMap(MainCategory m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("mainCategoryId", m.getMainCategoryId());
        map.put("mainCategoryName", m.getMainCategoryName());
        map.put("mainCategoryImageUrl", m.getMainCategoryImageUrl());
        map.put("mainCategoryDescription", m.getMainCategoryDescription());
        map.put("tagTitle", m.getTagTitle());
        map.put("tagDescription", m.getTagDescription());
        map.put("tagKeywords", m.getTagKeywords());
        map.put("status", m.getStatus());
        map.put("timeStamp", m.getTimeStamp());
        return map; 
	}
}