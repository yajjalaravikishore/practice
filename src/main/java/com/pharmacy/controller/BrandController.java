package com.pharmacy.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.pharmacy.dto.ApiResponse;
import com.pharmacy.entity.Brand;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.BrandRepository;

@RestController
@RequestMapping("/brand")
public class BrandController
{
	@Autowired
	private BrandRepository brandRepository;
	
	@Autowired
	private FileUploadUtilityClass  fileUploadUtilityClass;
	
	@PostMapping("/add")
	public ResponseEntity<?> addBrand(@RequestParam String brandName,
			                              @RequestParam String brandDescription,
			                              @RequestParam Double brandDiscount,
			                              @RequestParam MultipartFile brandUrl) {
		
		    Optional<Brand> existingBrand = brandRepository.findByBrandName(brandName);

		    if (existingBrand.isPresent()) {
		        return new ResponseEntity<>("Brand already exists", HttpStatus.CONFLICT);
		    }

		Brand savedBrand = new Brand();
		savedBrand.setBrandDescription(brandDescription);
		savedBrand.setBrandDiscount(brandDiscount);
		savedBrand.setBrandName(brandName);
		try {
			String file=fileUploadUtilityClass.uploadImage(brandUrl);
			savedBrand.setBrandURL(file);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		brandRepository.save(savedBrand);
		
		return new ResponseEntity<>(savedBrand,HttpStatus.CREATED);
	}
	
	@GetMapping("/getAll")
	public ResponseEntity<List<Brand>> getBrands(){

		List<Brand> brands = brandRepository.findAll();

		return new ResponseEntity<>(brands,HttpStatus.OK);
	}
	
	@GetMapping("/getById")
	public ResponseEntity<?>getById(@RequestParam Long id){
		
		Optional<Brand>brand=brandRepository.findById(id);
		if(brand.isEmpty()) {
			   return ResponseEntity.status(404)
                       .body(new ApiResponse<>("404", "No Brand found", null));
		}
		   return ResponseEntity.status(200)
                   .body(new ApiResponse<>("200", "Successfully Fetched",brand.get()));
	}
	
	@DeleteMapping("/delete")
	public ResponseEntity<String> deleteBrand(@RequestParam Long id){

		Optional<Brand> optional =brandRepository.findById(id);

		if(optional.isPresent()) 
		{

			brandRepository.deleteById(id);

			return new ResponseEntity<>("Brand Deleted Successfully",HttpStatus.OK);
		}

		return new ResponseEntity<>("Brand Not Found",HttpStatus.NOT_FOUND);
	}
	
	@PutMapping("/update")
	public ResponseEntity<?> updateBrand(@RequestParam Long id,
			                             @RequestParam String brandName,
			                             @RequestParam String brandDescription,
			                             @RequestParam Double brandDiscount,
			                             @RequestParam MultipartFile brandUrl){

		Optional<Brand> optional =brandRepository.findById(id);

		if(optional.isPresent())
		{
			Brand existingBrand = optional.get();

			existingBrand.setBrandName(brandName);

			existingBrand.setBrandDescription(brandDescription);

			existingBrand.setBrandDiscount(brandDiscount);
			
			try {
				String file=fileUploadUtilityClass.uploadImage(brandUrl);
				existingBrand.setBrandURL(file);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			Brand updatedBrand =brandRepository.save(existingBrand);

			return new ResponseEntity<>(updatedBrand,HttpStatus.OK);
		}

		return new ResponseEntity<>("Brand Not Found",HttpStatus.NOT_FOUND);
	}
}