package com.pharmacy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pharmacy.entity.NurseAppointment;		

		public interface NurseAppointmentRepository
        extends JpaRepository<NurseAppointment, Long> {

		    List<NurseAppointment> findByNurse_Id(Long nurseId);

		    List<NurseAppointment> findByNurse_IdAndStatus(
		            Long nurseId,
		            String status
		    );

		    List<NurseAppointment>
		    findByNurse_IdAndStatusOrderByStartConsultingAsc(
		            Long nurseId,
		            String status
		    );
		    
		  //DashBoard

		    @Query("""
		    	       SELECT COUNT(DISTINCT n.patient.id)
		    	       FROM NurseAppointment n
		    	       WHERE n.nurse.id = :nurseId
		    	       """)
		    	Long countDistinctPatientsByNurse(
		    	        @Param("nurseId") Long nurseId);
		    
		    Long countByNurse_IdAndStatus(
		            Long nurseId,
		            String status
		    );

		    
		    @Query("""
		    	       SELECT COUNT(n)
		    	       FROM NurseAppointment n
		    	       WHERE n.nurse.id = :nurseId
		    	       AND LOWER(n.patient.gender) = 'female'
		    	       """)
		    	Long countFemalePatients(
		    	        @Param("nurseId") Long nurseId);
		    
		    @Query("""
		    	       SELECT COUNT(n)
		    	       FROM NurseAppointment n
		    	       WHERE n.nurse.id = :nurseId
		    	       AND n.patient.gender = 'male'
		    	       """)
		    	Long countMalePatients(
		    	        @Param("nurseId") Long nurseId);
		    
		    
		    @Query("""
		    		SELECT
		    		MONTH(n.startConsulting),
		    		SUM(CAST(n.fees AS double))
		    		FROM NurseAppointment n
		    		WHERE n.nurse.id = :nurseId
		    		AND YEAR(n.startConsulting) = :year
		    		GROUP BY MONTH(n.startConsulting)
		    		ORDER BY MONTH(n.startConsulting)
		    		""")
		    		List<Object[]> getNurseRevenueByYear(
		    		        @Param("nurseId") Long nurseId,
		    		        @Param("year") int year);
		    		
		    		@Query(value = """
		    		        SELECT COUNT(*)
		    		        FROM nurse_appointment na
		    		        WHERE na.nurse_id = :nurseId
		    		        AND DAYOFWEEK(na.start_consulting) = :dayNumber
		    		        """, nativeQuery = true)
		    		Long countPatientsByDay(
		    		        @Param("nurseId") Long nurseId,
		    		        @Param("dayNumber") int dayNumber);
		    		
		    		@Query(value = """

		    		        SELECT COUNT(*)
		    		        FROM nurse_appointment na
		    		        WHERE na.nurse_id = :nurseId
		    		        AND YEARWEEK(na.start_consulting, 1) =
		    		            YEARWEEK(CURDATE(), 1)
		    		        AND DAYOFWEEK(na.start_consulting) = :dayNumber

		    		        """, nativeQuery = true)
		    		Long countCurrentWeekPatientsByDay(
		    		        @Param("nurseId") Long nurseId,
		    		        @Param("dayNumber") int dayNumber);
		    		
		    		@Query(value = """

		    		        SELECT COUNT(*)
		    		        FROM nurse_appointment na
		    		        WHERE na.nurse_id = :nurseId
		    		        AND MONTH(na.start_consulting) = MONTH(CURDATE())
		    		        AND YEAR(na.start_consulting) = YEAR(CURDATE())
		    		        AND DAYOFWEEK(na.start_consulting) = :day

		    		        """, nativeQuery = true)
		    		Long countCurrentMonthPatientsByWeekDay(
		    		        @Param("nurseId") Long nurseId,
		    		        @Param("day") int day);
		    		
	
	}