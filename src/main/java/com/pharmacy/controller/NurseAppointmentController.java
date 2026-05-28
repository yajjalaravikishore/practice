package com.pharmacy.controller;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pharmacy.dto.ApiResponse;
import com.pharmacy.entity.Nurse;
import com.pharmacy.entity.NurseAdditionalInformation;
import com.pharmacy.entity.NurseAppointment;
import com.pharmacy.entity.Patient;
import com.pharmacy.repository.NurseAdditionalInformationRepository;
import com.pharmacy.repository.NurseAppointmentRepository;
import com.pharmacy.repository.NurseRepository;
import com.pharmacy.repository.PatientRepository;


@RestController
@RequestMapping("/nurseAppointment")
public class NurseAppointmentController {

    @Autowired
    private NurseAppointmentRepository repository;
    
    @Autowired
    private NurseRepository nurseRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private NurseAdditionalInformationRepository additionalInformationRepository;
    
    
    // ==========================================================
    // SAVE APPOINTMENT
    // ==========================================================

    @PostMapping("/Save")
//    public ResponseEntity<?> saveAppointment(
    
    public ResponseEntity<ApiResponse<?>> saveAppointment(

            @RequestParam Long patientId,
            @RequestParam Long nurseId,
            @RequestParam String fees,
            @RequestParam String mode,
            @RequestParam int age,
            @RequestParam String gender,
            @RequestParam String reason,
            @RequestParam String notes,
            @RequestParam String startConsulting,
            @RequestParam String endConsulting
    ) {

//        Map<String, Object> response = new HashMap<>();

    	        try {

    	            // =====================================
    	            // CONVERT DATE TIME
    	            // =====================================

    	            LocalDateTime startTime =
    	                    LocalDateTime.parse(startConsulting);

    	            LocalDateTime endTime =
    	                    LocalDateTime.parse(endConsulting);

    	            // =====================================
    	            // FETCH PATIENT
    	            // =====================================

    	            Patient patient = patientRepository.findById(patientId)
    	                    .orElseThrow(() ->
    	                            new RuntimeException("Patient not found"));

    	            // =====================================
    	            // FETCH NURSE
    	            // =====================================

    	            Optional<Nurse> nurse =
    	                    nurseRepository.findById(nurseId);

    	            if (nurse.isEmpty()) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "400",
    	                                "Nurse Not Found",
    	                                null
    	                        );

    	                return ResponseEntity.badRequest()
    	                        .body(response);
    	            }

    	            // =====================================
    	            // VALIDATE TIME RANGE
    	            // =====================================

    	            if (endTime.isBefore(startTime)
    	                    || endTime.isEqual(startTime)) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "400",
    	                                "End time must be greater than start time",
    	                                null
    	                        );

    	                return ResponseEntity.badRequest()
    	                        .body(response);
    	            }

    	            // =====================================
    	            // CHECK PAST TIME
    	            // =====================================

    	            LocalDateTime now = LocalDateTime.now();

    	            if (startTime.isBefore(now)) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "400",
    	                                "Cannot book appointment for past time",
    	                                null
    	                        );

    	                return ResponseEntity.badRequest()
    	                        .body(response);
    	            }

    	            // =====================================
    	            // CHECK SHIFT DETAILS
    	            // =====================================

    	            NurseAdditionalInformation nurseInfo =
    	                    additionalInformationRepository
    	                            .findByNurse_Id(nurseId)
    	                            .orElse(null);

    	            if (nurseInfo == null) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "400",
    	                                "Nurse shift details not found",
    	                                null
    	                        );

    	                return ResponseEntity.badRequest()
    	                        .body(response);
    	            }

    	            // =====================================
    	            // SHIFT VALIDATION
    	            // =====================================

    	            LocalTime appointmentStartTime =
    	                    startTime.toLocalTime();

    	            LocalTime appointmentEndTime =
    	                    endTime.toLocalTime();

    	            LocalTime shiftStart =
    	                    nurseInfo.getStartTime();

    	            LocalTime shiftEnd =
    	                    nurseInfo.getEndTime();

    	            if (appointmentStartTime.isBefore(shiftStart)) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "400",
    	                                "Appointment starts before nurse shift",
    	                                null
    	                        );

    	                return ResponseEntity.badRequest()
    	                        .body(response);
    	            }

    	            if (appointmentEndTime.isAfter(shiftEnd)) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "400",
    	                                "Appointment exceeds nurse shift",
    	                                null
    	                        );

    	                return ResponseEntity.badRequest()
    	                        .body(response);
    	            }

    	            // =====================================
    	            // CHECK OVERLAP
    	            // =====================================

    	            List<NurseAppointment> existingAppointments =
    	                    repository.findByNurse_Id(nurseId);

    	            for (NurseAppointment app : existingAppointments) {

    	                if ("COMPLETED".equals(app.getStatus())) {
    	                    continue;
    	                }

    	                boolean overlap =
    	                        startTime.isBefore(app.getEndConsulting())
    	                                &&
    	                                endTime.isAfter(app.getStartConsulting());

    	                if (overlap) {

    	                    ApiResponse<String> response =
    	                            new ApiResponse<>(
    	                                    "400",
    	                                    "This appointment time is already booked",
    	                                    null
    	                            );

    	                    return ResponseEntity.badRequest()
    	                            .body(response);
    	                }
    	            }

    	            // =====================================
    	            // SAVE APPOINTMENT
    	            // =====================================

    	            NurseAppointment appointment =
    	                    new NurseAppointment();

    	            appointment.setPatient(patient);

    	            appointment.setNurse(nurse.get());

    	            appointment.setFees(fees);

    	            appointment.setMode(mode);

    	            appointment.setReason(reason);

    	            appointment.setNotes(notes);

    	            appointment.setAge(age);

    	            appointment.setGender(gender);

    	            appointment.setStartConsulting(startTime);

    	            appointment.setEndConsulting(endTime);

    	            appointment.setStatus("PENDING");

    	            NurseAppointment savedData =
    	                    repository.save(appointment);

    	            ApiResponse<NurseAppointment> response =
    	                    new ApiResponse<>(
    	                            "201",
    	                            "Appointment Saved Successfully",
    	                            savedData
    	                    );

    	            return ResponseEntity.status(HttpStatus.CREATED)
    	                    .body(response);

    	        } catch (Exception e) {

    	            ApiResponse<String> response =
    	                    new ApiResponse<>(
    	                            "500",
    	                            "Appointment Save Failed : "
    	                                    + e.getMessage(),
    	                            null
    	                    );

    	            return ResponseEntity.status(
    	                    HttpStatus.INTERNAL_SERVER_ERROR)
    	                    .body(response);
    	        }
    	    }

    	    // ==========================================================
    	    // GET COMPLETED APPOINTMENTS
    	    // ==========================================================

    	    @GetMapping("/getNurseCompleted")
    	    public ResponseEntity<ApiResponse<?>> getNurseCompleted(
    	            @RequestParam Long nurseId) {

    	        try {

    	            List<NurseAppointment> appointments =
    	                    repository.findByNurse_IdAndStatus(
    	                            nurseId,
    	                            "COMPLETED"
    	                    );

    	            if (appointments.isEmpty()) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "404",
    	                                "No completed appointments found",
    	                                null
    	                        );

    	                return ResponseEntity.status(HttpStatus.NOT_FOUND)
    	                        .body(response);
    	            }

    	            ApiResponse<List<NurseAppointment>> response =
    	                    new ApiResponse<>(
    	                            "200",
    	                            "Completed appointments fetched successfully",
    	                            appointments
    	                    );

    	            return ResponseEntity.ok(response);

    	        } catch (Exception e) {

    	            ApiResponse<String> response =
    	                    new ApiResponse<>(
    	                            "500",
    	                            "Error fetching completed appointments : "
    	                                    + e.getMessage(),
    	                            null
    	                    );

    	            return ResponseEntity.status(
    	                    HttpStatus.INTERNAL_SERVER_ERROR)
    	                    .body(response);
    	        }
    	    }

    	    // ==========================================================
    	    // GET PENDING APPOINTMENTS
    	    // ==========================================================

    	    @GetMapping("/getNursePending")
    	    public ResponseEntity<ApiResponse<?>> getNursePending(
    	            @RequestParam Long nurseId) {

    	        try {

    	            List<NurseAppointment> appointments =
    	                    repository.findByNurse_IdAndStatus(
    	                            nurseId,
    	                            "PENDING"
    	                    );

    	            if (appointments.isEmpty()) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "404",
    	                                "No pending appointments found",
    	                                null
    	                        );

    	                return ResponseEntity.status(HttpStatus.NOT_FOUND)
    	                        .body(response);
    	            }

    	            ApiResponse<List<NurseAppointment>> response =
    	                    new ApiResponse<>(
    	                            "200",
    	                            "Pending appointments fetched successfully",
    	                            appointments
    	                    );

    	            return ResponseEntity.ok(response);

    	        } catch (Exception e) {

    	            ApiResponse<String> response =
    	                    new ApiResponse<>(
    	                            "500",
    	                            "Error fetching pending appointments : "
    	                                    + e.getMessage(),
    	                            null
    	                    );

    	            return ResponseEntity.status(
    	                    HttpStatus.INTERNAL_SERVER_ERROR)
    	                    .body(response);
    	        }
    	    }

    	    // ==========================================================
    	    // GET IN_PROGRESS APPOINTMENTS
    	    // ==========================================================

    	    @GetMapping("/getNurseInProgress")
    	    public ResponseEntity<ApiResponse<?>> getNurseInProgress(
    	            @RequestParam Long nurseId) {

    	        try {

    	            List<NurseAppointment> appointments =
    	                    repository.findByNurse_IdAndStatus(
    	                            nurseId,
    	                            "IN_PROGRESS"
    	                    );

    	            if (appointments.isEmpty()) {

    	                ApiResponse<String> response =
    	                        new ApiResponse<>(
    	                                "404",
    	                                "No in-progress appointments found",
    	                                null
    	                        );

    	                return ResponseEntity.status(HttpStatus.NOT_FOUND)
    	                        .body(response);
    	            }

    	            ApiResponse<List<NurseAppointment>> response =
    	                    new ApiResponse<>(
    	                            "200",
    	                            "In-progress appointments fetched successfully",
    	                            appointments
    	                    );

    	            return ResponseEntity.ok(response);

    	        } catch (Exception e) {

    	            ApiResponse<String> response =
    	                    new ApiResponse<>(
    	                            "500",
    	                            "Error fetching in-progress appointments : "
    	                                    + e.getMessage(),
    	                            null
    	                    );

    	            return ResponseEntity.status(
    	                    HttpStatus.INTERNAL_SERVER_ERROR)
    	                    .body(response);
    	        }
    	    }

    	    // ==========================================================
    	    // AUTO STATUS UPDATE
    	    // ==========================================================

    	    @Scheduled(fixedRate = 60000)
    	    public void updateAppointmentStatus() {

    	        List<NurseAppointment> list =
    	                repository.findAll();

    	        LocalDateTime now =
    	                LocalDateTime.now();

    	        for (NurseAppointment app : list) {

    	            if (now.isAfter(app.getStartConsulting())
    	                    && now.isBefore(app.getEndConsulting())) {

    	                app.setStatus("IN_PROGRESS");
    	            }

    	            if (now.isAfter(app.getEndConsulting())) {

    	                app.setStatus("COMPLETED");

    	                List<NurseAppointment> nextPatients =
    	                        repository
    	                        .findByNurse_IdAndStatusOrderByStartConsultingAsc(
    	                                app.getNurse().getId(),
    	                                "PENDING"
    	                        );

    	                if (!nextPatients.isEmpty()) {

    	                    NurseAppointment next =
    	                            nextPatients.get(0);

    	                    next.setStatus("IN_PROGRESS");

    	                    repository.save(next);
    	                }
    	            }

    	            repository.save(app);
    	        }
    	    }
    	    @GetMapping("/filterNurses")
    	    public ResponseEntity<?> filterNurses(
    	            @RequestParam(required = false) String mode,
    	            @RequestParam(required = false) Double minExp,
    	            @RequestParam(required = false) Double maxExp,
    	            @RequestParam(required = false) Double fees,
    	            @RequestParam(required = false) String language,
    	            @RequestParam(required = false) String gender,
    	            @RequestParam(required = false) String department,
    	            @RequestParam(required = false) String shiftType) {

    	        try {

    	            // STEP 1: Filter from NurseAdditionalInformation
    	            // Only applied when at least one additional-info filter is provided

    	            boolean hasAdditionalFilter = (mode != null || minExp != null
    	                    || maxExp != null || shiftType != null);

    	            List<String> additionalInfoNurseIds = null;

    	            if (hasAdditionalFilter) {

    	                // Start with all additional info records
    	                List<NurseAdditionalInformation> additionalInfoList =
    	                		additionalInformationRepository.findAll();

    	                // Filter by mode (Online Consult / Visit Home / Hospital Visit)
    	                if (mode != null && !mode.isBlank()) {
    	                    List<Long> byModeIds = additionalInformationRepository
    	                            .findByModeIgnoreCase(mode.trim())
    	                            .stream()
    	                            .map(a -> a.getNurse().getId())
    	                            .collect(Collectors.toList());

    	                    additionalInfoList = additionalInfoList.stream()
    	                            .filter(a -> byModeIds.contains(a.getNurse().getId()))
    	                            .collect(Collectors.toList());
    	                }

    	                // Filter by experience range (minExp to maxExp)
    	                if (minExp != null || maxExp != null) {
    	                    double min = (minExp != null) ? minExp : 0.0;
    	                    double max = (maxExp != null) ? maxExp : Double.MAX_VALUE;

    	                    List<Long> byExpIds = additionalInformationRepository
    	                            .findByExperienceRange(min, max)
    	                            .stream()
    	                            .map(a -> a.getNurse().getId())
    	                            .collect(Collectors.toList());

    	                    additionalInfoList = additionalInfoList.stream()
    	                            .filter(a -> byExpIds.contains(a.getNurse().getId()))
    	                            .collect(Collectors.toList());
    	                }

    	                // Filter by shiftType
    	                if (shiftType != null && !shiftType.isBlank()) {
    	                    List<Long> byShiftIds = additionalInformationRepository
    	                            .findByShiftTypeIgnoreCase(shiftType.trim())
    	                            .stream()
    	                            .map(a -> a.getNurse().getId())
    	                            .collect(Collectors.toList());

    	                    additionalInfoList = additionalInfoList.stream()
    	                            .filter(a -> byShiftIds.contains(a.getNurse().getId()))
    	                            .collect(Collectors.toList());
    	                }

    	                // Collect matched nurseIds (String nurseId field from Nurse entity)
    	                additionalInfoNurseIds = additionalInfoList.stream()
    	                        .map(a -> a.getNurse().getNurseId())
    	                        .distinct()
    	                        .collect(Collectors.toList());

    	                // If additional info filters returned zero results → return early
    	                if (additionalInfoNurseIds.isEmpty()) {
    	                    return new ResponseEntity<>(
    	                            "No Nurses Found With The Selected Filters",
    	                            HttpStatus.NOT_FOUND);
    	                }
    	            }

    	            // STEP 2: Fetch Nurses from Nurse table
    	            // If additionalInfoNurseIds is not null → load only those nurses
    	            // If additionalInfoNurseIds is null (no additional filter) - load all nurses

    	            List<Nurse> nurseList = (additionalInfoNurseIds != null)
    	                    ? nurseRepository.findByNurseIdIn(additionalInfoNurseIds)
    	                    : nurseRepository.findAll();

    	            // Filter by fees (maximum fees)
    	            if (fees != null) {
    	                nurseList = nurseList.stream()
    	                        .filter(n -> n.getFees() <= fees)
    	                        .collect(Collectors.toList());
    	            }

    	            // Filter by language
    	            if (language != null && !language.isBlank()) {
    	                nurseList = nurseList.stream()
    	                        .filter(n -> n.getLanguage() != null
    	                                && n.getLanguage().equalsIgnoreCase(language.trim()))
    	                        .collect(Collectors.toList());
    	            }

    	            // Filter by gender
    	            if (gender != null && !gender.isBlank()) {
    	                nurseList = nurseList.stream()
    	                        .filter(n -> n.getGender() != null
    	                                && n.getGender().equalsIgnoreCase(gender.trim()))
    	                        .collect(Collectors.toList());
    	            }

    	            // Filter by department
    	            if (department != null && !department.isBlank()) {
    	                nurseList = nurseList.stream()
    	                        .filter(n -> n.getDepartment() != null
    	                                && n.getDepartment().equalsIgnoreCase(department.trim()))
    	                        .collect(Collectors.toList());
    	            }

    	            // STEP 3: Return result
    	            if (nurseList.isEmpty()) {
    	                return new ResponseEntity<>("No Nurses Found With The Selected Filters",HttpStatus.NOT_FOUND);
    	            }

    	            return new ResponseEntity<>(nurseList, HttpStatus.OK);

    	        } catch (Exception e) {
    	            return new ResponseEntity<>("Error Filtering Nurses : " + e.getMessage(),
    	                    HttpStatus.INTERNAL_SERVER_ERROR);
    	        }
    	    }
    	    
  
    	// ==========================================================
    	// GET LIST OF APPOINTMENTS USING NURSE ID
    	// ==========================================================

    	@GetMapping("/getAppointmentsByNurseId")
    	public ResponseEntity<?> getAppointmentsByNurseId(@RequestParam Long nurseId) {

    	    try {

    	        // FETCH APPOINTMENTS

    	        List<NurseAppointment> appointments =repository.findByNurse_Id(nurseId);
    	        
    	        if (appointments.isEmpty()) {
    	        	
    	            return new ResponseEntity<>("No Appointments Found For Nurse Id : "+ nurseId,HttpStatus.NOT_FOUND);
    	        }

    	        // FETCH NURSE ADDITIONAL INFO
    	        
    	        NurseAdditionalInformation info =
    	                additionalInformationRepository.findByNurse_Id(nurseId).orElseThrow(() ->
    	                                new RuntimeException("Shift info not found for Nurse : "+ nurseId));

    	        // TOTAL PENDING COUNT

    	        long totalPending = appointments.stream().filter(a -> "PENDING".equalsIgnoreCase(a.getStatus())).count();

    	        // PREPARE RESPONSE

    	        List<java.util.Map<String, Object>> responseList =
    	                appointments.stream().map(app -> {
    	                	java.util.Map<String, Object> response =new java.util.HashMap<>();

    	                    // Appointment Details
    	                    response.put("appointmentId",app.getId());

    	                    response.put("status",app.getStatus());

    	                    response.put("fees",app.getFees());

    	                    response.put("mode",app.getMode());

    	                    response.put("reason",app.getReason());

    	                    response.put("notes",app.getNotes());

    	                    response.put("gender",app.getGender());

    	                    response.put("age",app.getAge());

    	                    response.put("startConsulting",app.getStartConsulting());

    	                    response.put("endConsulting",app.getEndConsulting());

    	                    // Patient Details
    	                    response.put("patientId",app.getPatient().getId());

    	                    response.put("patientName",app.getPatient().getFirstName());

    	                    // Nurse Details
    	                    response.put("nurseId",app.getNurse().getId());

    	                    response.put("nurseName",app.getNurse().getFirstName());

    	                    response.put("department",app.getNurse().getDepartment());

    	                    // Shift Details
    	                    response.put("shiftType",info.getShiftType());

    	                    response.put("shiftStartTime",info.getStartTime());

    	                    response.put("shiftEndTime",info.getEndTime());

    	                    response.put("consultDuration",info.getConsultDuration());

    	                    // Education Details
    	                    response.put("instituteName",info.getInstituteName());

    	                    response.put("qualification",info.getQualification());

    	                    response.put("education",info.getInstituteName()+ ", "+ info.getQualification()+ ", "+ info.getEduStartYear()+ " - "+ info.getEduEndYear());

    	                    // Experience Details
    	                    response.put("hospitalName",info.getHospitalName());

    	                    response.put("experience",info.getHospitalName()+ ", "+ info.getNoOfYears().intValue()+ " yrs");

    	                    response.put("experienceYears",info.getNoOfYears());

    	                    // Mode Details
    	                    response.put("availableMode",info.getMode());

    	                    // Pending Count
    	                    response.put("totalPendingCount",totalPending);

    	                    return response;

    	                }).toList();


    	        // RETURN SUCCESS RESPONSE

    	        return new ResponseEntity<>(responseList,HttpStatus.OK);

    	    } catch (Exception e) {

    	        return new ResponseEntity<>("Error Fetching Appointments : "+ e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
    	    }
    	}
    	
    	// ==========================================================
    	// GET APPOINTMENT BY ID
    	// ==========================================================

    	@GetMapping("/getAppointmentById")
    	public ResponseEntity<?> getAppointmentById(
    	        @RequestParam Long appointmentId) {

    	    try {

    	        // FETCH APPOINTMENT

    	        Optional<NurseAppointment> optionalAppointment =
    	                repository.findById(appointmentId);

    	        if (optionalAppointment.isEmpty()) {

    	            return new ResponseEntity<>(
    	                    "Appointment Not Found With Id : " + appointmentId,
    	                    HttpStatus.NOT_FOUND);
    	        }

    	        NurseAppointment app = optionalAppointment.get();

    	        // FETCH NURSE ADDITIONAL INFO

    	        NurseAdditionalInformation info =
    	                additionalInformationRepository
    	                        .findByNurse_Id(app.getNurse().getId())
    	                        .orElseThrow(() ->
    	                                new RuntimeException(
    	                                        "Shift info not found for Nurse : "
    	                                                + app.getNurse().getId()));

    	        // TOTAL PENDING COUNT

    	        long totalPending =
    	                repository.findByNurse_Id(app.getNurse().getId())
    	                        .stream()
    	                        .filter(a ->
    	                                "PENDING".equalsIgnoreCase(a.getStatus()))
    	                        .count();

    	        // PREPARE RESPONSE

    	        java.util.Map<String, Object> response =
    	                new java.util.HashMap<>();

    	        // Appointment Details

    	        response.put("appointmentId", app.getId());

    	        response.put("status", app.getStatus());

    	        response.put("fees", app.getFees());

    	        response.put("mode", app.getMode());

    	        response.put("reason", app.getReason());

    	        response.put("notes", app.getNotes());

    	        response.put("gender", app.getGender());

    	        response.put("age", app.getAge());

    	        response.put("startConsulting",
    	                app.getStartConsulting());

    	        response.put("endConsulting",
    	                app.getEndConsulting());

    	        // Patient Details

    	        response.put("patientId",
    	                app.getPatient().getId());

    	        response.put("patientName",
    	                app.getPatient().getFirstName());

    	        // Nurse Details

    	        response.put("nurseId",
    	                app.getNurse().getId());

    	        response.put("nurseName",
    	                app.getNurse().getFirstName());

    	        response.put("department",
    	                app.getNurse().getDepartment());

    	        // Shift Details

    	        response.put("shiftType",
    	                info.getShiftType());

    	        response.put("shiftStartTime",
    	                info.getStartTime());

    	        response.put("shiftEndTime",
    	                info.getEndTime());

    	        response.put("consultDuration",
    	                info.getConsultDuration());

    	        // Education Details

    	        response.put("instituteName",
    	                info.getInstituteName());

    	        response.put("qualification",
    	                info.getQualification());

    	        response.put("education",
    	                info.getInstituteName()
    	                        + ", "
    	                        + info.getQualification()
    	                        + ", "
    	                        + info.getEduStartYear()
    	                        + " - "
    	                        + info.getEduEndYear());

    	        // Experience Details

    	        response.put("hospitalName",
    	                info.getHospitalName());

    	        response.put("experience",
    	                info.getHospitalName()
    	                        + ", "
    	                        + info.getNoOfYears().intValue()
    	                        + " yrs");

    	        response.put("experienceYears",
    	                info.getNoOfYears());

    	        // Mode Details

    	        response.put("availableMode",
    	                info.getMode());

    	        // Pending Count

    	        response.put("totalPendingCount",
    	                totalPending);

    	        // RETURN SUCCESS RESPONSE

    	        return new ResponseEntity<>(
    	                response,
    	                HttpStatus.OK);

    	    } catch (Exception e) {

    	        return new ResponseEntity<>(
    	                "Error Fetching Appointment : "
    	                        + e.getMessage(),
    	                HttpStatus.INTERNAL_SERVER_ERROR);
    	    }
    	}
  }