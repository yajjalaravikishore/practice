package com.pharmacy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pharmacy.entity.Nurse;
import com.pharmacy.entity.NurseAdditionalInformation;
import com.pharmacy.repository.NurseAdditionalInformationRepository;
import com.pharmacy.repository.NurseRepository;

@Service
public class NurseAdditionalInformationService
{
	@Autowired
    private NurseAdditionalInformationRepository nurseAdditionalInformationRepository;

    @Autowired
    private NurseRepository nurseRepository;

    // SAVE
    public NurseAdditionalInformation saveAdditionalInfo(
            Long nurseId,
            NurseAdditionalInformation info) {

        Nurse nurse = nurseRepository.findById(nurseId)
                .orElseThrow(() -> new RuntimeException("Nurse not found"));

        info.setNurse(nurse);

        return nurseAdditionalInformationRepository.save(info);
    }

    // GET
    public NurseAdditionalInformation getByNurseId(Long nurseId) {

        return nurseAdditionalInformationRepository.findByNurse_Id(nurseId)
                .orElseThrow(() ->
                        new RuntimeException("Additional information not found"));
    }

    // UPDATE
    public NurseAdditionalInformation updateAdditionalInfo(
            Long nurseId,
            NurseAdditionalInformation updatedInfo) {

        NurseAdditionalInformation existing = nurseAdditionalInformationRepository.findByNurse_Id(nurseId)
        		.orElseThrow(() -> new RuntimeException("Nurse not found"));
        
        existing.setShiftType(updatedInfo.getShiftType());
        existing.setStartTime(updatedInfo.getStartTime());
        existing.setEndTime(updatedInfo.getEndTime());
        existing.setConsultDuration(updatedInfo.getConsultDuration());

        // Education Details
        existing.setInstituteName(updatedInfo.getInstituteName());
        existing.setQualification(updatedInfo.getQualification());
        existing.setEduStartYear(updatedInfo.getEduStartYear());
        existing.setEduEndYear(updatedInfo.getEduEndYear());
        existing.setCourseDuration(updatedInfo.getCourseDuration());
        existing.setPercentage(updatedInfo.getPercentage());

        // Medical License Details
        existing.setMedicalLicenseNumber(updatedInfo.getMedicalLicenseNumber());
        existing.setLicenseIssuingAuthority(updatedInfo.getLicenseIssuingAuthority());
        existing.setLicenseType(updatedInfo.getLicenseType());
        existing.setLicExpirationDate(updatedInfo.getLicExpirationDate());
        existing.setVerficationDocuments(updatedInfo.getVerficationDocuments());

        // Identification Details
        existing.setAadharNumber(updatedInfo.getAadharNumber());
        existing.setPanCard(updatedInfo.getPanCard());
        existing.setOtherDocuments(updatedInfo.getOtherDocuments());
        existing.setUploadAadhar(updatedInfo.getUploadAadhar());
        existing.setUploadPAN(updatedInfo.getUploadPAN());
        existing.setUploadOtherDocs(updatedInfo.getUploadOtherDocs());

        // Experience Details
        existing.setHospitalName(updatedInfo.getHospitalName());
        existing.setNoOfYears(updatedInfo.getNoOfYears());
        existing.setExpStartDate(updatedInfo.getExpStartDate());
        existing.setExpEndDate(updatedInfo.getExpEndDate());
        

        return nurseAdditionalInformationRepository.save(existing);
    }
}