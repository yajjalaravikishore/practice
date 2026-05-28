package com.pharmacy.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pharmacy.entity.AdditionalInformation;
import com.pharmacy.entity.Doctor;
import com.pharmacy.repository.AdditionalInformationRepository;
import com.pharmacy.repository.DoctorRepository;

@Service
public class AdditionalInformationService {

    @Autowired
    private AdditionalInformationRepository additionalRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    // SAVE
    public AdditionalInformation saveAdditionalInfo(
            Long doctorId,
            AdditionalInformation info) {

        Doctor doctor = doctorRepo.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        info.setDoctor(doctor);

        return additionalRepo.save(info);
    }

    // GET
    public AdditionalInformation getByDoctorId(Long doctorId) {

        return additionalRepo.findByDoctor_Id(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Additional info not found"));
    }

    // UPDATE
    public AdditionalInformation updateAdditionalInfo(
            Long doctorId,
            AdditionalInformation updatedInfo) {

        AdditionalInformation existing =
                additionalRepo.findByDoctor_Id(doctorId)
                        .orElseThrow(() ->
                                new RuntimeException("Data not found"));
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
        existing.setFee(updatedInfo.getFee());

        return additionalRepo.save(existing);
    }
}