package com.pharmacy.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.pharmacy.Enum.Role;
import com.pharmacy.configuration.UserAuthenticationProvider;
import com.pharmacy.dto.LoginRequest;
import com.pharmacy.dto.LoginResponse;
import com.pharmacy.dto.VendorRegistrationDTO;
import com.pharmacy.entity.Patient;
import com.pharmacy.entity.Vendor;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.VendorRepository;

@Service
public class VendorService {

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FileUploadUtilityClass fileUploadUtilityClass;
    
    @Autowired
    private UserAuthenticationProvider authProvider;

    public Vendor registerVendor(VendorRegistrationDTO dto) throws Exception {

        // ✅ Step 1: Validate email format first
        if (dto.getEmailAddress() == null || !isValidEmail(dto.getEmailAddress())) {
            throw new RuntimeException("Email is invalid");
        }

        // ✅ Step 2: Check email already exists
        if (vendorRepository.existsByEmailAddress(dto.getEmailAddress())) {
            throw new RuntimeException("Email already registered");
        }

        // ✅ Step 3: Check phone already exists
        if (vendorRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new RuntimeException("Phone number already registered");
        }

        // ✅ Step 4: Validate password strength
        if (!isValidPassword(dto.getPassword())) {
            throw new RuntimeException(
                "Password must be at least 8 characters and include " +
                "uppercase, lowercase, number and special character"
            );
        }

        // ✅ Step 5: Check password match
        if (!dto.getPassword().equals(dto.getReEnterPassword())) {
            throw new RuntimeException("Password and Confirm Password do not match");
        }

        // ✅ Step 6: Save single images
        String profileImagePath = fileUploadUtilityClass.uploadImage(dto.getProfileImage());
        String photoPath        = fileUploadUtilityClass.uploadImage(dto.getPhoto());
        String certificate        = fileUploadUtilityClass.uploadImage(dto.getCertificates());

        // ✅ Step 7: Save list of certificates
//        List<String> certificatePaths = new ArrayList<>();
//        if (dto.getCertificates() != null) {
//            for (var cert : dto.getCertificates()) {
//                if (cert != null && !cert.isEmpty()) {
//                    certificatePaths.add(fileUploadUtilityClass.uploadImage(cert));
//                }
//            }
//        }

        // ✅ Step 8: Map DTO to Entity
        Vendor vendor = new Vendor();
        vendor.setFirstName(dto.getFirstName());
        vendor.setLastName(dto.getLastName());
        vendor.setEmailAddress(dto.getEmailAddress());
        vendor.setPhoneNumber(dto.getPhoneNumber());
        vendor.setGstNumber(dto.getGstNumber());
        vendor.setBusinessType(dto.getBusinessType());
        vendor.setEducationQualification(dto.getEducationQualification());
        vendor.setProductCategory(dto.getProductCategory());
        vendor.setLanguage(dto.getLanguage());
        vendor.setShopName(dto.getShopName());
        vendor.setAbout(dto.getAbout());
        vendor.setRole(Role.VENDOR);

        // ✅ Step 9: Set file paths
        vendor.setProfileImage(profileImagePath);
        vendor.setPhoto(photoPath);
        vendor.setCertificates(certificate);  // ✅ List of paths

        // ✅ Step 10: Encode and set password
        vendor.setPassword(passwordEncoder.encode(dto.getPassword()));

        return vendorRepository.save(vendor);
    }

    // ✅ Email validation
    public boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$";
        return email != null && email.matches(emailRegex);
    }

    // ✅ Password validation
    public boolean isValidPassword(String password) {
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        return password != null && password.matches(passwordRegex);
    }
    
    // ─── LOGIN ────────────────────────────────────────────────────────────────
    public LoginResponse loginVendor(LoginRequest request) {

        // ✅ Step 1: Validate email
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ResourceNotFoundException(
                    "email is Required ");
        }

        // ✅ Step 2: Find vendor by email
        Vendor vendor = vendorRepository.findByEmailAddress(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No doctor found with email: " + request.getEmail()));

        // ✅ Step 3: Check vendor is active
     
        // ✅ Step 4: Verify password
        if (!passwordEncoder.matches(request.getPassword(), vendor.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // ✅ Step 5: Generate JWT token
        String token = authProvider.createToken(
                vendor.getEmailAddress(),
                vendor.getRole()
        );

        // ✅ Step 6: Update last login time
        vendor.setLogindAt(LocalDateTime.now());
        vendorRepository.save(vendor);

        // ✅ Step 7: Return response
        return new LoginResponse(
                token,
                vendor.getRole().name(),
                vendor.getEmailAddress(),
                vendor.getFirstName(),
                vendor.getLastName(),
                vendor.getLogindAt(),
                vendor.getId()
        );
    }
    
    public Vendor getLoggedInUser() {
        String email = getLoggedInUserEmail();

        if (email == null || email.isBlank()) {
            throw new ResourceNotFoundException("No authenticated Vendor found");
        }

        return vendorRepository.findByEmailAddress(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vendor not found with email: " + email));
    }

    public String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder
                .getContext().getAuthentication();

        // ─── Not authenticated at all ─────────────────────────────────────────────
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResourceNotFoundException("Vendor is not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
    
 // ─── UPDATE PROFILE IMAGE ──────────────────────────────────────────────────
    public Vendor updateProfileImage(Long id, MultipartFile profileImage) throws Exception {

        // 1. Find patient
    	Vendor patient = vendorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        // 2. Check logged in user is same patient
    	Vendor loggedIn = getLoggedInUser();
        if (!loggedIn.getId().equals(id)) {
            throw new RuntimeException("You can only update your own profile image");
        }

        // 3. Validate file
        if (profileImage == null || profileImage.isEmpty()) {
            throw new RuntimeException("Profile image is required");
        }

        // 4. Validate file type
        String contentType = profileImage.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only image files are allowed (jpg, png, jpeg)");
        }

        // 5. Upload new image
        String profileImagePath = fileUploadUtilityClass.uploadImage(profileImage);

        // 6. Set and save
        patient.setProfileImage(profileImagePath);

        return vendorRepository.save(patient);
    }

    // ─── DELETE PROFILE IMAGE ──────────────────────────────────────────────────
    public Vendor deleteProfileImage(Long id) {

        // 1. Find patient
    	Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        // 2. Check logged in user is same patient
    	Vendor loggedIn = getLoggedInUser();
        if (!loggedIn.getId().equals(id)) {
            throw new RuntimeException("You can only delete your own profile image");
        }

        // 3. Check image exists
        if (vendor.getProfileImage() == null || vendor.getProfileImage().isBlank()) {
            throw new RuntimeException("No profile image found to delete");
        }

        // 4. Remove image path
        vendor.setProfileImage(null);

        return vendorRepository.save(vendor);
    }
}