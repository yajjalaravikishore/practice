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
import com.pharmacy.Enum.Status;
import com.pharmacy.configuration.UserAuthenticationProvider;
import com.pharmacy.dto.LoginRequest;
import com.pharmacy.dto.LoginResponse;
import com.pharmacy.dto.PatientRegistrationDto;
import com.pharmacy.entity.Patient;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.PatientRepository;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FileUploadUtilityClass fileUploadUtilityClass;

    @Autowired
    private UserAuthenticationProvider userAuthenticationProvider;

    // ─── REGISTER ─────────────────────────────────────────────────────────────
    public Patient savePatient(PatientRegistrationDto dto) throws Exception {

        // 1. Validate email
        if (!isValidEmail(dto.getEmailAddress())) {
            throw new RuntimeException("Email is invalid");
        }

        // 2. Check email exists
        if (patientRepository.existsByEmailAddress(dto.getEmailAddress())) {
            throw new RuntimeException("Email already registered");
        }

        // 3. Validate phone
        if (!isValidPhone(dto.getPhoneNumber())) {
            throw new RuntimeException("Enter valid 10-digit phone number starting with 6-9");
        }

        // 4. Check phone exists
        if (patientRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new RuntimeException("Phone number already registered");
        }

        // 5. Validate password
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

        // 7. Upload files
        String profileImagePath = null;
        if (dto.getProfileImage() != null && !dto.getProfileImage().isEmpty()) {
            profileImagePath = fileUploadUtilityClass.uploadImage(dto.getProfileImage());
        }

        String filePath = null;
        if (dto.getFile() != null && !dto.getFile().isEmpty()) {
            filePath = fileUploadUtilityClass.uploadImage(dto.getFile());
        }

        // 8. Build entity
        Patient patient = new Patient();
        patient.setFirstName(dto.getFirstName());
        patient.setLastName(dto.getLastName());
        patient.setDepartment(dto.getDepartment());
        patient.setLanguage(dto.getLanguage());
        patient.setBloodgroup(dto.getBloodgroup());
        patient.setEmergencyContactNumber(dto.getEmergencyContactNumber());
        patient.setPhoneNumber(dto.getPhoneNumber());
        patient.setEmailAddress(dto.getEmailAddress());
        patient.setDob(dto.getDob());
        patient.setDiseaseStartDate(dto.getDiseaseStartDate());
        patient.setGender(dto.getGender());
        patient.setCurrentMedications(dto.getCurrentMedications());
        patient.setAddress(dto.getAddress());
        patient.setReasonForConsultation(dto.getReasonForConsultation());
        patient.setProfileImage(profileImagePath);
        patient.setFile(filePath);
        patient.setRole(Role.PATIENT);
        patient.setStatus(Status.APPROVED);
        patient.setActive(true);

        // 9. Encode password only ✅
        patient.setPassword(passwordEncoder.encode(dto.getPassword()));

        return patientRepository.save(patient);
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────
    public LoginResponse loginPatient(LoginRequest request) {  // ✅ public

        // 1. Find patient by email
        Patient patient = patientRepository.findByEmailAddress(request.getEmail())
                .orElseThrow(() -> new RuntimeException(
                        "No patient found with email: " + request.getEmail()));

        // 2. Check active
        if (!patient.isActive()) {
            throw new RuntimeException("Patient account is deactivated");
        }

        // 3. ✅ Verify password correctly
        if (!passwordEncoder.matches(request.getPassword(), patient.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // 4. Generate token
        String token = userAuthenticationProvider.createToken(
                patient.getEmailAddress(),
                patient.getRole()
        );

        // 5. Update last login
        patient.setLogindAt(LocalDateTime.now());
        patientRepository.save(patient);

        // 6. Return response
        return new LoginResponse(
                token,
                patient.getRole().name(),
                patient.getEmailAddress(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getLogindAt(),
                patient.getId()
        );
    }

    // ─── GET LOGGED IN PATIENT ────────────────────────────────────────────────
    public Patient getLoggedInPatient() {
        String email = getLoggedInPatientEmail();
        return patientRepository.findByEmailAddress(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with email: " + email));
    }

    public String getLoggedInPatientEmail() {
        Authentication authentication = SecurityContextHolder
                .getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResourceNotFoundException("Patient is not authenticated");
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

    public boolean isValidPhone(String phone) {
        String regex = "^[6-9]\\d{9}$";
        return phone != null && phone.matches(regex);
    }
    
 // ─── UPDATE PROFILE IMAGE ──────────────────────────────────────────────────
    public Patient updateProfileImage(Long id, MultipartFile profileImage) throws Exception {

        // 1. Find patient
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        // 2. Check logged in user is same patient
        Patient loggedIn = getLoggedInPatient();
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

        return patientRepository.save(patient);
    }

    // ─── DELETE PROFILE IMAGE ──────────────────────────────────────────────────
    public Patient deleteProfileImage(Long id) {

        // 1. Find patient
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));

        // 2. Check logged in user is same patient
        Patient loggedIn = getLoggedInPatient();
        if (!loggedIn.getId().equals(id)) {
            throw new RuntimeException("You can only delete your own profile image");
        }

        // 3. Check image exists
        if (patient.getProfileImage() == null || patient.getProfileImage().isBlank()) {
            throw new RuntimeException("No profile image found to delete");
        }

        // 4. Remove image path
        patient.setProfileImage(null);

        return patientRepository.save(patient);
    }
}