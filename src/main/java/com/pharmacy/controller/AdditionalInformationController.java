package com.pharmacy.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.pharmacy.entity.AdditionalInformation;
import com.pharmacy.entity.Doctor;
import com.pharmacy.entity.Socialmedia;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.repository.AdditionalInformationRepository;
import com.pharmacy.repository.DoctorRepository;
import com.pharmacy.repository.SocialmediaRepository;
import com.pharmacy.service.AdditionalInformationService;

@RestController
@RequestMapping("/api/auth/addInfo")
public class AdditionalInformationController {

	 @Autowired
	 private AdditionalInformationService service;
	 
	 @Autowired
	 private AdditionalInformationRepository additionalInformationRepository;
	 
	 @Autowired
	 private DoctorRepository doctorRepository;
	 
	 @Autowired
	 private SocialmediaRepository socialmediaRepository;
	 
	 @Autowired
	 private FileUploadUtilityClass fileUploadUtilityClass;
	 
	 // ADD ADDITIONAL INFO
	@PostMapping("/addAddInfo")
	public AdditionalInformation addAdditionalInfo(@RequestParam Long doctorId,
            @RequestParam String shiftType,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime,
            @RequestParam Double consultDuration,
            
            @RequestParam String instituteName,
            @RequestParam String qualification,         
            @RequestParam LocalDate eduStartYear,
            @RequestParam LocalDate eduEndYear,
            @RequestParam Double courseDuration,
            @RequestParam Double percentage,
            
            @RequestParam String medicalLicenseNumber,
            @RequestParam String licenseIssuingAuthority,
            @RequestParam String licenseType,
            @RequestParam LocalDate licExpirationDate,
            @RequestParam MultipartFile verficationDocuments,
            
            @RequestParam Long aadharNumber,
			@RequestParam String panCard,
			@RequestParam String otherDocuments,
			@RequestParam MultipartFile uploadAadhar,
			@RequestParam MultipartFile uploadPAN,
			@RequestParam MultipartFile uploadOtherDocs,
			
			@RequestParam String hospitalName,
			@RequestParam Double noOfYears,
			@RequestParam LocalDate expStartDate,
			@RequestParam LocalDate expEndDate,
			@RequestParam String mode,
			@RequestParam double fee
			
           
    ) {
//			String verficationDocumentsFile = verficationDocuments.getOriginalFilename();
//			String aadharFileName = uploadAadhar.getOriginalFilename();
//		 	String panFileName = uploadPAN.getOriginalFilename();
//		    String uploadOtherDocsFile = uploadOtherDocs.getOriginalFilename();

        AdditionalInformation info = new AdditionalInformation();

        info.setShiftType(shiftType);
        info.setStartTime(startTime);
        info.setEndTime(endTime);
        info.setConsultDuration(consultDuration);
        
        info.setInstituteName(instituteName);
        info.setQualification(qualification);
        info.setEduStartYear(eduStartYear);
        info.setEduEndYear(eduEndYear);
        info.setCourseDuration(courseDuration);
        info.setPercentage(percentage);
        
        info.setMedicalLicenseNumber(medicalLicenseNumber);
        info.setLicenseIssuingAuthority(licenseIssuingAuthority);
        info.setMedicalLicenseNumber(medicalLicenseNumber);
        info.setLicenseType(licenseType);
        info.setLicExpirationDate(licExpirationDate);
        try {
			info.setVerficationDocuments(fileUploadUtilityClass.uploadImage(verficationDocuments));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
      // = fileUploadUtilityClass.uploadImage(verficationDocuments);
        
        info.setAadharNumber(aadharNumber);
        info.setPanCard(panCard);
        info.setOtherDocuments(otherDocuments);
        try {
			info.setUploadAadhar(fileUploadUtilityClass.uploadImage(uploadAadhar));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        try {
			info.setUploadPAN(fileUploadUtilityClass.uploadImage(uploadPAN));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        try {
			info.setUploadOtherDocs(fileUploadUtilityClass.uploadImage(uploadOtherDocs));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        
        info.setHospitalName(hospitalName);
        info.setNoOfYears(noOfYears);
        info.setExpStartDate(expStartDate);
        info.setExpEndDate(expEndDate);
        info.setMode(mode);
        info.setFee(fee);
        
        return service.saveAdditionalInfo(doctorId, info);
    }

    // GET DETAILS BY DOCTOR ID
    @GetMapping("/getByDoctorId")
    public AdditionalInformation getByDoctorId(
            @RequestParam Long doctorId) {

        return service.getByDoctorId(doctorId);
    }

    // UPDATE ADDITIONAL INFO USING DOCTOR ID
    @PutMapping("/updateAdditionalInfo")
    public AdditionalInformation updateAdditionalInfo(

            @RequestParam Long doctorId,

            @RequestParam String shiftType,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime,
            @RequestParam Double consultDuration,

            @RequestParam String instituteName,
            @RequestParam String qualification,
            @RequestParam LocalDate eduStartYear,
            @RequestParam LocalDate eduEndYear,
            @RequestParam Double courseDuration,
            @RequestParam Double percentage,

            @RequestParam String medicalLicenseNumber,
            @RequestParam String licenseIssuingAuthority,
            @RequestParam String licenseType,
            @RequestParam LocalDate licExpirationDate,

            @RequestParam MultipartFile verficationDocuments,

            @RequestParam Long aadharNumber,
            @RequestParam String panCard,
            @RequestParam String otherDocuments,

            @RequestParam MultipartFile uploadAadhar,
            @RequestParam MultipartFile uploadPAN,
            @RequestParam MultipartFile uploadOtherDocs,

            @RequestParam String hospitalName,
            @RequestParam Double noOfYears,
            @RequestParam LocalDate expStartDate,
            @RequestParam LocalDate expEndDate,
            @RequestParam String mode,
            @RequestParam double fee

    ) {

        String verficationDocumentsFile =
                verficationDocuments.getOriginalFilename();

        String aadharFileName =
                uploadAadhar.getOriginalFilename();

        String panFileName =
                uploadPAN.getOriginalFilename();

        String uploadOtherDocsFile =
                uploadOtherDocs.getOriginalFilename();

        AdditionalInformation info = new AdditionalInformation();

        info.setShiftType(shiftType);
        info.setStartTime(startTime);
        info.setEndTime(endTime);
        info.setConsultDuration(consultDuration);

        info.setInstituteName(instituteName);
        info.setQualification(qualification);
        info.setEduStartYear(eduStartYear);
        info.setEduEndYear(eduEndYear);
        info.setCourseDuration(courseDuration);
        info.setPercentage(percentage);
        
        info.setMedicalLicenseNumber(medicalLicenseNumber);
        info.setLicenseIssuingAuthority(licenseIssuingAuthority);
        info.setLicenseType(licenseType);
        info.setLicExpirationDate(licExpirationDate);
        info.setVerficationDocuments(verficationDocumentsFile);
        
        info.setAadharNumber(aadharNumber);
        info.setPanCard(panCard);
        info.setOtherDocuments(otherDocuments);
        info.setUploadAadhar(aadharFileName);
        info.setUploadPAN(panFileName);
        info.setUploadOtherDocs(uploadOtherDocsFile);
        
        info.setHospitalName(hospitalName);
        info.setNoOfYears(noOfYears);
        info.setExpStartDate(expStartDate);
        info.setExpEndDate(expEndDate);
        info.setMode(mode);
        info.setFee(fee);
        
        return service.updateAdditionalInfo(doctorId, info);
    }
    
    //---------------- HARIKA-----------------
    @PostMapping("/addProfile")
    public ResponseEntity<?>addProfile(@RequestParam Long doctorId,
    								   @RequestParam String facebook,
    								   @RequestParam String twitter,
    								   @RequestParam String linkedin,
    								   @RequestParam String instagram,
    								   
    								   @RequestParam String membershipTitle,
    								   @RequestParam
    							       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate membershipYear,
    								   @RequestParam String membershipDescription,
    								   
    								   @RequestParam String awardTitle,
    								   @RequestParam
    								   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate awardYear,
    								   @RequestParam String awardDescription )
    {
    	Doctor doctor = doctorRepository.findById(doctorId)
                						.orElseThrow(() ->
                						new RuntimeException("Doctor not found"));

    	Socialmedia profile = new Socialmedia();

        profile.setFacebook(facebook);
        profile.setTwitter(twitter);
        profile.setLinkedin(linkedin);
        profile.setInstagram(instagram);

        profile.setMembershipTitle(membershipTitle);
        profile.setMembershipYear(membershipYear);
        profile.setMembershipDescription(membershipDescription);

        profile.setAwardTitle(awardTitle);
        profile.setAwardYear(awardYear);
        profile.setAwardDescription(awardDescription);

        profile.setDoctor(doctor);
        Socialmedia saved = socialmediaRepository.save(profile);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/getProfileByDoctorId")
    public ResponseEntity<?> getProfileByDoctorId(@RequestParam Long doctorId) {

    	Doctor profile = doctorRepository.findByDoctorId(doctorId)
    											   .orElseThrow(() ->
    											   new RuntimeException("Profile not found"));

        return ResponseEntity.ok(profile);
    }
    @GetMapping("/getById")
    public ResponseEntity<?> getBysocialmedia(@RequestParam Long id)
    {
        Socialmedia socialmedia = socialmediaRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Socialmedia not found"));

        return ResponseEntity.ok(socialmedia);
    }
    
    @GetMapping("/getBySocialMediaDoctorId")
    public ResponseEntity<?> getBySocialMediaDoctorId(@RequestParam Long doctorId) {

    	Socialmedia profile = socialmediaRepository.findByDoctorId(doctorId)
    											   .orElseThrow(() ->
    											   new RuntimeException("Data not found"));

        return ResponseEntity.ok(profile);
    }
    @PutMapping("/updateProfile")
    public ResponseEntity<?> updateProfile(@RequestParam Long id,@RequestBody Socialmedia socialmedia) {

    	Socialmedia existing = socialmediaRepository.findById(id)
        											.orElseThrow(() ->
        											new RuntimeException("Data not found"));

        existing.setFacebook(socialmedia.getFacebook());
        existing.setTwitter(socialmedia.getTwitter());
        existing.setLinkedin(socialmedia.getLinkedin());
        existing.setInstagram(socialmedia.getInstagram());

        existing.setMembershipTitle(socialmedia.getMembershipTitle());
        existing.setMembershipYear(socialmedia.getMembershipYear());
        existing.setMembershipDescription(socialmedia.getMembershipDescription());

        existing.setAwardTitle(socialmedia.getAwardTitle());
        existing.setAwardYear(socialmedia.getAwardYear());
        existing.setAwardDescription(socialmedia.getAwardDescription());

        Socialmedia saved = socialmediaRepository.save(existing);

        return ResponseEntity.ok(saved);
    }
}