package com.pharmacy.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pharmacy.Enum.Role;
import com.pharmacy.dto.ApiResponse;
import com.pharmacy.dto.LoginRequest;
import com.pharmacy.dto.LoginResponse;
import com.pharmacy.entity.AdditionalInformation;
import com.pharmacy.entity.Doctor;
import com.pharmacy.entity.DoctorAddress;
import com.pharmacy.repository.DoctorAddressRepository;
import com.pharmacy.repository.DoctorRepository;
import com.pharmacy.service.DoctorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth/doctor")
public class DoctorController {

	@Autowired
    private  PasswordEncoder passwordEncoder;

    @Autowired
    private DoctorService doctorService;
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @Autowired
    private JavaMailSender javaMailSender;
    
    @Autowired
    private DoctorAddressRepository doctorAddressRepository;


    DoctorController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }


    // ─── REGISTER (Multipart) ─────────────────────────────────────────────────
    @PostMapping(value = "/register",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Doctor>> registerDoctor(

            @RequestPart(value = "profilePic", required = false)
            MultipartFile profilePic,

            // ─── All fields as @RequestParam ──────────────────────────────
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String reEnteredPassword,
            @RequestParam(required = false) String doctorId,
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) String specialistName,
            @RequestParam(required = false) Double fees,
            @RequestParam(required = false) Long phoneNumber,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dob,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String languages,
            @RequestParam(required = false) String registrationNumber,
            @RequestParam(required = false) String about,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city

    ) throws IOException {

        // ─── Build Doctor object from params ──────────────────────────────
        Doctor doctor = new Doctor();
        doctor.setFirstName(firstName);
        doctor.setLastName(lastName);
        doctor.setEmail(email);
        doctor.setPassword(password);
        doctor.setReEnterpassword(reEnteredPassword);
        doctor.setDoctorId(doctorId);
        doctor.setDepartmentName(departmentName);
        doctor.setSpecialistName(specialistName);
        doctor.setFees(fees);
        doctor.setPhoneNumber(phoneNumber);
        doctor.setDob(dob);
        doctor.setGender(gender);
        doctor.setLanguages(languages);
        doctor.setRegistrationNumber(registrationNumber);
        doctor.setAbout(about);
        doctor.setAddress(address);
        doctor.setCountry(country);
        doctor.setState(state);
        doctor.setCity(city);
        doctor.setRegistedAt(LocalDateTime.now());
        

        Doctor saved = doctorService.registerDoctor(doctor, profilePic);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>("201", "Doctor registered successfully", saved));
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> loginDoctor(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = doctorService.loginDoctor(request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ApiResponse<>("200", "Login successful", response));
    }
    @PostMapping("/forgotPassword")
    public ResponseEntity<?>forgotPassword(@RequestParam String email){
    	
    	if(email==null||email.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Must be Required",null));
    	}
    	if(!isValidEmail(email)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Validation is Missing",null));
    	}
    	Optional<Doctor>doctor=doctorRepository.findByEmail(email);
    	if(doctor.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Data Not Found",null));
    	}
    	Doctor doc=doctor.get();
    	 int resetCode = new Random().nextInt(900000) + 100000;
         String token = String.valueOf(resetCode);
         doc.setResetPasswordToken(token);
         doc.setResetPasswordTokenExpirey(LocalDateTime.now().plus(10, ChronoUnit.MINUTES));
         doctorRepository.save(doc);
      // ─── 5. Send Email ────────────────────────────────────────────────────
         SimpleMailMessage message = new SimpleMailMessage();
         message.setTo(doc.getEmail());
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
    public ResponseEntity<?>resetPassword(@RequestParam String email,@RequestParam String code,@RequestParam String password,@RequestParam String reEnterPassword){
    	if(email==null||email.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Must be Required",null));
    	}
    	if(!isValidEmail(email)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Email Validation is Missing",null));
    	}
    	Optional<Doctor>doctor=doctorRepository.findByEmail(email);
    	if(doctor.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Data Not Found",null));
    	}
    	Doctor doc=doctor.get();
    	
    	if(!doc.getResetPasswordToken().equals(code)) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
    				.body(new ApiResponse<>("400","Reset Password Token is MissMatch",null));
    	}
    	if (doc.getResetPasswordTokenExpirey().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400",
                            "OTP has expired. Please request a new one", null));
        }
    	if (!isValidPassword(password)) {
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
    	doctorRepository.save(doc);
    	return ResponseEntity.status(HttpStatus.OK)
    			.body(new ApiResponse<>("200","Successfully Password updated", null));
    	
    }
    @GetMapping("/getAll")
    public ResponseEntity<?>getAllDoctore(){
    	
        Doctor loggedInUser = doctorService.getLoggedInUser();

    	
    	   if (loggedInUser == null || loggedInUser.getRole()!=Role.DOCTOR) {
               throw new RuntimeException("You are not authorized to view saved candidates.");
           }
    	   
    	   List<Doctor>doctor=doctorRepository.findAll();
    	   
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
    	
        Doctor loggedInUser = doctorService.getLoggedInUser();

    	
    	   if (loggedInUser == null || loggedInUser.getRole()!=Role.DOCTOR) {
               throw new RuntimeException("You are not authorized to view saved candidates.");
           }
    	   
    	   Optional<Doctor>doctor=doctorRepository.findById(id);
    	   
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
        	Doctor updated = doctorService.updateProfileImage(id, profileImage);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new ApiResponse<>("200", "Profile image updated successfully", updated.getProfilePic()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>("400", e.getMessage(), null));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("500", "Error: " + e.getMessage(), null));
        }
    }
    @PostMapping(value = "/update",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Doctor>> updateDoctor(

            @RequestParam Long doctorId,

            @RequestPart(value = "profilePic", required = false)
            MultipartFile profilePic,

            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) String specialistName,
            @RequestParam(required = false) Double fees,
            @RequestParam(required = false) Long phoneNumber,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dob,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String languages,
            @RequestParam(required = false) String registrationNumber,
            @RequestParam(required = false) String about,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city

    ) throws IOException {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found with doctorId: " + doctorId));

        // ─── update only non-null fields ─────────────────────────────
        if (firstName != null) doctor.setFirstName(firstName);
        if (lastName != null) doctor.setLastName(lastName);
        if (email != null) doctor.setEmail(email);
        if (departmentName != null) doctor.setDepartmentName(departmentName);
        if (specialistName != null) doctor.setSpecialistName(specialistName);
        if (fees != null) doctor.setFees(fees);
        if (phoneNumber != null) doctor.setPhoneNumber(phoneNumber);
        if (dob != null) doctor.setDob(dob);
        if (gender != null) doctor.setGender(gender);
        if (languages != null) doctor.setLanguages(languages);
        if (registrationNumber != null) doctor.setRegistrationNumber(registrationNumber);
        if (about != null) doctor.setAbout(about);
        if (address != null) doctor.setAddress(address);
        if (country != null) doctor.setCountry(country);
        if (state != null) doctor.setState(state);
        if (city != null) doctor.setCity(city);

        Doctor updated = doctorService.registerDoctor(doctor, profilePic);

        return ResponseEntity
                .ok(new ApiResponse<>("200", "Doctor updated successfully", updated));
    }
    // ─── DELETE PROFILE IMAGE ──────────────────────────────────────────────────
    @DeleteMapping("/delete/profileImage")
    public ResponseEntity<ApiResponse<?>> deleteProfileImage(@RequestParam Long id) {
        try {
        	doctorService.deleteProfileImage(id);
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
    private boolean isValidEmail(String email) {
        String regex = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$";
        return email != null && email.matches(regex);
    }

    private boolean isValidPassword(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        return password != null && password.matches(regex);
    }
    
    @GetMapping("/getByDepartment")
    public ResponseEntity<?>getByDepartmentWise(@RequestParam String departmentName){
    	
    	List<Doctor>doctor=doctorRepository.findByDepartmentName(departmentName);
    	try {
    	if(doctor.isEmpty()) {
    		 return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                     .body(new ApiResponse<>("400","Data Not Found",doctor));
    	}
    	return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>("200","Data Successfully Fetched",doctor));
    	}catch(Exception e) {
    		 return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                     .body(new ApiResponse<>("500","Internal Server ",doctor));
    	}
    }
    @GetMapping("/getDoctorCount")
    public ResponseEntity<?>getCount(){
    	
    	Long count=doctorRepository.count();
 	   List<Doctor>doctor=doctorRepository.findAll();
       Long femaleDoctorCount=doctor.stream().filter(female->female.getGender().equalsIgnoreCase("Female")).count();
       Long maleDoctorCount=doctor.stream().filter(female->female.getGender().equalsIgnoreCase("Male")).count();

       Map<String,Object>map=new LinkedHashMap<>();
       map.put("totalCount", count);
       map.put("femaleDoctorCount", femaleDoctorCount);
       map.put("maleDoctorCount", maleDoctorCount);
    	
    	return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>("200","Doctor's count",map));
    }
    @PostMapping("/addDoctorAddress")
    public ResponseEntity<?> addDoctorAddress(@RequestParam String address, @RequestParam String city,
        @RequestParam String state, @RequestParam String country){
    	
    	 Doctor loggedInUser = doctorService.getLoggedInUser();

     	
  	   if (loggedInUser == null || loggedInUser.getRole()!=Role.DOCTOR) {
             throw new RuntimeException("You are not authorized to view saved candidates.");
         }
    	
    	Doctor doctor = doctorRepository.findById(loggedInUser.getId()).orElseThrow(()-> new RuntimeException("Doctor not found"));
    	DoctorAddress docAdd = new DoctorAddress();
    	docAdd.setDoctor(doctor);
    	docAdd.setAddress(address);
    	docAdd.setCountry(country);
    	docAdd.setState(state);
    	docAdd.setCity(city);
    	
    	doctorAddressRepository.save(docAdd);
    	
    	return ResponseEntity.ok("address saved successfully");
    }
    
    @GetMapping("/getDoctorAddress")
    public ResponseEntity<?> getDoctorAddress(@RequestParam Long doctorId){
    	try {
    		List<DoctorAddress> addresses = doctorAddressRepository.findByDoctorId(doctorId);
    		if (addresses.isEmpty()) {
    	         return ResponseEntity.ok("No address found for this doctor");
    	    }

    	   return ResponseEntity.ok(addresses);
    	}
    	catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error fetching address");
        }
    }
    @GetMapping("/findDcoctorInEasySteps")
    public List<AdditionalInformation> searchDoctors(
    		 @RequestParam String city,
             @RequestParam String specialistName,
             @RequestParam
             @DateTimeFormat(pattern = "HH:mm")
             LocalTime startTime
          ){
    	     return doctorService.searchDoctors(
                  city,
                  specialistName,
                  startTime
           );
    }
    @GetMapping("/findDcoctorInCity")
    public List<AdditionalInformation> searchDoctorsInCity(
    		 @RequestParam String city) {

    	  return doctorService.searchDoctorsInCity(
                  city );
    }
}