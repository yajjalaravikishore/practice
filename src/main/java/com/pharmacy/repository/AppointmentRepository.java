package com.pharmacy.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.pharmacy.Enum.Status;
import com.pharmacy.entity.Appointments;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointments, Long>{
	Optional<Appointments> findByDoctor_IdAndDateAndTime(Long doctorId, LocalDate date, LocalTime time);

	List<Appointments> findByStatus(String status);
	 List<Appointments> findByDoctor_IdAndStatus(
	            Long doctorId,
	            String status
	    );

	 List<Appointments> findByDoctorId(Long doctorId);

	 List<Appointments> findByDoctor_IdAndDate(Long doctorId, LocalDate date);
	 
	 
	 
	 // All appointments for a doctor on a given date (for overlap check)
	    //List<Appointments> findByDoctor_IdAndDate(Long doctorId, LocalDate date);
	 
	    // Check if same patient already booked same doctor+date+time (duplicate prevention)
	    Optional<Appointments> findByPatient_IdAndDoctor_IdAndDateAndTime(
	            Long patientId, Long doctorId, LocalDate date, LocalTime time);
	 
	    // All appointments for a patient (patient dashboard)
	    List<Appointments> findByPatient_IdOrderByDateAscTimeAsc(Long patientId);
	 
	    // All appointments for a doctor (doctor dashboard)
	    List<Appointments> findByDoctor_IdOrderByDateAscTimeAsc(Long doctorId);
	 
	    // All appointments for a doctor on a date with a specific status
	    List<Appointments> findByDoctor_IdAndDateAndStatus(
	            Long doctorId, LocalDate date, Status status);
	 
	    // All upcoming appointments for a patient (today onwards)
	    List<Appointments> findByPatient_IdAndDateGreaterThanEqualOrderByDateAscTimeAsc(
	            Long patientId, LocalDate date);
	 
	    // All upcoming appointments for a doctor (today onwards)
	    List<Appointments> findByDoctor_IdAndDateGreaterThanEqualOrderByDateAscTimeAsc(
	            Long doctorId, LocalDate date);
	 
	    // Count appointments for a doctor on a date (helps check workload)
	    long countByDoctor_IdAndDate(Long doctorId, LocalDate date);
	 
	    // Find next available slot: all booked times for a doctor on a date
	    @Query("SELECT a.time FROM Appointments a WHERE a.doctor.id = :doctorId " +
	           "AND a.date = :date AND a.status <> 'CANCELLED' ORDER BY a.time ASC")
	    List<LocalTime> findBookedTimesByDoctorAndDate(
	            @Param("doctorId") Long doctorId,
	            @Param("date") LocalDate date);

		List<Appointments> findByDoctor_IdAndStatus(Long doctorId, Status pending);
		
		
		
		
		
		//===
	
	 
	    // All booked times for a doctor on a date — excluding CANCELLED
	    // Used to calculate available slots
	    @Query("SELECT a.time FROM Appointments a " +
	           "WHERE a.doctor.id = :doctorId " +
	           "AND a.date = :date " +
	           "AND a.status <> :status " +
	           "ORDER BY a.time ASC")
	    List<LocalTime> findBookedTimesByDoctorAndDate(
	            @Param("doctorId") Long doctorId,
	            @Param("date") LocalDate date,
	            @Param("status") Status status);
	 
	    // All appointments for a patient
	  
	 // DashBoard -DOCTORBYID

	    // PATIENT COUNT


	    @Query("""
	           SELECT COUNT(DISTINCT d.patient.id)
	           FROM Appointments d
	           WHERE d.doctor.id = :doctorId
	           """)
	    Long countDistinctPatientsByDoctor(
	            @Param("doctorId") Long doctorId);
		
	    
	 // Completed Consultations
	    Long countByDoctor_IdAndStatus(Long doctorId, Status status);

	    
	    @Query("""
	    		SELECT COUNT(DISTINCT a.patient.id)
	    		FROM Appointments a
	    		WHERE a.doctor.id = :doctorId
	    		AND LOWER(a.patient.gender) = 'female'
	    		""")
	    		Long countFemalePatients(@Param("doctorId") Long doctorId);



	    		@Query("""
	    		SELECT COUNT(DISTINCT a.patient.id)
	    		FROM Appointments a
	    		WHERE a.doctor.id = :doctorId
	    		AND LOWER(a.patient.gender) = 'male'
	    		""")
	    		Long countMalePatients(@Param("doctorId") Long doctorId);
	    
	 
	    		//UPCOMING - pATIENTS LIST 
	 
	    		

	    		@Query("""
	    			    SELECT a FROM Appointments a
	    			    WHERE a.doctor.id = :doctorId
	    			    AND
	    			    (
	    			        a.date > CURRENT_DATE
	    			        OR
	    			        (
	    			            a.date = CURRENT_DATE
	    			            AND a.time >= CURRENT_TIME
	    			        )
	    			    )
	    			    ORDER BY a.date ASC, a.time ASC
	    			""")
	    			List<Appointments> getDoctorUpcomingAppointments(Long doctorId);
	    		
	    		
	    		
	    		@Query("""
	    			    SELECT 
	    			    MONTH(a.date),
	    			    SUM(a.doctor.fees)
	    			    FROM Appointments a
	    			    WHERE a.doctor.id = :doctorId
	    			    AND YEAR(a.date) = :year
	    			    GROUP BY MONTH(a.date)
	    			    ORDER BY MONTH(a.date)
	    			""")
	    			List<Object[]> getDoctorRevenueByYear(
	    			        Long doctorId,
	    			        int year);
	    		

		
}