package com.pharmacy.service;

import java.time.LocalDateTime;

import javax.management.RuntimeErrorException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.pharmacy.Enum.Role;
import com.pharmacy.Enum.Status;
import com.pharmacy.configuration.UserAuthenticationProvider;
import com.pharmacy.dto.LoginRequest;
import com.pharmacy.dto.LoginResponse;
import com.pharmacy.dto.NurseRegistrationDto;
import com.pharmacy.entity.Nurse;
import com.pharmacy.entity.Patient;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.NurseRepository;

@Service
public class NurseService {

    @Autowired
    private NurseRepository nurseRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FileUploadUtilityClass fileUploadUtilityClass;

    @Autowired
    private UserAuthenticationProvider authProvider;
    

    // ─── REGISTER ─────────────────────────────────────────────────────────────
    public Nurse registerNurse(NurseRegistrationDto dto) throws Exception {
    	
    	if (nurseRepository.existsByNurseId(dto.getNurseId())) //Bug-Ravi
    	{
    		throw new RuntimeException("Nurse ID already exists");
    	}
    	
        // 1. Validate email
        if (!isValidEmail(dto.getEmailAddress())) {
            throw new RuntimeException("Email is invalid");
        }

        // 2. Check email exists
        if (nurseRepository.existsByEmailAddress(dto.getEmailAddress())) {
            throw new RuntimeException("Email already registered");
        }
     // 2. ✅ Validate phone
        if (!isValidPhone(dto.getPhoneNumber())) {
            throw new RuntimeException("Enter valid 10-digit phone number starting with 6-9");
        }
        // 3. Check phone exists
        if (nurseRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new RuntimeException("Phone number already registered");
        }

        // 4. Check registration number exists
        if (nurseRepository.existsByRegistrationNumber(dto.getRegistrationNumber())) {
            throw new RuntimeException("Registration number already exists");
        }

        // 5. Validate password strength
        if (!isValidPassword(dto.getPassword())) {
            throw new RuntimeException(
                "Password must be at least 8 characters and include " +
                "uppercase, lowercase, number and special character"
            );
        }
     
        // 6. Check password match
        if (!dto.getPassword().equals(dto.getReEnteredPassword())) {
            throw new RuntimeException("Password and Confirm Password do not match");
        }

        // 7. Upload profile image
        String profileImagePath = null;
        if (dto.getProfileImage() != null && !dto.getProfileImage().isEmpty()) {
            profileImagePath = fileUploadUtilityClass.uploadImage(dto.getProfileImage());
        }

        // 8. Build entity
        Nurse nurse = new Nurse();
        nurse.setNurseId(dto.getNurseId());
        nurse.setFirstName(dto.getFirstName());
        nurse.setLastName(dto.getLastName());
        nurse.setDepartment(dto.getDepartment());
        nurse.setLanguage(dto.getLanguage());
        nurse.setFees(dto.getFees());
        nurse.setPhoneNumber(dto.getPhoneNumber());
        nurse.setEmailAddress(dto.getEmailAddress());
        nurse.setDob(dto.getDob());
        nurse.setGender(dto.getGender());
        nurse.setRegistrationNumber(dto.getRegistrationNumber());
        nurse.setAbout(dto.getAbout());
        nurse.setProfileImage(profileImagePath);
        nurse.setRole(Role.NURSE);
        nurse.setStatus(Status.APPROVED);
        nurse.setActive(true);

        // 9. Encode password
        nurse.setPassword(passwordEncoder.encode(dto.getPassword()));
        nurse.setReEnteredPassword(passwordEncoder.encode(dto.getReEnteredPassword()));

        return nurseRepository.save(nurse);
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────
    public LoginResponse loginNurse(LoginRequest request) {

        // 1. Find nurse by email
        Nurse nurse = nurseRepository.findByEmailAddress(request.getEmail())
                .orElseThrow(() -> new RuntimeException(
                        "No nurse found with email: " + request.getEmail()));

        // 2. Check active
        if (!nurse.isActive()) {
            throw new RuntimeException("Nurse account is deactivated");
        }

        // 3. Verify password
        if (!passwordEncoder.matches(request.getPassword(), nurse.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // 4. Generate token
        String token = authProvider.createToken(
                nurse.getEmailAddress(),
                nurse.getRole()
        );

        // 5. Update last login
        nurse.setLogindAt(LocalDateTime.now());
        nurseRepository.save(nurse);

        // 6. Return response
        return new LoginResponse(
                token,
                nurse.getRole().name(),
                nurse.getEmailAddress(),
                nurse.getFirstName(),
                nurse.getLastName(),
                nurse.getLogindAt(),
                nurse.getId()
        );
    }

    // ─── GET LOGGED IN NURSE ──────────────────────────────────────────────────
    public Nurse getLoggedInNurse() {
        String email = getLoggedInNurseEmail();
        return nurseRepository.findByEmailAddress(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nurse not found with email: " + email));
    }

    public String getLoggedInNurseEmail() {
        Authentication authentication = SecurityContextHolder
                .getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResourceNotFoundException("Nurse is not authenticated");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        }
        return principal.toString();
    }

    // ─── HELPERS ──────────────────────────────────────────────────────────────
    public boolean isValidEmail(String email) {
        String regex = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$";
        return email != null && email.matches(regex);
    }

    public boolean isValidPassword(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        return password != null && password.matches(regex);
    }
    private boolean isValidPhone(String phone) {
        String regex = "^[6-9]\\d{9}$";
        return phone != null && phone.matches(regex);
    }
 // ─── UPDATE PROFILE IMAGE ──────────────────────────────────────────────────
    public Nurse updateProfileImage(Long id, MultipartFile profileImage) throws Exception {

        // 1. Find patient
       Nurse nurse  = nurseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        // 2. Check logged in user is same patient
        Nurse loggedIn = getLoggedInNurse();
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
            throw new RuntimeException("ZIP format is not supported.Please Upload Valid image Files");
        }

        // 5. Upload new image
        String profileImagePath = fileUploadUtilityClass.uploadImage(profileImage);

        // 6. Set and save
        nurse.setProfileImage(profileImagePath);

        return nurseRepository.save(nurse);
    }

    // ─── DELETE PROFILE IMAGE ──────────────────────────────────────────────────
    public Nurse deleteProfileImage(Long id) {

        // 1. Find patient
        Nurse nurse = nurseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        // 2. Check logged in user is same patient
        Nurse loggedIn = getLoggedInNurse();
        if (!loggedIn.getId().equals(id)) {
            throw new RuntimeException("You can only delete your own profile image");
        }

        // 3. Check image exists
        if (nurse.getProfileImage() == null || nurse.getProfileImage().isBlank()) {
            throw new RuntimeException("No profile image found to delete");
        }

        // 4. Remove image path
        nurse.setProfileImage(null);

        return nurseRepository.save(nurse);
    }
}