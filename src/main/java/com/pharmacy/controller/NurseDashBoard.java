package com.pharmacy.controller;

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

import com.pharmacy.dto.ApiResponse;
import com.pharmacy.entity.NurseAppointment;
import com.pharmacy.repository.NurseAppointmentRepository;


@RestController
@RequestMapping("/NurseDashBoard")
public class NurseDashBoard {

    @Autowired
    private NurseAppointmentRepository nurseAppointmentRepository;

    // ==========================================================
    // PATIENTS REGISTERED
    // ==========================================================

    @GetMapping("/nurseByIdpatientsRegistered")
    public ResponseEntity<ApiResponse<?>> getPatientsRegistered(
            @RequestParam Long nurseId) {

        try {

            Long count =
                    nurseAppointmentRepository
                    .countDistinctPatientsByNurse(nurseId);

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
                            "Error Fetching Patients Registered Count : "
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

    @GetMapping("/nurseByIdcompletedConsultations")
    public ResponseEntity<ApiResponse<?>> getCompletedConsultations(
            @RequestParam Long nurseId) {

        try {

            Long count =
                    nurseAppointmentRepository
                    .countByNurse_IdAndStatus(
                            nurseId,
                            "COMPLETED"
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

    @GetMapping("/nurseByIdpendingConsultations")
    public ResponseEntity<ApiResponse<?>> getPendingConsultations(
            @RequestParam Long nurseId) {

        try {

            Long count =
                    nurseAppointmentRepository
                    .countByNurse_IdAndStatus(
                            nurseId,
                            "PENDING"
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

    @GetMapping("/nurseByIdfemalePatients")
    public ResponseEntity<ApiResponse<?>> getFemalePatients(
            @RequestParam Long nurseId) {

        try {

            Long count =
                    nurseAppointmentRepository
                    .countFemalePatients(nurseId);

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

    @GetMapping("/nurseByIdmalePatients")
    public ResponseEntity<ApiResponse<?>> getMalePatients(
            @RequestParam Long nurseId) {

        try {

            Long count =
                    nurseAppointmentRepository
                    .countMalePatients(nurseId);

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
    // NURSE UPCOMING PATIENTS
    // ==========================================================

    @GetMapping("/nurseByIdupcomingPatients")
    public ResponseEntity<ApiResponse<?>> getNurseUpcomingPatients(
            @RequestParam Long nurseId) {

        try {

            List<NurseAppointment> appointments =
                    nurseAppointmentRepository
                    .findByNurse_IdAndStatusOrderByStartConsultingAsc(
                            nurseId,
                            "PENDING"
                    );

            List<Map<String, Object>> patientList =
                    appointments.stream().map(a -> {

                        Map<String, Object> patient =
                                new HashMap<>();

                        patient.put("appointmentId",
                                a.getId());

                        patient.put("patientId",
                                a.getPatient().getId());

                        patient.put("patientName",
                                a.getPatient().getFirstName()
                                + " "
                                + a.getPatient().getLastName());

                        patient.put("nurseName",
                                a.getNurse().getFirstName()
                                + " "
                                + a.getNurse().getLastName());

                        patient.put("appointmentStart",
                                a.getStartConsulting());

                        patient.put("appointmentEnd",
                                a.getEndConsulting());

                        patient.put("status",
                                a.getStatus());

                        patient.put("fees",
                                a.getFees());

                        patient.put("reason",
                                a.getReason());

                        patient.put("notes",
                                a.getNotes());

                        patient.put("mode",
                                a.getMode());

                        return patient;

                    }).collect(Collectors.toList());

            // NEXT PATIENT

            Map<String, Object> nextPatient =
                    new HashMap<>();

            if (!appointments.isEmpty()) {

                NurseAppointment next =
                        appointments.get(0);

                nextPatient.put("appointmentId",
                        next.getId());

                nextPatient.put("patientId",
                        next.getPatient().getId());

                nextPatient.put("patientName",
                        next.getPatient().getFirstName()
                        + " "
                        + next.getPatient().getLastName());

                nextPatient.put("appointmentStart",
                        next.getStartConsulting());

                nextPatient.put("appointmentEnd",
                        next.getEndConsulting());

                nextPatient.put("status",
                        next.getStatus());

                nextPatient.put("fees",
                        next.getFees());

                nextPatient.put("reason",
                        next.getReason());

                nextPatient.put("notes",
                        next.getNotes());

                nextPatient.put("mode",
                        next.getMode());
            }

            Map<String, Object> finalData =
                    new HashMap<>();

            finalData.put("count",
                    patientList.size());

            finalData.put("nextPatient",
                    nextPatient);

            finalData.put("patients",
                    patientList);

            ApiResponse<Map<String, Object>> response =
                    new ApiResponse<>(
                            "200",
                            "Upcoming Patients Fetched Successfully",
                            finalData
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
    // NURSE REVENUE DASHBOARD
    // ==========================================================

    @GetMapping("/nurseRevenue")
    public ResponseEntity<ApiResponse<?>> getNurseRevenue(
            @RequestParam Long nurseId,
            @RequestParam int year) {

        try {

            List<Object[]> revenueData =
                    nurseAppointmentRepository
                    .getNurseRevenueByYear(
                            nurseId,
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
                    .max((a, b) ->
                            Double.compare(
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

            revenueResponse.put("nurseId",
                    nurseId);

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
                            "Nurse Revenue Fetched Successfully",
                            revenueResponse
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            ApiResponse<String> response =
                    new ApiResponse<>(
                            "500",
                            "Error Fetching Nurse Revenue : "
                                    + e.getMessage(),
                            null
                    );

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }
 // ==========================================================
 // WEEKLY PATIENT ANALYTICS API
 // ==========================================================
 // ==========================================================
 // CURRENT WEEK PATIENT ANALYTICS
 // ==========================================================

 @GetMapping("/currentWeekPatientsChart")
 public ResponseEntity<ApiResponse<?>> getCurrentWeekPatientsChart(
         @RequestParam Long nurseId) {

     try {

         String[] days = {
                 "Monday",
                 "Tuesday",
                 "Wednesday",
                 "Thursday",
                 "Friday",
                 "Saturday",
                 "Sunday"
         };

         int[] mysqlDays = {2, 3, 4, 5, 6, 7, 1};

         List<Map<String, Object>> chartData =
                 new java.util.ArrayList<>();

         for (int i = 0; i < 7; i++) {

             Long count =
                     nurseAppointmentRepository
                     .countCurrentWeekPatientsByDay(
                             nurseId,
                             mysqlDays[i]
                     );

             Map<String, Object> data =
                     new HashMap<>();

             data.put("day",
                     days[i]);

             data.put("patients",
                     count);

             chartData.add(data);
         }

         ApiResponse<List<Map<String, Object>>> response =
                 new ApiResponse<>(
                         "200",
                         "Current Week Patient Analytics Fetched Successfully",
                         chartData
                 );

         return ResponseEntity.ok(response);

     } catch (Exception e) {

         ApiResponse<String> response =
                 new ApiResponse<>(
                         "500",
                         "Error Fetching Current Week Analytics : "
                                 + e.getMessage(),
                         null
                 );

         return ResponseEntity.status(
                 HttpStatus.INTERNAL_SERVER_ERROR)
                 .body(response);
     }
 }
//==========================================================
//CURRENT MONTH + WEEKDAY PATIENT ANALYTICS
//==========================================================

@GetMapping("/currentMonthWeekdayPatientsChart")
public ResponseEntity<ApiResponse<?>> getCurrentMonthWeekdayPatientsChart(
      @RequestParam Long nurseId) {

  try {

      String currentMonth =
              java.time.LocalDate.now()
              .getMonth()
              .toString();

      String[] weekDays = {
              "Sunday",
              "Monday",
              "Tuesday",
              "Wednesday",
              "Thursday",
              "Friday",
              "Saturday"
      };

      List<Map<String, Object>> weeklyData =
              new java.util.ArrayList<>();


      // LOOP WEEK DAYS
      for (int day = 1; day <= 7; day++) {

          Long count =
                  nurseAppointmentRepository
                  .countCurrentMonthPatientsByWeekDay(
                          nurseId,
                          day
                  );

          Map<String, Object> dayData =
                  new HashMap<>();

          dayData.put("day",
                  weekDays[day - 1]);

          dayData.put("patients",
                  count);

          weeklyData.add(dayData);
      }


      Map<String, Object> finalResponse =
              new HashMap<>();

      finalResponse.put("month",
              currentMonth);

      finalResponse.put("weeklyData",
              weeklyData);


      ApiResponse<Map<String, Object>> response =
              new ApiResponse<>(
                      "200",
                      "Current Month Weekday Analytics Fetched Successfully",
                      finalResponse
              );

      return ResponseEntity.ok(response);

  } catch (Exception e) {

      ApiResponse<String> response =
              new ApiResponse<>(
                      "500",
                      "Error Fetching Analytics : "
                              + e.getMessage(),
                      null
              );

      return ResponseEntity.status(
              HttpStatus.INTERNAL_SERVER_ERROR)
              .body(response);
  }
}
}