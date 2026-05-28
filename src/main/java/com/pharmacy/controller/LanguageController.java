package com.pharmacy.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pharmacy.dto.ApiResponse;
import com.pharmacy.entity.Language;
import com.pharmacy.exception.DuplicateLanguageException;
import com.pharmacy.repository.LanguageRepository;

@RestController
@RequestMapping("/Language")
public class LanguageController {
	
	@Autowired
	private LanguageRepository languageRepository;
	
	@PostMapping("/SaveLanguage")
	public ResponseEntity<?> SaveLanguage( @RequestBody Language language) {

	    // ─── NULL CHECK ───────────────────────────────────────────────────────────
	    if (language == null || language.getLanguageName() == null 
	                         || language.getLanguageName().isEmpty()) {
	        return ResponseEntity
	                .status(HttpStatus.BAD_REQUEST)
	                .body(new ApiResponse<>("400", "Request body or Language name must not be null or empty", null));
	    }

	    // ─── DUPLICATE CHECK ──────────────────────────────────────────────────────
	    if (languageRepository.existsByLanguageNameIgnoreCase(language.getLanguageName())) {
	        throw new DuplicateLanguageException(
	            "Language already exists: " + language.getLanguageName()
	        );
	    }

	    // ─── SAVE ─────────────────────────────────────────────────────────────────
	    Language saved = languageRepository.save(language);

	    return ResponseEntity
	            .status(HttpStatus.CREATED)
	            .body(new ApiResponse<>("201", "Language saved successfully", saved));
	}
	

	@GetMapping("/getAll")
	public ResponseEntity<?>getAll(){
		
		List<Language>language=languageRepository.findAll();
		if(language.isEmpty()) {
		 return ResponseEntity
	                .status(HttpStatus.BAD_REQUEST)
	                .body(new ApiResponse<>("404", "Data Not Found", null));
		}

	  return ResponseEntity
            .status(HttpStatus.OK)
            .body(new ApiResponse<>("200", "Language saved successfully", language));
   }
	
}
