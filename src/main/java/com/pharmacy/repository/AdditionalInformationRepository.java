package com.pharmacy.repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pharmacy.entity.AdditionalInformation;
import com.pharmacy.entity.Doctor;

public interface AdditionalInformationRepository extends JpaRepository<AdditionalInformation, Long> {

Optional<AdditionalInformation> findByDoctor_Id(Long doctorId);

Optional<Doctor> findByDoctorId(Long doctorId);

List<String> findByNoOfYearsBetween(double min, double max);

@Query("""
	       SELECT a.doctor.id
	       FROM AdditionalInformation a
	       WHERE a.noOfYears BETWEEN :min AND :max
	       """)
	List<Long> findDoctorIdsByExperienceRange(
	        @Param("min") double min,
	        @Param("max") double max);

//List<String> findByModeIgnoreCase(String trim);

List<AdditionalInformation> findByModeIgnoreCase(String mode);

List<AdditionalInformation> findByNoOfYearsBetween(Double min,Double max);

List<AdditionalInformation> findByShiftTypeIgnoreCase(String shiftType);

//List<AdditionalInformation> findDoctors(String city, String specialistName, LocalTime startTime);
//
//List<AdditionalInformation> findDoctorsInCity(String city);


@Query("""
	       SELECT ai
	       FROM AdditionalInformation ai
	       JOIN ai.doctor d
	       JOIN DoctorAddress da ON da.doctor.id = d.id
	       WHERE (:city IS NULL OR LOWER(da.City) = LOWER(:city))
	       AND (:specialistName IS NULL OR LOWER(d.specialistName) = LOWER(:specialistName))
	       AND (:startTime IS NULL OR ai.startTime <= :startTime)
	       AND (:startTime IS NULL OR ai.endTime >= :startTime)
	       """)
	List<AdditionalInformation> findDoctors(
	        @Param("city") String city,
	        @Param("specialistName") String specialistName,
	        @Param("startTime") LocalTime startTime);

@Query("""
	       SELECT ai
	       FROM AdditionalInformation ai
	       JOIN ai.doctor d
	       JOIN DoctorAddress da ON da.doctor.id = d.id
	       WHERE LOWER(da.City) = LOWER(:city)
	       """)
	List<AdditionalInformation> findDoctorsInCity(
	        @Param("city") String city);
}