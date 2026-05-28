package com.pharmacy.controller;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pharmacy.Enum.Role;
import com.pharmacy.dto.ApiResponse;
import com.pharmacy.dto.LoginRequest;
import com.pharmacy.dto.LoginResponse;
import com.pharmacy.dto.VendorRegistrationDTO;
import com.pharmacy.entity.Vendor;
import com.pharmacy.entity.VendorAddress;
import com.pharmacy.repository.VendorAddressRepository;
import com.pharmacy.repository.VendorRepository;
import com.pharmacy.service.VendorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth/VendorRegister")
public class VendorRegisterController {

    @Autowired
    private VendorService vendorService;

    @Autowired
    private VendorRepository vendorRepository;
    
    @Autowired
    private JavaMailSender javaMailSender;
    
    @Autowired
    private  PasswordEncoder passwordEncoder;
    
    @Autowired
    private VendorAddressRepository vendorAddressRepository;
    
    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<?> registerVendor(
            @RequestParam("firstName")            String firstName,
            @RequestParam("lastName")             String lastName,
            @RequestParam("emailAddress")         String emailAddress,
            @RequestParam("phoneNumber")          String phoneNumber,
            @RequestParam("password")             String password,
            @RequestParam("reEnterPassword")      String reEnterPassword,
            @RequestParam(value = "gstNumber",              required = false) String gstNumber,
            @RequestParam(value = "businessType",           required = false) String businessType,
            @RequestParam(value = "educationQualification", required = false) String educationQualification,
            @RequestParam(value = "productCategory",        required = false) String productCategory,
            @RequestParam(value = "language",               required = false) String language,
            @RequestParam(value = "shopName",               required = false) String shopName,
            @RequestParam(value = "about",                  required = false) String about,

            // ✅ Image files
            @RequestParam(value = "profileImage",  required = false) MultipartFile profileImage,
            @RequestParam(value = "certificates",  required = false) MultipartFile certificates,
            @RequestParam(value = "photo",         required = false) MultipartFile photo
    ) {
        try {
            // Build DTO
            VendorRegistrationDTO dto = new VendorRegistrationDTO();
            dto.setFirstName(firstName);
            dto.setLastName(lastName);
            dto.setEmailAddress(emailAddress);
            dto.setPhoneNumber(phoneNumber);
            dto.setPassword(password);
            dto.setReEnterPassword(reEnterPassword);
            dto.setGstNumber(gstNumber);
            dto.setBusinessType(businessType);
            dto.setEducationQualification(educationQualification);
            dto.setProductCategory(productCategory);
            dto.setLanguage(language);
            dto.setShopName(shopName);
            dto.setAbout(about);
            dto.setProfileImage(profileImage);
            dto.setCertificates(certificates);
            dto.setPhoto(photo);
          
            Vendor saved = vendorService.registerVendor(dto);
            return ResponseEntity.ok("Vendor registered successfully");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> loginVendor(
            @Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = vendorService.loginVendor(request);
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ApiResponse<>("200", "Login successful", response));

        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace(); // ✅ see real error in console
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }
    @PostMapping("/forgotPassword")
    public ResponseEntity<?>forgotPassword(@RequestParam String emailAddress){
    	
    	if(emailAddress==null||emailAddress.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Must be Required",null));
    	}
    	if(!vendorService.isValidEmail(emailAddress)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Validation is Missing",null));
    	}
    	Optional<Vendor>vendor=vendorRepository.findByEmailAddress(emailAddress);
    	if(vendor.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Data Not Found",null));
    	}
    	Vendor doc=vendor.get();
    	 int resetCode = new Random().nextInt(900000) + 100000;
         String token = String.valueOf(resetCode);
         doc.setResetPasswordToken(token);
         doc.setResetPasswordTokenExpirey(LocalDateTime.now().plus(10, ChronoUnit.MINUTES));
         vendorRepository.save(doc);
      // ─── 5. Send Email ────────────────────────────────────────────────────
         SimpleMailMessage message = new SimpleMailMessage();
         message.setTo(doc.getEmailAddress());
         message.setSubject("Pharmacy App - Reset Your Password");
         message.setText(
                 "Dear Dr. " + doc.getFirstName() + ",\n\n" +
                 "Your password reset OTP is: " + token + "\n\n" +
                 "This OTP is valid for 10 minutes.\n" +
                 "If you did not request this, please ignore this email.\n\n" +
                 "Regards,\nPharmacy Team"
         );
         javaMailSender.send(message);
    	return ResponseEntity.status(HttpStatus.OK)
    			.body(new ApiResponse<>("200", "OTP sent successfully to your registered email", null));
    	
    	
    }
    @PutMapping("/resetPassword")
    public ResponseEntity<?>resetPassword(@RequestParam String emailAddress,@RequestParam String code,@RequestParam String password,@RequestParam String reEnterPassword){
    	if(emailAddress==null||emailAddress.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Must be Required",null));
    	}
    	if(!vendorService.isValidEmail(emailAddress)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Validation is Missing",null));
    	}
    	Optional<Vendor>vendor=vendorRepository.findByEmailAddress(emailAddress);
    	if(vendor.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Data Not Found",null));
    	}
    	Vendor doc=vendor.get();
    	
    	if(!doc.getResetPasswordToken().equals(code)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Reset Password Token is MissMatch",null));
    	}
    	if (doc.getResetPasswordTokenExpirey().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400",
                            "OTP has expired. Please request a new one", null));
        }
    	if (!vendorService.isValidPassword(password)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400",
                            "Password must be at least 8 characters, include uppercase, " +
                            "lowercase, number and special character", null));
        }
    	if(!password.equals(reEnterPassword)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","ResetPassword and ConformPassword is does not match",null));
    	}
    	doc.setPassword(passwordEncoder.encode(password));
    //	doc.setReEnterpassword(passwordEncoder.encode(reEnterPassword));
    	doc.setResetPasswordToken(null);
    	doc.setResetPasswordTokenExpirey(null);
    	vendorRepository.save(doc);
    	return ResponseEntity.status(HttpStatus.OK)
    			.body(new ApiResponse<>("200","Successfully Password updated", null));
    	
    }
    @GetMapping("/getAll")
    public ResponseEntity<?>getAllDoctore(){
    	
        Vendor loggedInUser = vendorService.getLoggedInUser();

    	
        // ─── 2. Role Check ────────────────────────────────────────────────────
        if (loggedInUser.getRole() != Role.VENDOR &&
            loggedInUser.getRole() != Role.ADMIN) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>("403",
                            "You are not authorized to view vendors", null));
        }
    	   List<Vendor>doctor=vendorRepository.findAll();
    	   
    	   if(doctor.isEmpty()) {
    			 return ResponseEntity
    		                .status(HttpStatus.BAD_REQUEST)
    		                .body(new ApiResponse<>("404", "Data Not Found", null));
    			}

    		  return ResponseEntity
    	            .status(HttpStatus.OK)
    	            .body(new ApiResponse<>("200", "Data Fetched Successfully", doctor));
    }
    @GetMapping("/getById")
    public ResponseEntity<?>getById(@RequestParam Long id){
    	
        Vendor loggedInUser = vendorService.getLoggedInUser();

    	
        // ─── 2. Role Check ────────────────────────────────────────────────────
        if (loggedInUser.getRole() != Role.VENDOR &&
            loggedInUser.getRole() != Role.ADMIN) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>("403",
                            "You are not authorized to view vendors", null));
        }
    	   Optional<Vendor>doctor=vendorRepository.findById(id);
    	   
    	   if(doctor.isEmpty()) {
    			 return ResponseEntity
    		                .status(HttpStatus.BAD_REQUEST)
    		                .body(new ApiResponse<>("404", "Data Not Found", null));
    			}

    		  return ResponseEntity
    	            .status(HttpStatus.OK)
    	            .body(new ApiResponse<>("200", "Data Fetched Successfully", doctor.get()));
    }
 // ─── UPDATE PROFILE IMAGE ──────────────────────────────────────────────────
    @PutMapping(value = "/update/profileImage", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<?>> updateProfileImage(
    		@RequestParam Long id,
            @RequestParam("profileImage") MultipartFile profileImage
    ) {
        try {
        	Vendor updated = vendorService.updateProfileImage(id, profileImage);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>("200", "Profile image updated successfully", updated.getProfileImage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }

    // ─── DELETE PROFILE IMAGE ──────────────────────────────────────────────────
    @DeleteMapping("/delete/profileImage")
    public ResponseEntity<ApiResponse<?>> deleteProfileImage(@RequestParam Long id) {
        try {
        	vendorService.deleteProfileImage(id);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>("200", "Profile image deleted successfully", null));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }
    @GetMapping("/getVendorCount")
    public ResponseEntity<?>getCount(){
    	
    	Long count=vendorRepository.count();
    	
    	return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>("200","Vendors's count",count));
    }
    
    @PostMapping("/addVendorAddress")
    public ResponseEntity<?> addNurseAddress( @RequestParam String address, @RequestParam String city,
        @RequestParam String state, @RequestParam String country){
    	
    	
    	  // ─── 1. Null / Empty Validation ───────────────────────────────────────
        if (address == null || address.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", "Address is required", null));
        }
        if (city == null || city.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", "City is required", null));
        }
        if (state == null || state.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", "State is required", null));
        }
        if (country == null || country.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", "Country is required", null));
        }

        // ─── 2. Get Logged In Nurse ───────────────────────────────────────────
        Vendor loggedInUser = vendorService.getLoggedInUser();

        // ─── 3. FIX: Check NURSE role, not DOCTOR ────────────────────────────
        if (loggedInUser.getRole() != Role.VENDOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>("403",
                            "Only NURSE role can add nurse address", null));
        }

     	
    	Vendor vendor = vendorRepository.findById(loggedInUser.getId()).orElseThrow(()-> new RuntimeException("Vendor not found"));
    	VendorAddress vendorAdd = new VendorAddress();
    	vendorAdd.setVendor(vendor);
    	vendorAdd.setAddress(address);
    	vendorAdd.setCountry(country);
    	vendorAdd.setState(state);
    	vendorAdd.setCity(city);
    	
    	vendorAddressRepository.save(vendorAdd);
    	
    	return ResponseEntity.ok("vendor details saved successfully");
    }
    
    @GetMapping("/getVendorAddress")
    public ResponseEntity<?> getVendorAddress(@RequestParam Long vendorId){
    	try {
    		List<VendorAddress> addresses = vendorAddressRepository.findByVendorId(vendorId);
    		if(addresses.isEmpty()) {
    			return ResponseEntity.ok("no address found with this vendor");
    		}
    		return ResponseEntity.ok(addresses);
    	}
    	catch(Exception e) {
    		 e.printStackTrace();
             return ResponseEntity.status(500).body("Error fetching address");
    	}
    }
}