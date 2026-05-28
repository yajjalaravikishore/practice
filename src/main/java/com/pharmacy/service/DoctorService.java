package com.pharmacy.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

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
import com.pharmacy.entity.AdditionalInformation;
import com.pharmacy.entity.Doctor;
import com.pharmacy.exception.DuplicateLanguageException;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.AdditionalInformationRepository;
import com.pharmacy.repository.DoctorRepository;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserAuthenticationProvider authProvider;
    
    @Autowired
    private FileUploadUtilityClass fileUploadUtilityClass;

   

    // ─── REGISTER ─────────────────────────────────────────────────────────────
    public Doctor registerDoctor(Doctor doctor, MultipartFile profilePic) throws IOException {

        // 1. Duplicate email check
        if (doctorRepository.existsByEmail(doctor.getEmail())) {
            throw new DuplicateLanguageException("Email already registered: " + doctor.getEmail());
        }

        // 2. Duplicate phone check
        if (doctor.getPhoneNumber() != null &&
                doctorRepository.existsByPhoneNumber(doctor.getPhoneNumber())) {
            throw new DuplicateLanguageException("Phone number already registered");
        }


//        }
       String profile= fileUploadUtilityClass.uploadImage(profilePic);
       doctor.setProfilePic(profile);
        // 4. Hash password
        doctor.setPassword(passwordEncoder.encode(doctor.getPassword()));

        // 5. Set role
        doctor.setRole(Role.DOCTOR);
        doctor.setStatus(Status.APPROVED);
        return doctorRepository.save(doctor);
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────
    public LoginResponse loginDoctor(LoginRequest request) {

        // 1. Find doctor by email
        Doctor doctor = doctorRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No doctor found with email: " + request.getEmail()));

        // 2. Verify password
        if (!passwordEncoder.matches(request.getPassword(), doctor.getPassword())) {
            throw new org.springframework.security.authentication
                    .BadCredentialsException("Invalid password");
        }

        // 3. Generate JWT token
        String token = authProvider.createToken(doctor.getEmail(), doctor.getRole());

        doctor.setLoginAt(LocalDateTime.now());
        doctorRepository.save(doctor);
        return new LoginResponse(
                token,
                doctor.getRole().name(),
                doctor.getEmail(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getLoginAt(),
                doctor.getId()
        );
    }
    
    public Doctor getLoggedInUser() {
        String email = getLoggedInUserEmail();

        if (email == null || email.isBlank()) {
            throw new ResourceNotFoundException("No authenticated user found");
        }

        return doctorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with email: " + email));
    }

    public String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder
                .getContext().getAuthentication();

        // ─── Not authenticated at all ─────────────────────────────────────────────
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResourceNotFoundException("User is not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
 // ─── UPDATE PROFILE IMAGE ──────────────────────────────────────────────────
    public Doctor updateProfileImage(Long id, MultipartFile profileImage) throws Exception {

        // 1. Find patient
    	Doctor patient = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        // 2. Check logged in user is same patient
    	Doctor loggedIn = getLoggedInUser();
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
        patient.setProfilePic(profileImagePath);

        return doctorRepository.save(patient);
    }

    // ─── DELETE PROFILE IMAGE ──────────────────────────────────────────────────
    public Doctor deleteProfileImage(Long id) {

        // 1. Find patient
    	Doctor patient = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        // 2. Check logged in user is same patient
    	Doctor loggedIn = getLoggedInUser();
        if (!loggedIn.getId().equals(id)) {
            throw new RuntimeException("You can only delete your own profile image");
        }

        // 3. Check image exists
        if (patient.getProfilePic() == null || patient.getProfilePic().isBlank()) {
            throw new RuntimeException("No profile image found to delete");
        }

        // 4. Remove image path
        patient.setProfilePic(null);

        return doctorRepository.save(patient);
    }
    @Autowired
    private AdditionalInformationRepository repository;

    public List<AdditionalInformation> searchDoctors(
            String city,
            String specialistName,
            LocalTime startTime) {

        try {
            List<AdditionalInformation> result =
                    repository.findDoctors(city, specialistName, startTime);

            if (result == null || result.isEmpty()) {
                throw new RuntimeException("No doctors found for given criteria");
            }

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Error while searching doctors", e);
        }
    }
    
    
    public List<AdditionalInformation> searchDoctorsInCity(String city) {

        try {
            List<AdditionalInformation> result =
                    repository.findDoctorsInCity(city);

            if (result == null || result.isEmpty()) {
                throw new RuntimeException("No doctors found in city: " + city);
            }

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Error while searching doctors in city: " + city, e);
        }
    }
}