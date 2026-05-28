package com.pharmacy.controller;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import com.pharmacy.dto.NurseRegistrationDto;
import com.pharmacy.entity.Nurse;
import com.pharmacy.entity.NurseAddress;
import com.pharmacy.repository.NurseAddressRepository;
import com.pharmacy.repository.NurseRepository;
import com.pharmacy.service.NurseService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth/nurse")
public class NurseRegistrationController {

    @Autowired
    private NurseService nurseService;
    @Autowired
    private NurseRepository nurseRepository;
    @Autowired
    private JavaMailSender javaMailSender;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private NurseAddressRepository nurseAddressRepository;
    // ─── REGISTER ────
    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<?> registerNurse(
            @RequestParam(value = "nurseId", required = false) String nurseId,
            @RequestParam(value = "firstName", required = false) String firstName,
            @RequestParam(value = "lastName", required = false) String lastName,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
            @RequestParam(value = "emailAddress", required = false) String emailAddress,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "reEnteredPassword", required = false) String reEnteredPassword,
            @RequestParam(value = "registrationNumber", required = false) String registrationNumber,
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "fees", required = false, defaultValue = "0.0") double fees,
            @RequestParam(value = "dob", required = false) LocalDate dob,
            @RequestParam(value = "gender", required = false) String gender,
            @RequestParam(value = "about", required = false) String about,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage
    ) {

        Map<String, String> errors = new LinkedHashMap<>();

        // ─── FIELD VALIDATIONS ─────────────────────

        if (nurseId == null || nurseId.trim().isEmpty()) {
            errors.put("nurseId", "Nurse Id is required");
        }

        if (firstName == null || firstName.trim().isEmpty()) {
            errors.put("firstName", "First name is required");
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            errors.put("lastName", "Last name is required");
        }

        if (department == null || department.trim().isEmpty()) {
            errors.put("department", "Department is required");
        }

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            errors.put("phoneNumber", "Phone number is required");
        }

        if (emailAddress == null || emailAddress.trim().isEmpty()) {
            errors.put("emailAddress", "Email is required");
        }

        if (password == null || password.trim().isEmpty()) {
            errors.put("password", "Password is required");
        }

        if (reEnteredPassword == null || reEnteredPassword.trim().isEmpty()) {
            errors.put("reEnteredPassword", "Confirm password is required");
        }

        if (registrationNumber == null || registrationNumber.trim().isEmpty()) {
            errors.put("registrationNumber", "Registration number is required");
        }

        if (dob == null) {
            errors.put("dob", "Date of birth is required");
        }

        if (gender == null || gender.trim().isEmpty()) {
            errors.put("gender", "Gender is required");
        }

        // ─── RETURN ERRORS ─────────────────────────

        if (!errors.isEmpty()) {

            Map<String, Object> response = new HashMap<>();
            response.put("status", 400);
            response.put("errors", errors);

            return ResponseEntity.badRequest().body(response);
        }
        
     // ─── FEES VALIDATION ─────────────────────

        if (fees < 0) {

            Map<String, Object> response = new LinkedHashMap<>();

            response.put("status", 400);
            response.put("error", "Validation Error");
            response.put("message","Fees cannot be negative. Please enter a valid amount.");

            return ResponseEntity.badRequest().body(response);
        }

        try {

            NurseRegistrationDto dto = new NurseRegistrationDto();

            dto.setNurseId(nurseId);
            dto.setFirstName(firstName);
            dto.setLastName(lastName);
            dto.setDepartment(department);
            dto.setPhoneNumber(phoneNumber);
            dto.setEmailAddress(emailAddress);
            dto.setPassword(password);
            dto.setReEnteredPassword(reEnteredPassword);
            dto.setRegistrationNumber(registrationNumber);
            dto.setLanguage(language);
            dto.setFees(fees);
            dto.setDob(dob);
            dto.setGender(gender);
            dto.setAbout(about);
            dto.setProfileImage(profileImage);

            Nurse saved = nurseService.registerNurse(dto);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(
                            "201",
                            "Nurse registered successfully",
                            saved.getId()));

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(
                            "400",
                            e.getMessage(),
                            null));

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>(
                            "500",
                            e.getMessage(),
                            null));
        }
    }
    // ─── LOGIN ───
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> loginNurse(
            @Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = nurseService.loginNurse(request);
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
    
    //---------------------Bugs-------------------------Ravi
    
    @GetMapping("/getAll")
    public ResponseEntity<?> getAll() {

        try {

            // Logged in nurse
            Nurse loginNurse = nurseService.getLoggedInNurse();

            // Role validation
            if (loginNurse == null || loginNurse.getRole() != Role.NURSE) {

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse<>(
                                "401",
                                "You are not authorized to view nurses",
                                null));
            }

            // Latest registration first
            List<Nurse> nurseList = nurseRepository.findAllByOrderByIdDesc();

            // Empty list check
            if (nurseList.isEmpty()) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(
                                "404",
                                "Data Not Found",
                                null));
            }

            // Success response
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>(
                            "200",
                            "Data Fetched Successfully",
                            nurseList));

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(
                            "500",
                            "An unexpected error occurred: " + e.getMessage(),
                            null));
        }
    }
    
    
    
    
    @GetMapping("/getById")
    public ResponseEntity<ApiResponse<?>> getById(
            @RequestParam Long id) {

        try {
        	
        	
            // Validate negative ID
            if (id <= 0) {

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new ApiResponse<>(
                                "400",
                                "ID should contain only positive numbers",
                                null));
            }

            // Logged in nurse
            Nurse loginNurse = nurseService.getLoggedInNurse();

            // Role validation
            if (loginNurse == null ||
                    loginNurse.getRole() != Role.NURSE) {

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse<>(
                                "401",
                                "You are not authorized to view nurses",
                                null));
            }

            // Find nurse by ID
            Optional<Nurse> nurse = nurseRepository.findById(id);

            // Data not found
            if (nurse.isEmpty()) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(
                                "404",
                                "Data Not Found",
                                null));
            }

            // Success response
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>(
                            "200",
                            "Data Fetched Successfully",
                            nurse.get()));

        } catch (Exception e) {

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(
                            "500",
                            "An unexpected error occurred: "
                                    + e.getMessage(),
                            null));
        }
    }
    @PostMapping("/forgotPassword")
    public ResponseEntity<?>forgotPassword(@RequestParam String emailAddress){
    	
    	if(emailAddress==null||emailAddress.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Must be Required",null));
    	}
    	if(!nurseService.isValidEmail(emailAddress)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Validation is Missing",null));
    	}
    	Optional<Nurse>nurse=nurseRepository.findByEmailAddress(emailAddress);
    	if(nurse.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("404","UnRegistered EMAIL",null));
    	}
    	Nurse doc=nurse.get();
    	 int resetCode = new Random().nextInt(900000) + 100000;
         String token = String.valueOf(resetCode);
         doc.setResetPasswordToken(token);
         doc.setResetPasswordTokenExpirey(LocalDateTime.now().plus(10, ChronoUnit.MINUTES));
         nurseRepository.save(doc);
      //─── 5. Send Email ───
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
        // Store validation errors
        Map<String, String> errors = new LinkedHashMap<>();

        // Email Validation
        if (emailAddress == null || emailAddress.trim().isEmpty()) {
            errors.put("emailAddress", "Email is required");
        }

        // OTP Validation
        if (code == null || code.trim().isEmpty()) {
            errors.put("otp", "OTP is required");
        }

        // Password Validation
        if (password == null || password.trim().isEmpty()) {
            errors.put("password", "Password is required");
        }

        // Confirm Password Validation
        if (reEnterPassword == null || reEnterPassword.trim().isEmpty()) {
            errors.put("resetpassword", "resetPassword is required");
        }

        // Return all empty field errors together
        if (!errors.isEmpty()) {

        	Map<String, Object> response = new HashMap<>();
            response.put("status", 400);
            response.put("errors", errors);

            return ResponseEntity.badRequest().body(response);
        }
        
    	if(!nurseService.isValidEmail(emailAddress)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Validation is Missing",null));
    	}
    	Optional<Nurse>nurse=nurseRepository.findByEmailAddress(emailAddress);
    	if(nurse.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.NOT_FOUND)
    				.body(new ApiResponse<>("400","Data Not Found",null));
    	}
    	Nurse doc=nurse.get();
    	
    	if(!doc.getResetPasswordToken().equals(code)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Please Enter Correct OTP",null));
    	}
    	if (doc.getResetPasswordTokenExpirey().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400",
                            "OTP has expired. Please request a new one", null));
        }
    	if (!nurseService.isValidPassword(password)) {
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
    	nurseRepository.save(doc);
    	return ResponseEntity.status(HttpStatus.OK)
    			.body(new ApiResponse<>("200","Successfully Password updated", null));
    }
 // ───UPDATE PROFILE IMAGE────
    @PutMapping(value = "/update/profileImage", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse<?>> updateProfileImage(
    		@RequestParam Long id,
            @RequestParam("profileImage") MultipartFile profileImage
             ){
        try {
            Nurse nurse = nurseService.updateProfileImage(id, profileImage);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>("200", "Profile image updated successfully", nurse.getProfileImage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }

    
      //──DELETE PROFILE IMAGE──
    @DeleteMapping("/delete/profileImage")
    public ResponseEntity<ApiResponse<?>> deleteProfileImage(@RequestParam Long id) {
        try {
        	nurseService.deleteProfileImage(id);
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
    @GetMapping("/getByDepartment")
    public ResponseEntity<?>getByDepartmentWise(@RequestParam String departmentName){
    	
    	List<Nurse>nurse=nurseRepository.findByDepartment(departmentName);
    	try {
    	if(nurse.isEmpty()) {
    		 return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                     .body(new ApiResponse<>("400","Data Not Found",nurse));
    	}
    	return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>("200","Data Successfully Fetched",nurse));
    	}catch(Exception e) {
    		 return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                     .body(new ApiResponse<>("500","Internal Server ",nurse));
    	}
    }
    @GetMapping("/getNurseCount")
    public ResponseEntity<?>getCount(){
    	
    	Long count=nurseRepository.count();
    	
    	return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>("200","Nurse's count",count));
    }
    @PostMapping("/addNurseAddress")
    public ResponseEntity<?> addNurseAddress( @RequestParam String address, @RequestParam String city,
        @RequestParam String state, @RequestParam String country){
    	
    	  // ───Null/Empty Validation───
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
        // ───Get Logged In Nurse───
        Nurse loggedInUser = nurseService.getLoggedInNurse();

        // ───FIX:Check NURSE role, not DOCTOR ────
        if (loggedInUser.getRole() != Role.NURSE) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse<>("403",
                            "Only NURSE role can add nurse address", null));
        }

    	Nurse nurse = nurseRepository.findById(loggedInUser.getId()).orElseThrow(()-> new RuntimeException("Nurse not found"));
    	NurseAddress nurseAdd = new NurseAddress();
    	nurseAdd.setNurse(nurse);
    	nurseAdd.setAddress(address);
    	nurseAdd.setCountry(country);
    	nurseAdd.setState(state);
    	nurseAdd.setCity(city);
    	
    	nurseAddressRepository.save(nurseAdd);
    	
    	return ResponseEntity.ok("nurse details saved successfully");
    } 
    
    @GetMapping("/getNurseAddress")
    public ResponseEntity<?> getNurseAddress(@RequestParam Long nurseId){
    	try {
    		List<NurseAddress> addresses = nurseAddressRepository.findByNurseId(nurseId);
    		if(addresses.isEmpty()) {
    			return ResponseEntity.ok("no address found with this nurse");
    		}
    		return ResponseEntity.ok(addresses);
    	}
    	catch(Exception e) {
    		 e.printStackTrace();
             return ResponseEntity.status(500).body("Error fetching address");
    	}
    }
}