package com.pharmacy.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.NurseAdditionalInformation;

@Repository
public interface NurseAdditionalInformationRepository extends JpaRepository<NurseAdditionalInformation, Long>
{
	Optional<NurseAdditionalInformation> findByNurse_Id(Long nurseId);
//	List<NurseAdditionalInformation> findByNoOfYearsBetween(Double min,Double max);
	
	List<NurseAdditionalInformation> findByModeIgnoreCase(String mode);
    List<NurseAdditionalInformation> findByShiftTypeIgnoreCase(String shiftType);

    // Experience range filter: noOfYears between minExp and maxExp
    @Query("SELECT n FROM NurseAdditionalInformation n WHERE n.noOfYears >= :minExp AND n.noOfYears <= :maxExp")
    List<NurseAdditionalInformation> findByExperienceRange(
        @Param("minExp") Double minExp,
        @Param("maxExp") Double maxExp
    );

//    List<NurseAdditionalInformation> findByNurse_NurseIdIn(List<String> nurseIds);
}