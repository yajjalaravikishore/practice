package com.pharmacy.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.pharmacy.entity.NurseAdditionalInformation;
import com.pharmacy.file_Upload.FileUploadUtilityClass;
import com.pharmacy.service.NurseAdditionalInformationService;

@RestController
@RequestMapping("/Nurse")
public class NurseAdditionalInformationController {

    @Autowired
    private NurseAdditionalInformationService nurseAdditionalInformationService;

    @Autowired
    private FileUploadUtilityClass fileUploadUtilityClass;
    
    // SAVE
    @PostMapping("/addAddInformation")
    public ResponseEntity<?> addAdditionalInfo(
            @RequestParam Long nurseId,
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
            @RequestParam String mode
    ) {
        try {
            String verficationDocumentsFile = fileUploadUtilityClass.uploadImage(verficationDocuments);
            String aadharFileName = fileUploadUtilityClass.uploadImage(uploadAadhar);
            String panFileName              = fileUploadUtilityClass.uploadImage(uploadPAN);
            String uploadOtherDocsFile      = fileUploadUtilityClass.uploadImage(uploadOtherDocs);

            NurseAdditionalInformation info = new NurseAdditionalInformation();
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

            NurseAdditionalInformation savedInfo = nurseAdditionalInformationService.saveAdditionalInfo(nurseId, info);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedInfo);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("File upload failed: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }

    // GET
    @GetMapping("/getByNurseId")
    public ResponseEntity<?> getByNurseId(
            @RequestParam Long nurseId) {
        try {
            NurseAdditionalInformation info = nurseAdditionalInformationService.getByNurseId(nurseId);
            if (info == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No record found for nurseId: " + nurseId);
            }
            return ResponseEntity.status(HttpStatus.OK).body(info);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }

    // UPDATE
    @PutMapping("/updateAdditionalInfo")
    public ResponseEntity<?> updateAdditionalInfo(
            @RequestParam Long nurseId,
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
            @RequestParam String mode
    ) {
        try {
            String verficationDocumentsFile = fileUploadUtilityClass.uploadImage(verficationDocuments);
            String aadharFileName           = fileUploadUtilityClass.uploadImage(uploadAadhar);
            String panFileName              = fileUploadUtilityClass.uploadImage(uploadPAN);
            String uploadOtherDocsFile      = fileUploadUtilityClass.uploadImage(uploadOtherDocs);

            NurseAdditionalInformation info = new NurseAdditionalInformation();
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

            NurseAdditionalInformation updatedInfo = nurseAdditionalInformationService.updateAdditionalInfo(nurseId, info);
            return ResponseEntity.status(HttpStatus.OK).body(updatedInfo);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("File upload failed: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + e.getMessage());
        }
    }
}