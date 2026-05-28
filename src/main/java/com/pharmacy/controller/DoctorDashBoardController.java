package com.pharmacy.controller;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.pharmacy.Enum.Status;
import com.pharmacy.dto.ApiResponse;
import com.pharmacy.entity.Appointments;
import com.pharmacy.repository.AppointmentRepository;

@RestController
@RequestMapping("/DashBoard")
public class DoctorDashBoardController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    // ==========================================================
    // PATIENTS REGISTERED
    // ==========================================================

    @GetMapping("/doctorByIdpatientsRegistered")
    public ResponseEntity<ApiResponse<?>> getDoctorPatientsRegistered(
            @RequestParam Long doctorId) {

        try {

            Long count =
                    appointmentRepository
                    .countDistinctPatientsByDoctor(doctorId);

            ApiResponse<Long> response =
                    new ApiResponse<>(
                            "200",
                            "Patients Registered Count Fetched Successfully",
                            count
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "500",
                            "Error Fetching Patients Count : "
                                    + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // ==========================================================
    // COMPLETED CONSULTATIONS
    // ==========================================================

    @GetMapping("/doctorByIdcompletedConsultations")
    public ResponseEntity<ApiResponse<?>> getDoctorCompletedConsultations(
            @RequestParam Long doctorId) {

        try {

            Long count =
                    appointmentRepository
                    .countByDoctor_IdAndStatus(
                            doctorId,
                            Status.COMPLETED
                    );

            ApiResponse<Long> response =
                    new ApiResponse<>(
                            "200",
                            "Completed Consultations Count Fetched Successfully",
                            count
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "500",
                            "Error Fetching Completed Consultations : "
                                    + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // ==========================================================
    // PENDING CONSULTATIONS
    // ==========================================================

    @GetMapping("/doctorByIdpendingConsultations")
    public ResponseEntity<ApiResponse<?>> getDoctorPendingConsultations(
            @RequestParam Long doctorId) {

        try {

            Long count =
                    appointmentRepository
                    .countByDoctor_IdAndStatus(
                            doctorId,
                            Status.PENDING
                    );

            ApiResponse<Long> response =
                    new ApiResponse<>(
                            "200",
                            "Pending Consultations Count Fetched Successfully",
                            count
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "500",
                            "Error Fetching Pending Consultations : "
                                    + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // ==========================================================
    // FEMALE PATIENTS
    // ==========================================================

    @GetMapping("/doctorByIdfemalePatients")
    public ResponseEntity<ApiResponse<?>> getDoctorFemalePatients(
            @RequestParam Long doctorId) {

        try {

            Long count =
                    appointmentRepository
                    .countFemalePatients(doctorId);

            ApiResponse<Long> response =
                    new ApiResponse<>(
                            "200",
                            "Female Patients Count Fetched Successfully",
                            count
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "500",
                            "Error Fetching Female Patients Count : "
                                    + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // ==========================================================
    // MALE PATIENTS
    // ==========================================================

    @GetMapping("/doctorByIdmalePatients")
    public ResponseEntity<ApiResponse<?>> getDoctorMalePatients(
            @RequestParam Long doctorId) {

        try {

            Long count =
                    appointmentRepository
                    .countMalePatients(doctorId);

            ApiResponse<Long> response =
                    new ApiResponse<>(
                            "200",
                            "Male Patients Count Fetched Successfully",
                            count
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "500",
                            "Error Fetching Male Patients Count : "
                                    + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // ==========================================================
    // UPCOMING PATIENTS LIST
    // ==========================================================

    @GetMapping("/doctorByIdupcomingPatients")
    public ResponseEntity<ApiResponse<?>> getDoctorUpcomingPatients(
            @RequestParam Long doctorId) {

        try {

            List<Appointments> appointments =
                    appointmentRepository
                    .getDoctorUpcomingAppointments(doctorId);

            List<Map<String, Object>> patientList =
                    appointments.stream().map(a -> {

                        Map<String, Object> patient =
                                new HashMap<>();

                        patient.put("appointmentId",
                                a.getAppointmentId());

                        patient.put("patientId",
                                a.getPatient().getId());

                        patient.put("patientName",
                                a.getPatient().getFirstName()
                                + " "
                                + a.getPatient().getLastName());

                        patient.put("doctorName",
                                a.getDoctor().getFirstName()
                                + " "
                                + a.getDoctor().getLastName());

                        patient.put("gender",
                                a.getGender());

                        patient.put("age",
                                a.getAge());

                        patient.put("appointmentDate",
                                a.getDate());

                        patient.put("appointmentTime",
                                a.getTime().format(
                                        DateTimeFormatter
                                        .ofPattern("hh:mm a")));

                        patient.put("status",
                                a.getStatus());

                        patient.put("reason",
                                a.getReason());

                        patient.put("notes",
                                a.getNotes());

                        patient.put("meetingLink",
                                a.getMeetingLink());

                        patient.put("mode",
                                a.getMode());

                        patient.put("patientType",
                                "Existing Patient");

                        return patient;

                    }).collect(Collectors.toList());

            ApiResponse<List<Map<String, Object>>> response =
                    new ApiResponse<>(
                            "200",
                            "Upcoming Patients Fetched Successfully",
                            patientList
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "500",
                            "Error Fetching Upcoming Patients : "
                                    + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    // ==========================================================
    // DOCTOR REVENUE DASHBOARD
    // ==========================================================

    @GetMapping("/doctorRevenue")
    public ResponseEntity<ApiResponse<?>> getDoctorRevenue(
            @RequestParam Long doctorId,
            @RequestParam int year) {

        try {

            List<Object[]> revenueData =
                    appointmentRepository
                    .getDoctorRevenueByYear(
                            doctorId,
                            year);

            String[] months = {
                    "Jan", "Feb", "Mar", "Apr",
                    "May", "Jun", "Jul", "Aug",
                    "Sep", "Oct", "Nov", "Dec"
            };

            List<Map<String, Object>> revenueList =
                    revenueData.stream().map(data -> {

                        Map<String, Object> revenue =
                                new HashMap<>();

                        Integer monthNumber =
                                (Integer) data[0];

                        Double totalRevenue =
                                ((Number) data[1])
                                .doubleValue();

                        revenue.put("monthNumber",
                                monthNumber);

                        revenue.put("month",
                                months[monthNumber - 1]);

                        revenue.put("revenue",
                                totalRevenue);

                        revenue.put("revenueInK",
                                (totalRevenue / 1000)
                                + "K");

                        return revenue;

                    }).collect(Collectors.toList());

            Double totalRevenue =
                    revenueData.stream()
                    .mapToDouble(data ->
                            ((Number) data[1])
                            .doubleValue())
                    .sum();

            Map<String, Object> highestRevenueMonth =
                    new HashMap<>();

            revenueData.stream()
                    .max((a, b) -> Double.compare(
                            ((Number) a[1]).doubleValue(),
                            ((Number) b[1]).doubleValue()))
                    .ifPresent(data -> {

                        Integer monthNumber =
                                (Integer) data[0];

                        Double revenue =
                                ((Number) data[1])
                                .doubleValue();

                        highestRevenueMonth.put(
                                "month",
                                months[monthNumber - 1]);

                        highestRevenueMonth.put(
                                "revenue",
                                revenue);
                    });

            Map<String, Object> revenueResponse =
                    new HashMap<>();

            revenueResponse.put("doctorId",
                    doctorId);

            revenueResponse.put("year",
                    year);

            revenueResponse.put("totalRevenue",
                    totalRevenue);

            revenueResponse.put("highestRevenueMonth",
                    highestRevenueMonth);

            revenueResponse.put("monthlyRevenue",
                    revenueList);

            ApiResponse<Map<String, Object>> response =
                    new ApiResponse<>(
                            "200",
                            "Doctor Revenue Fetched Successfully",
                            revenueResponse
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "500",
                            "Error Fetching Revenue : "
                                    + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }
}