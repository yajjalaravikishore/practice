package com.pharmacy.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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

import com.pharmacy.Enum.Status;
import com.pharmacy.dto.AppointmentRequestDTO;
import com.pharmacy.dto.AppointmentResponseDTO;
import com.pharmacy.dto.PaymentVerificationRequestDTO;
import com.pharmacy.dto.RazorpayOrderResponseDTO;
import com.pharmacy.entity.AdditionalInformation;
import com.pharmacy.entity.Appointments;
import com.pharmacy.entity.Doctor;
import com.pharmacy.repository.AdditionalInformationRepository;
import com.pharmacy.repository.AppointmentRepository;
import com.pharmacy.repository.DoctorRepository;
import com.pharmacy.repository.PatientRepository;
import com.pharmacy.service.AppointmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth/Appointments")
public class AppointmentsController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private AdditionalInformationRepository additionalInformationRepository;
    
   
    @Autowired
    private AppointmentService appointmentService;
 
    
    @GetMapping("/filterDoctors")
    public ResponseEntity<?> filterDoctors(

            @RequestParam(required = false) String mode,
            @RequestParam(required = false) Double minExp,
            @RequestParam(required = false) Double maxExp,
            @RequestParam(required = false) Double fees,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String shiftType

    ) {

        try {

            // STEP 1 : FILTER FROM ADDITIONAL INFORMATION TABLE

            boolean hasAdditionalFilter =
                    (mode != null || minExp != null
                            || maxExp != null || shiftType != null);

            List<String> additionalInfoDoctorIds = null;

            if (hasAdditionalFilter) {

                List<AdditionalInformation> additionalInfoList =
                		additionalInformationRepository.findAll();

                // FILTER BY MODE
                if (mode != null && !mode.isBlank()) {

                    List<Long> byModeIds =
                    		additionalInformationRepository
                                    .findByModeIgnoreCase(mode.trim())
                                    .stream()
                                    .map(a -> a.getDoctor().getId())
                                    .collect(Collectors.toList());

                    additionalInfoList = additionalInfoList.stream()
                            .filter(a -> byModeIds.contains(a.getDoctor().getId()))
                            .collect(Collectors.toList());
                }

                // FILTER BY EXPERIENCE
                if (minExp != null || maxExp != null) {

                    double min = (minExp != null) ? minExp : 0.0;
                    double max = (maxExp != null) ? maxExp : Double.MAX_VALUE;
                    
                    List<Long> byExpIds =
                            additionalInformationRepository
                                    .findDoctorIdsByExperienceRange(min, max);

                    additionalInfoList = additionalInfoList.stream()
                            .filter(a -> byExpIds.contains(a.getDoctor().getId()))
                            .collect(Collectors.toList());
                }

                // FILTER BY SHIFT TYPE
                if (shiftType != null && !shiftType.isBlank()) {

                    List<Long> byShiftIds =
                    		additionalInformationRepository
                                    .findByShiftTypeIgnoreCase(shiftType.trim())
                                    .stream()
                                    .map(a -> a.getDoctor().getId())
                                    .collect(Collectors.toList());

                    additionalInfoList = additionalInfoList.stream()
                            .filter(a -> byShiftIds.contains(a.getDoctor().getId()))
                            .collect(Collectors.toList());
                }

                // COLLECT MATCHED DOCTOR IDS
                additionalInfoDoctorIds = additionalInfoList.stream()
                        .map(a -> a.getDoctor().getDoctorId())
                        .distinct()
                        .collect(Collectors.toList());

                // NO DATA
                if (additionalInfoDoctorIds.isEmpty()) {

                    return new ResponseEntity<>(
                            "No Doctors Found With Selected Filters",
                            HttpStatus.NOT_FOUND);
                }
            }

            // STEP 2 : FETCH DOCTORS

            List<Doctor> doctorList =
                    (additionalInfoDoctorIds != null)
                            ? doctorRepository.findByDoctorIdIn(additionalInfoDoctorIds)
                            : doctorRepository.findAll();

            // FILTER BY FEES
            if (fees != null) {

                doctorList = doctorList.stream()
                        .filter(d -> d.getFees() != null
                                && d.getFees() <= fees)
                        .collect(Collectors.toList());
            }

            // FILTER BY LANGUAGE
            if (language != null && !language.isBlank()) {

                doctorList = doctorList.stream()
                        .filter(d -> d.getLanguages() != null
                                && d.getLanguages()
                                .equalsIgnoreCase(language.trim()))
                        .collect(Collectors.toList());
            }

            // FILTER BY GENDER
            if (gender != null && !gender.isBlank()) {

                doctorList = doctorList.stream()
                        .filter(d -> d.getGender() != null
                                && d.getGender()
                                .equalsIgnoreCase(gender.trim()))
                        .collect(Collectors.toList());
            }

            // FILTER BY DEPARTMENT
            if (department != null && !department.isBlank()) {

                doctorList = doctorList.stream()
                        .filter(d -> d.getDepartmentName() != null
                                && d.getDepartmentName()
                                .equalsIgnoreCase(department.trim()))
                        .collect(Collectors.toList());
            }

            // STEP 3 : RETURN RESPONSE

            if (doctorList.isEmpty()) {

                return new ResponseEntity<>(
                        "No Doctors Found With Selected Filters",
                        HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<>(doctorList, HttpStatus.OK);

        } catch (Exception e) {

            return new ResponseEntity<>(
                    "Error Filtering Doctors : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    // ─────────────────────────────────────────────────────────────────────
    //  POST /api/auth/Appointments/book
    //  Book a new appointment
    //  All validation handled by @Valid + Bean Validation annotations on DTO
    // ─────────────────────────────────────────────────────────────────────
    
    @GetMapping("/doctor/fee")
    public ResponseEntity<Map<String, Object>> getDoctorFee(
            @RequestParam Long doctorId) {

        return ResponseEntity.ok(appointmentService.getDoctorFee(doctorId));
    }
    @PostMapping("/book")
    public ResponseEntity<AppointmentResponseDTO> bookAppointment(
            @Valid @RequestBody AppointmentRequestDTO requestDTO) {
 
        AppointmentResponseDTO response = appointmentService.bookAppointment(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
 
    @GetMapping("/doctor/pending")
    public ResponseEntity<List<AppointmentResponseDTO>>
    getPendingAppointmentsByDoctor(@RequestParam Long doctorId) {

        List<AppointmentResponseDTO> response =
                appointmentService.getPendingAppointmentsByDoctor(doctorId);

        return ResponseEntity.ok(response);
    }
    // ─────────────────────────────────────────────────────────────────────
    //  PUT /api/auth/Appointments/{id}/confirm
    //  Doctor confirms appointment (PENDING → CONFIRMED)
    // ─────────────────────────────────────────────────────────────────────
    @PutMapping("/confirm")
    public ResponseEntity<AppointmentResponseDTO> confirmAppointment(
            @RequestParam Long appointmentId,
            @RequestParam Long patientId,
            @RequestParam Long doctorId) {

        return ResponseEntity.ok(appointmentService.confirmAppointment(appointmentId, patientId, doctorId));
    }
    // ─────────────────────────────────────────────────────────────────────
    //  PUT /api/auth/Appointments/{id}/cancel
    //  Cancel appointment (patient or doctor)
    //  Body: { "reason": "...", "cancelledBy": "PATIENT" or "DOCTOR" }
    // ─────────────────────────────────────────────────────────────────────
    
    @PutMapping("/complete")
    public ResponseEntity<AppointmentResponseDTO> completeAppointment(
            @RequestParam Long appointmentId,
            @RequestParam Long patientId,
            @RequestParam Long doctorId) {

        return ResponseEntity.ok(appointmentService.completeAppointment(appointmentId, patientId, doctorId));
    }
    
    // ─────────────────────────────────────────────────────────────────────
    //  PUT /api/auth/Appointments/{id}/complete
    //  Doctor marks appointment as completed (CONFIRMED → COMPLETED)
    // ─────────────────────────────────────────────────────────────────────

    @PutMapping("/cancel")
    public ResponseEntity<AppointmentResponseDTO> cancelAppointment(
    		@RequestParam Long appointmentId,
            @RequestBody Map<String, String> body) {
 
        String reason      = body.getOrDefault("reason", "No reason provided");
        String cancelledBy = body.getOrDefault("cancelledBy", "PATIENT");
 
        // Validate cancelledBy value
        if (!cancelledBy.equalsIgnoreCase("PATIENT")
                && !cancelledBy.equalsIgnoreCase("DOCTOR")) {
            return ResponseEntity.badRequest().build();
        }
 
        return ResponseEntity.ok(
                appointmentService.cancelAppointment(appointmentId, reason, cancelledBy));
    }
   
    @GetMapping("/doctor/complete")
    public ResponseEntity<List<AppointmentResponseDTO>>
    getCompleteAppointmentsByDoctor(@RequestParam Long doctorId) {

        List<AppointmentResponseDTO> response =
                appointmentService.getCompleteAppointmentsByDoctor(doctorId);

        return ResponseEntity.ok(response);
    }
 // Step 1 — Create Razorpay order
    @PostMapping("/pay/create-order")
    public ResponseEntity<RazorpayOrderResponseDTO> createPaymentOrder(
            @RequestParam Long appointmentId,
            @RequestParam Long patientId) {

        return ResponseEntity.ok(
            appointmentService.createPaymentOrder(appointmentId, patientId));
    }

    // Step 2 — Verify & confirm payment
    @PostMapping("/pay/verify")
    public ResponseEntity<AppointmentResponseDTO> verifyPayment(
            @RequestBody PaymentVerificationRequestDTO request) {

        return ResponseEntity.ok(
            appointmentService.verifyAndCompletePayment(request));
    }
    // ─────────────────────────────────────────────────────────────────────
    //  PUT /api/auth/Appointments/{id}/no-show
    //  Doctor marks patient as no-show (CONFIRMED → NO_SHOW)
    // ─────────────────────────────────────────────────────────────────────
    @PutMapping("/no-show")
    public ResponseEntity<AppointmentResponseDTO> markNoShow(
    		@RequestParam Long appointmentId) {
 
        return ResponseEntity.ok(appointmentService.markNoShow(appointmentId));
    }
 
    // ─────────────────────────────────────────────────────────────────────
    //  GET /api/auth/Appointments/{id}
    //  Get appointment by ID
    // ─────────────────────────────────────────────────────────────────────
    @GetMapping("/getAppointmentBYId")
    public ResponseEntity<AppointmentResponseDTO> getById(
    		@RequestParam Long appointmentId) {
 
        return ResponseEntity.ok(appointmentService.getAppointmentById(appointmentId));
    }
 
    // ─────────────────────────────────────────────────────────────────────
    //  GET /api/auth/Appointments/patient/{patientId}
    //  All appointments for a patient
    // ─────────────────────────────────────────────────────────────────────
    @GetMapping("/patient")
    public ResponseEntity<List<AppointmentResponseDTO>> getPatientAppointments(
    		@RequestParam Long patientId) {
 
        return ResponseEntity.ok(appointmentService.getPatientAppointments(patientId));
    }
 
    // ─────────────────────────────────────────────────────────────────────
    //  GET /api/auth/Appointments/patient/{patientId}/upcoming
    //  Upcoming appointments for a patient (today onwards)
    // ─────────────────────────────────────────────────────────────────────
    @GetMapping("/patient/upcoming")
    public ResponseEntity<List<AppointmentResponseDTO>> getUpcomingPatientAppointments(
    		@RequestParam Long patientId) {
 
        return ResponseEntity.ok(appointmentService.getUpcomingPatientAppointments(patientId));
    }
 
    // ─────────────────────────────────────────────────────────────────────
    //  GET /api/auth/Appointments/doctor/{doctorId}
    //  All appointments for a doctor
    // ─────────────────────────────────────────────────────────────────────
    @GetMapping("/doctor")
    public ResponseEntity<List<AppointmentResponseDTO>> getDoctorAppointments(
    		@RequestParam Long doctorId) {
 
        return ResponseEntity.ok(appointmentService.getDoctorAppointments(doctorId));
    }
 
    // ─────────────────────────────────────────────────────────────────────
    //  GET /api/auth/Appointments/available-slots?doctorId=1&date=2025-06-01
    //  Get all free slots for a doctor on a given date
    // ─────────────────────────────────────────────────────────────────────
    @GetMapping("/available-slots")
    public ResponseEntity<?> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
 
        return ResponseEntity.ok(appointmentService.getAvailableSlots(doctorId, date));
    }
    
    //GET ALL APPOINTMENTS
	@GetMapping("/getAllAppointments")
	public List<Map<String, Object>> getAllAppointments(){
		List<Appointments> appointment = appointmentRepository.findAll();
		return appointment.stream().map(app -> {
			Map<String, Object> response = new HashMap<>();
			response.put("appointmentId", app.getAppointmentId());
			response.put("patientId", app.getPatient().getId());
			response.put("doctorId", app.getDoctor().getId());
	        response.put("patientName", app.getPatient().getFirstName());
	        response.put("doctorName", app.getDoctor().getFirstName());
	        response.put("department", app.getDoctor().getDepartmentName());
	        response.put("date", app.getDate());
	        response.put("time", app.getTime());
	        response.put("status", app.getStatus());
	        return response;
			}).toList();
	}
	
	// GET BY APPOINTMENT ID
	@GetMapping("/getByAppointmentid")
	public Map<String, Object> getAppointmentById(@RequestParam Long appointmentId) {
		Appointments app =  appointmentRepository.findById(appointmentId)
				.orElseThrow(()-> new RuntimeException("Appointment not found"));
		
		Map<String, Object> responseId = new HashMap<>();
		responseId.put("appointmentId", app.getAppointmentId());
		responseId.put("patientId", app.getPatient().getId());
		responseId.put("doctorId", app.getDoctor().getId());
        responseId.put("patientName", app.getPatient().getFirstName());
        responseId.put("doctorName", app.getDoctor().getFirstName());
        responseId.put("department", app.getDoctor().getDepartmentName());
        responseId.put("date", app.getDate());
        responseId.put("time", app.getTime());
        responseId.put("status", app.getStatus());
        return responseId;
	}
	
	// DISPLAY NO OF PENDING APPOINTMENTS BY A SPECIFIC DOCTOR ID
	@GetMapping("/getAppointmentsByStatus")
	public List<Map<String, Object>> getDoctorAppointmentsByStatus(
	        @RequestParam Long doctorId,
	        @RequestParam String status) {

	    List<Appointments> appointments =
	            appointmentRepository
	                    .findByDoctor_IdAndStatus(doctorId, status);
	    
	    Optional<AdditionalInformation>inform=additionalInformationRepository.findByDoctor_Id(doctorId);
	    

	    AdditionalInformation additionalInformation =inform.get();
	    return appointments.stream().map(app -> {

	        Map<String, Object> response = new HashMap<>();

	        response.put("appointmentId", app.getAppointmentId());
	        response.put("patientId", app.getPatient().getId());
	        response.put("doctorId", app.getDoctor().getId());
	        response.put("patientName", app.getPatient().getFirstName());
	        response.put("doctorName", app.getDoctor().getFirstName());
	        response.put("department", app.getDoctor().getDepartmentName());
	        response.put("date", app.getDate());
	        response.put("time", app.getTime());
	        response.put("status", app.getStatus());
	        response.put("profile", app.getDoctor().getProfilePic());
	        response.put("dob", app.getDoctor().getDob());
	        response.put("gender", app.getGender());
	        response.put("Address", app.getDoctor().getAddress());
	        response.put("experience",additionalInformation.getHospitalName()+","+additionalInformation.getNoOfYears());
	        response.put("specialistName", app.getDoctor().getSpecialistName());
	        response.put("shiftType", additionalInformation.getShiftType());
	        response.put("shiftStartTime", additionalInformation.getStartTime());
	        response.put("shiftEndTime", additionalInformation.getEndTime());
	        return response;

	    }).toList();
	}
	
	//GET LIST OF APPOINTMENTS USING DOCTOR ID
	@GetMapping("/getappointmentsbydoctorid")
	public List<Map<String, Object>> getAppointmentsByDoctorId(@RequestParam Long doctorId) {

	    List<Appointments> appointments = appointmentRepository.findByDoctorId(doctorId);

	    AdditionalInformation info = additionalInformationRepository
	            .findByDoctor_Id(doctorId)
	            .orElseThrow(() -> new RuntimeException(
	                    "Shift info not found for doctor: " + doctorId));

	    long totalPending = appointments.stream()
	            .filter(a -> a.getStatus() == Status.PENDING)
	            .count();

	    return appointments.stream().map(app -> {
	        Map<String, Object> response = new HashMap<>();
	        response.put("appointmentId",   app.getAppointmentId());
	        response.put("patientId",       app.getPatient().getId());
	        response.put("doctorId",        app.getDoctor().getId());
	        response.put("patientName",     app.getPatient().getFirstName());
	        response.put("doctorName",      app.getDoctor().getFirstName());
	        response.put("department",      app.getDoctor().getDepartmentName());
	        response.put("date",            app.getDate());
	        response.put("time",            app.getTime());
	        response.put("status",          app.getStatus());
	        response.put("gender",          app.getGender());
	        response.put("dob",             app.getAge());
	        response.put("address",         app.getDoctor().getAddress());
	        response.put("specialistName",  app.getDoctor().getSpecialistName());
	        response.put("experience",      info.getHospitalName() + ", "
	                                        + info.getNoOfYears().intValue() + " yrs");
	        response.put("education",       info.getInstituteName() + ", "
	                                        + info.getQualification() + ", "
	                                        + info.getEduStartYear() + " - "
	                                        + info.getEduEndYear());
	        response.put("shiftType",       info.getShiftType());
	        response.put("shiftStartTime",  info.getStartTime());
	        response.put("shiftEndTime",    info.getEndTime());
	        response.put("totalPendingCount", totalPending);
	        return response;
	    }).toList();
	}
}