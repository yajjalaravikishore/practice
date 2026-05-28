package com.pharmacy.controller;

import com.pharmacy.Enum.Role;
import com.pharmacy.dto.ApiResponse;
import com.pharmacy.dto.LoginRequest;
import com.pharmacy.dto.LoginResponse;
import com.pharmacy.dto.PatientRegistrationDto;
import com.pharmacy.entity.Nurse;
import com.pharmacy.entity.Patient;
import com.pharmacy.repository.PatientRepository;
import com.pharmacy.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/auth/patient")
public class PatientRegistrationController {

    @Autowired
    private PatientService patientService;
    
    @Autowired
    private PatientRepository patientRepository;
    
    @Autowired
    private JavaMailSender javaMailSender;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    // ─── REGISTER ─────────────────────────────────────────────────────────────
    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<?>> registerPatient(
            @RequestParam("firstName")                                          String firstName,
            @RequestParam("lastName")                                           String lastName,
            @RequestParam("phoneNumber")                                        String phoneNumber,
            @RequestParam("emailAddress")                                       String emailAddress,
            @RequestParam("password")                                           String password,
            @RequestParam("reEnteredPassword")                                  String reEnteredPassword,
            @RequestParam(value = "department",             required = false)   String department,
            @RequestParam(value = "language",               required = false)   String language,
            @RequestParam(value = "bloodgroup",             required = false)   String bloodgroup,
            @RequestParam(value = "emergencyContactNumber", required = false)   String emergencyContactNumber,
            @RequestParam(value = "dob",                    required = false)   String dob,
            @RequestParam(value = "diseaseStartDate",       required = false)   String diseaseStartDate,
            @RequestParam(value = "gender",                 required = false)   String gender,
            @RequestParam(value = "currentMedications",     required = false)   String currentMedications,
            @RequestParam(value = "address",                required = false)   String address,
            @RequestParam(value = "reasonForConsultation",  required = false)   String reasonForConsultation,
            @RequestParam(value = "profileImage",           required = false)   MultipartFile profileImage,
            @RequestParam(value = "file",                   required = false)   MultipartFile file
    ) {
        try {
            PatientRegistrationDto dto = new PatientRegistrationDto();
            dto.setFirstName(firstName);
            dto.setLastName(lastName);
            dto.setPhoneNumber(phoneNumber);
            dto.setEmailAddress(emailAddress);
            dto.setPassword(password);
            dto.setReEnteredPassword(reEnteredPassword);
            dto.setDepartment(department);
            dto.setLanguage(language);
            dto.setBloodgroup(bloodgroup);
            dto.setEmergencyContactNumber(emergencyContactNumber);
            dto.setGender(gender);
            dto.setCurrentMedications(currentMedications);
            dto.setAddress(address);
            dto.setReasonForConsultation(reasonForConsultation);
            dto.setProfileImage(profileImage);
            dto.setFile(file);

            // Convert String dates to LocalDate
            if (dob != null && !dob.isEmpty()) {
                dto.setDob(LocalDate.parse(dob));
            }
            if (diseaseStartDate != null && !diseaseStartDate.isEmpty()) {
                dto.setDiseaseStartDate(LocalDate.parse(diseaseStartDate));
            }

            Patient saved = patientService.savePatient(dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>("201", "Patient registered successfully", saved.getId()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> loginPatient(
            @Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = patientService.loginPatient(request);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>("200", "Login successful", response));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }
    
    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<?>> getAll() {
        try {
            // ✅ Step 1: Get logged in patient
            Patient loggedInPatient = patientService.getLoggedInPatient();

            // ✅ Step 2: Check correct role - PATIENT not NURSE
            if (loggedInPatient == null || loggedInPatient.getRole() != Role.PATIENT) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse<>("403", "You are not authorized to view this data", null));
            }

            // ✅ Step 3: Fetch all patients
            List<Patient> patients = patientRepository.findAll();

            if (patients.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>("404", "No patients found", null));
            }

            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>("200", "Data fetched successfully", patients));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>("401", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }
    @GetMapping("/getById")
    public ResponseEntity<ApiResponse<?>> getById(@RequestParam Long id) {
        try {
            // ✅ Step 1: Get logged in patient
            Patient loggedInPatient = patientService.getLoggedInPatient();

            // ✅ Step 2: Check correct role - PATIENT not NURSE
            if (loggedInPatient == null || loggedInPatient.getRole() != Role.PATIENT) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse<>("403", "You are not authorized to view this data", null));
            }

            // ✅ Step 3: Fetch all patients
            Optional<Patient> patients = patientRepository.findById(id);

            if (patients.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>("404", "No patients found", null));
            }

            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>("200", "Data fetched successfully", patients.get()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>("401", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }
    @PostMapping("/forgotPassword")
    public ResponseEntity<?>forgotPassword(@RequestParam String emailAddress){
    	
    	if(emailAddress==null||emailAddress.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Must be Required",null));
    	}
    	if(!patientService.isValidEmail(emailAddress)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Validation is Missing",null));
    	}
    	Optional<Patient>patient=patientRepository.findByEmailAddress(emailAddress);
    	if(patient.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Data Not Found",null));
    	}
    	Patient doc=patient.get();
    	 int resetCode = new Random().nextInt(900000) + 100000;
         String token = String.valueOf(resetCode);
         doc.setResetPasswordToken(token);
         doc.setResetPasswordTokenExpirey(LocalDateTime.now().plus(10, ChronoUnit.MINUTES));
         patientRepository.save(doc);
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
    	if(!patientService.isValidEmail(emailAddress)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Validation is Missing",null));
    	}
    	Optional<Patient>patient=patientRepository.findByEmailAddress(emailAddress);
    	if(patient.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Data Not Found",null));
    	}
    	Patient doc=patient.get();
    	
    	if(!doc.getResetPasswordToken().equals(code)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Reset Password Token is MissMatch",null));
    	}
    	if (doc.getResetPasswordTokenExpirey().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400",
                            "OTP has expired. Please request a new one", null));
        }
    	if (!patientService.isValidPassword(password)) {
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
    	patientRepository.save(doc);
    	return ResponseEntity.status(HttpStatus.OK)
    			.body(new ApiResponse<>("200","Successfully Password updated", null));
    	
    }
 // ─── UPDATE PROFILE IMAGE ──────────────────────────────────────────────────
    @PutMapping(value = "/update/profileImage", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<?>> updateProfileImage(
    		@RequestParam Long id,
            @RequestParam("profileImage") MultipartFile profileImage
    ) {
        try {
            Patient updated = patientService.updateProfileImage(id, profileImage);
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
    @PutMapping(value = "/updatePatient", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<?>> updatePatient(

            @RequestParam Long patientId,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String emailAddress,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String bloodgroup,
            @RequestParam(required = false) String emergencyContactNumber,
            @RequestParam(required = false) String dob,
            @RequestParam(required = false) String diseaseStartDate,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String currentMedications,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String reasonForConsultation,
            @RequestParam(required = false) MultipartFile profileImage,
            @RequestParam(required = false) MultipartFile file
             ) {
        try {

            Patient patient = patientRepository.findById(patientId)
                    .orElseThrow(() -> new RuntimeException("Patient not found"));

            // ─── UPDATE ONLY IF VALUE IS PROVIDED ───
            if (firstName != null) patient.setFirstName(firstName);
            if (lastName != null) patient.setLastName(lastName);
            if (phoneNumber != null) patient.setPhoneNumber(phoneNumber);
            if (emailAddress != null) patient.setEmailAddress(emailAddress);

            if (department != null) patient.setDepartment(department);
            if (language != null) patient.setLanguage(language);
            if (bloodgroup != null) patient.setBloodgroup(bloodgroup);
            if (emergencyContactNumber != null) patient.setEmergencyContactNumber(emergencyContactNumber);
            if (gender != null) patient.setGender(gender);
            if (currentMedications != null) patient.setCurrentMedications(currentMedications);
            if (address != null) patient.setAddress(address);
            if (reasonForConsultation != null) patient.setReasonForConsultation(reasonForConsultation);

            if (dob != null) patient.setDob(LocalDate.parse(dob));
            if (diseaseStartDate != null) patient.setDiseaseStartDate(LocalDate.parse(diseaseStartDate));

            if (profileImage != null && !profileImage.isEmpty()) {
                patient.setProfileImage(profileImage.getBytes().toString());
            }

            if (file != null && !file.isEmpty()) {
                patient.setFile(file.getBytes().toString());
            }

            Patient updated = patientRepository.save(patient);

            return ResponseEntity.ok(
                    new ApiResponse<>("200", "Patient updated successfully", updated.getId())
            );

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", e.getMessage(), null));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }

    // ─── DELETE PROFILE IMAGE ──────────────────────────────────────────────────
    @DeleteMapping("/delete/profileImage")
    public ResponseEntity<ApiResponse<?>> deleteProfileImage(@RequestParam Long id) {
        try {
            patientService.deleteProfileImage(id);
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
    @GetMapping("/getPatientCount")
    public ResponseEntity<?>getCount(){
    	
    	Long count=patientRepository.count();
    	
    	return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>("200","Patient count",count));
    }
}