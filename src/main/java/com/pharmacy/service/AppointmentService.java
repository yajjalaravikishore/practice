package com.pharmacy.service;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pharmacy.Enum.Status;
import com.pharmacy.dto.AppointmentRequestDTO;
import com.pharmacy.dto.AppointmentResponseDTO;
import com.pharmacy.dto.AvailableSlotsResponseDTO;
import com.pharmacy.dto.PaymentStatus;
import com.pharmacy.dto.PaymentVerificationRequestDTO;
import com.pharmacy.dto.RazorpayOrderResponseDTO;
import com.pharmacy.entity.AdditionalInformation;
import com.pharmacy.entity.Appointments;
import com.pharmacy.entity.Doctor;
import com.pharmacy.entity.Patient;
import com.pharmacy.exception.DuplicateBookingException;
import com.pharmacy.exception.InvalidAppointmentException;
import com.pharmacy.exception.ResourceNotFoundException;
import com.pharmacy.exception.SlotAlreadyBookedException;
import com.pharmacy.repository.AdditionalInformationRepository;
import com.pharmacy.repository.AppointmentRepository;
import com.pharmacy.repository.DoctorRepository;
import com.pharmacy.repository.PatientRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import io.jsonwebtoken.security.InvalidKeyException;

@Service
public class AppointmentService {

    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired 
    private AppointmentRepository appointmentRepository;
    @Autowired 
    private AdditionalInformationRepository additionalInformationRepository;
    
    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

//    // ═══════════════════════════════════════════════════════════════════════
//    //  BOOK APPOINTMENT
//    // ═══════════════════════════════════════════════════════════════════════
//    @Transactional  // Prevents race-condition double bookings
//    public AppointmentResponseDTO bookAppointment(AppointmentRequestDTO req) {
//
//        // ── VALIDATION 1: Date must not be in the past ───────────────────
//        if (req.getDate().isBefore(LocalDate.now())) {
//            throw new InvalidAppointmentException(
//                "Appointment date cannot be in the past. Please select today or a future date.");
//        }
//
//        // If today, time must be in the future (at least 30 min from now)
//        if (req.getDate().isEqual(LocalDate.now())) {
//            LocalTime minimumTime = LocalTime.now().plusMinutes(30);
//            if (req.getTime().isBefore(minimumTime)) {
//                throw new InvalidAppointmentException(
//                    "For today's appointments, please book at least 30 minutes in advance. " +
//                    "Earliest available time today: " + minimumTime.withSecond(0).withNano(0));
//            }
//        }
//
//        // ── VALIDATION 2: Patient must exist ────────────────────────────
//        Patient patient = patientRepository.findById(req.getPatientId())
//                .orElseThrow(() -> new ResourceNotFoundException(
//                    "Patient not found with ID: " + req.getPatientId()));
//
//        // ── VALIDATION 3: Doctor must exist ─────────────────────────────
//        Doctor doctor = doctorRepository.findById(req.getDoctorId())
//                .orElseThrow(() -> new ResourceNotFoundException(
//                    "Doctor not found with ID: " + req.getDoctorId()));
//
//        // ── VALIDATION 4: Doctor shift info must exist ───────────────────
//        AdditionalInformation info = additionalInformationRepository
//                .findByDoctor_Id(req.getDoctorId())
//                .orElseThrow(() -> new ResourceNotFoundException(
//                    "Doctor's schedule is not configured yet. " +
//                    "Please contact the clinic to confirm availability."));
//
//        // ── VALIDATION 5: Shift times must be configured ─────────────────
//        if (info.getStartTime() == null || info.getEndTime() == null) {
//            throw new InvalidAppointmentException(
//                "Doctor's working hours are not set up. Please contact the clinic.");
//        }
//
//        if (info.getConsultDuration() == null || info.getConsultDuration() <= 0) {
//            throw new InvalidAppointmentException(
//                "Doctor's consultation duration is not configured. Please contact the clinic.");
//        }
//
//        LocalTime shiftStart   = info.getStartTime();
//        LocalTime shiftEnd     = info.getEndTime();
//        long durationMinutes   = info.getConsultDuration().longValue();
//        LocalTime appointmentEnd = req.getTime().plusMinutes(durationMinutes);
//
//        // ── VALIDATION 6: Requested time must be within shift ────────────
//        if (req.getTime().isBefore(shiftStart)) {
//            throw new InvalidAppointmentException(
//                "Doctor's shift starts at " + shiftStart + ". " +
//                "You requested " + req.getTime() + " which is before the shift starts.");
//        }
//
//        if (appointmentEnd.isAfter(shiftEnd)) {
//            throw new InvalidAppointmentException(
//                "Appointment would end at " + appointmentEnd +
//                " but doctor's shift ends at " + shiftEnd + ". " +
//                "Please choose an earlier slot. Last bookable slot: " +
//                shiftEnd.minusMinutes(durationMinutes));
//        }
//
//        // ── VALIDATION 7: No duplicate booking by same patient ───────────
//        Optional<Appointments> duplicateCheck =
//                appointmentRepository.findByPatient_IdAndDoctor_IdAndDateAndTime(
//                        req.getPatientId(), req.getDoctorId(), req.getDate(), req.getTime());
//
//        if (duplicateCheck.isPresent()) {
//            throw new DuplicateBookingException(
//                "You already have an appointment with this doctor at " +
//                req.getTime() + " on " + req.getDate() + ".");
//        }
//
//        // ── VALIDATION 8: Slot overlap check (core booking logic) ────────
//        List<Appointments> existingAppointments =
//                appointmentRepository.findByDoctor_IdAndDate(req.getDoctorId(), req.getDate());
//
//        for (Appointments existing : existingAppointments) {
//            // Skip cancelled appointments - those slots are free again
//            if (existing.getStatus() == Status.CANCELLED) {
//                continue;
//            }
//
//            LocalTime existingStart = existing.getTime();
//            LocalTime existingEnd   = existingStart.plusMinutes(durationMinutes);
//
//            // Overlap condition: new slot starts before existing ends AND new slot ends after existing starts
//            boolean overlaps = req.getTime().isBefore(existingEnd)
//                             && appointmentEnd.isAfter(existingStart);
//
//            if (overlaps) {
//                throw new SlotAlreadyBookedException(
//                    "The slot at " + req.getTime() + " on " + req.getDate() +
//                    " is already booked (taken until " + existingEnd + "). " +
//                    "Next available slot may be at " + existingEnd + ".");
//            }
//        }
//
//        // ── ALL VALIDATIONS PASSED — Save appointment ────────────────────
//        Appointments appointment = new Appointments();
//        appointment.setPatient(patient);
//        appointment.setDoctor(doctor);
//        appointment.setGender(req.getGender());
//        appointment.setAge(req.getAge());
//        appointment.setDate(req.getDate());
//        appointment.setTime(req.getTime());
//        //appointment.setEndTime(appointmentEnd);
//        appointment.setReason(req.getReason());
//        appointment.setNotes(req.getNotes());
//        appointment.setStatus(Status.PENDING);
//        appointment.setMode(req.getMode());
//       
//       // appointment.setMode(info.getMode() != null ? info.getMode() : "OFFLINE");
//
//        // Online consult: generate a placeholder meeting link
//        if ("ONLINE".equalsIgnoreCase(info.getMode())) {
//            String meetingLink = "https://meet.pharmacy.com/consult/"
//                    + doctor.getId() + "-" + req.getDate() + "-"
//                    + req.getTime().getHour() + req.getTime().getMinute();
//            appointment.setMeetingLink(meetingLink);
//        }
//
//        Appointments saved = appointmentRepository.save(appointment);
//        return mapToResponseDTO(saved, "Appointment booked successfully! Status: PENDING — awaiting doctor confirmation.");
//    }
    public List<AppointmentResponseDTO> getPendingAppointmentsByDoctor(Long doctorId) {

        // Check doctor exists
        doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor not found with ID: " + doctorId));

        List<Appointments> appointments =
                appointmentRepository.findByDoctor_IdAndStatus(
                        doctorId,
                        Status.PENDING);

        return appointments.stream()
                .map(app -> mapToResponseDTO(app, "Pending Appointment"))
                .toList();
    }
    public List<AppointmentResponseDTO> getCompleteAppointmentsByDoctor(Long doctorId) {

        // Check doctor exists
        doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Doctor not found with ID: " + doctorId));

        List<Appointments> appointments =
                appointmentRepository.findByDoctor_IdAndStatus(
                        doctorId,
                        Status.COMPLETED);

        return appointments.stream()
                .map(app -> mapToResponseDTO(app, "Pending Appointment"))
                .toList();
    }
//    // ═══════════════════════════════════════════════════════════════════════
//    //  CONFIRM APPOINTMENT (Doctor action)
//    // ═══════════════════════════════════════════════════════════════════════
//    @Transactional
//    public AppointmentResponseDTO confirmAppointment(Long appointmentId) {
//        Appointments appointment = findById(appointmentId);
//
//        if (appointment.getStatus() != Status.PENDING) {
//            throw new InvalidAppointmentException(
//                "Only PENDING appointments can be confirmed. " +
//                "Current status: " + appointment.getStatus());
//        }
//
//        appointment.setStatus(Status.CONFIRMED);
//        return mapToResponseDTO(appointmentRepository.save(appointment),
//                "Appointment confirmed successfully.");
//    }
    
    @Transactional
    public AppointmentResponseDTO confirmAppointment(Long appointmentId, Long patientId, Long doctorId) {
        Appointments appointment = findById(appointmentId);

        // Validate patientId matches
        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new InvalidAppointmentException(
                "Patient ID " + patientId + " does not match the appointment's patient.");
        }
        // Validate doctorId matches
        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new InvalidAppointmentException(
                "Doctor ID " + doctorId + " does not match the appointment's doctor.");
        }
        // Validate status
        if (appointment.getStatus() != Status.PENDING) {
            throw new InvalidAppointmentException(
                "Only PENDING appointments can be confirmed. " +
                "Current status: " + appointment.getStatus());
        }

        appointment.setStatus(Status.CONFIRMED);
        return mapToResponseDTO(appointmentRepository.save(appointment),
                "Appointment confirmed successfully.");
    }

//    // ═══════════════════════════════════════════════════════════════════════
//    //  CANCEL APPOINTMENT (Patient or Doctor action)
//    // ═══════════════════════════════════════════════════════════════════════
    @Transactional
    public AppointmentResponseDTO cancelAppointment(Long appointmentId,
                                                     String reason,
                                                     String cancelledBy) {
        Appointments appointment = findById(appointmentId);

        if (appointment.getStatus() == Status.COMPLETED) {
            throw new InvalidAppointmentException(
                "A completed appointment cannot be cancelled.");
        }

        if (appointment.getStatus() == Status.CANCELLED) {
            throw new InvalidAppointmentException(
                "This appointment is already cancelled.");
        }

        // Cannot cancel appointment that starts within 1 hour (if patient is cancelling)
        if ("PATIENT".equalsIgnoreCase(cancelledBy)) {
            LocalDate today = LocalDate.now();
            LocalTime now   = LocalTime.now();
            if (appointment.getDate().isEqual(today)
                    && appointment.getTime().isBefore(now.plusHours(1))) {
                throw new InvalidAppointmentException(
                    "Appointments cannot be cancelled less than 1 hour before the scheduled time.");
            }
        }

//        appointment.setStatus(AppointmentStatus.CANCELLED);
//        appointment.setCancellationReason(reason);
//        appointment.setCancelledBy(cancelledBy.toUpperCase());
        return mapToResponseDTO(appointmentRepository.save(appointment),
                "Appointment cancelled successfully.");
    }

//    // ═══════════════════════════════════════════════════════════════════════
//    //  COMPLETE APPOINTMENT (Doctor action)
//    // ═══════════════════════════════════════════════════════════════════════
//    @Transactional
//    public AppointmentResponseDTO completeAppointment(Long appointmentId) {
//        Appointments appointment = findById(appointmentId);
//
//        if (appointment.getStatus() != Status.CONFIRMED) {
//            throw new InvalidAppointmentException(
//                "Only CONFIRMED appointments can be marked as completed. " +
//                "Current status: " + appointment.getStatus());
//        }
//
//        appointment.setStatus(Status.COMPLETED);
//        return mapToResponseDTO(appointmentRepository.save(appointment),
//                "Appointment marked as completed.");
//    }
    @Transactional
    public AppointmentResponseDTO completeAppointment(Long appointmentId, Long patientId, Long doctorId) {
        Appointments appointment = findById(appointmentId);

        // Validate patientId matches
        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new InvalidAppointmentException(
                "Patient ID " + patientId + " does not match the appointment's patient.");
        }

        // Validate doctorId matches
        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new InvalidAppointmentException(
                "Doctor ID " + doctorId + " does not match the appointment's doctor.");
        }

        // Validate status
        if (appointment.getStatus() != Status.CONFIRMED) {
            throw new InvalidAppointmentException(
                "Only CONFIRMED appointments can be marked as completed. " +
                "Current status: " + appointment.getStatus());
        }

        appointment.setStatus(Status.COMPLETED);
        return mapToResponseDTO(appointmentRepository.save(appointment),
                "Appointment completed. Patient must now pay ₹"
                + appointment.getAmount() + " to complete the payment.");
    }

//    // ═══════════════════════════════════════════════════════════════════════
//    //  MARK NO-SHOW (Doctor action)
//    // ═══════════════════════════════════════════════════════════════════════
//    @Transactional
    public AppointmentResponseDTO markNoShow(Long appointmentId) {
        Appointments appointment = findById(appointmentId);

        if (appointment.getStatus() != Status.CONFIRMED) {
            throw new InvalidAppointmentException(
                "Only CONFIRMED appointments can be marked as no-show.");
        }

        appointment.setStatus(Status.NO_SHOW);
        return mapToResponseDTO(appointmentRepository.save(appointment),
                "Appointment marked as no-show.");
    }

    // ═══════════════════════════════════════════════════════════════════════
//    //  GET NEXT AVAILABLE SLOTS (for a doctor on a date)
//    // ═══════════════════════════════════════════════════════════════════════
    public List<LocalTime> getAvailableSlotsdata(Long doctorId, LocalDate date) {

        // ── Date must not be past ────────────────────────────────────────
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidAppointmentException(
                "Cannot fetch slots for a past date.");
        }

        // ── Doctor and shift info must exist ─────────────────────────────
        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Doctor not found with ID: " + doctorId));

        AdditionalInformation info = additionalInformationRepository
                .findByDoctor_Id(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Doctor schedule not configured."));

        LocalTime shiftStart     = info.getStartTime();
        LocalTime shiftEnd       = info.getEndTime();
        long durationMinutes     = info.getConsultDuration().longValue();

        // ── Get all already-booked times for this doctor+date ─────────────
        List<LocalTime> bookedTimes =
                appointmentRepository.findBookedTimesByDoctorAndDate(doctorId, date);

        // ── Walk shift window in duration steps, collect free slots ───────
        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime slot = shiftStart;

        while (!slot.plusMinutes(durationMinutes).isAfter(shiftEnd)) {
            final LocalTime currentSlot = slot;
            final LocalTime currentEnd  = slot.plusMinutes(durationMinutes);

            // Check if any booked time overlaps this slot
            boolean isTaken = bookedTimes.stream().anyMatch(booked -> {
                LocalTime bookedEnd = booked.plusMinutes(durationMinutes);
                return currentSlot.isBefore(bookedEnd) && currentEnd.isAfter(booked);
            });

            // For today, only include future slots (at least 30 min ahead)
            boolean isFuture = !date.isEqual(LocalDate.now())
                    || slot.isAfter(LocalTime.now().plusMinutes(30));

            if (!isTaken && isFuture) {
                availableSlots.add(slot);
            }

            slot = slot.plusMinutes(durationMinutes);
        }

        return availableSlots;
    }
//
//    // ═══════════════════════════════════════════════════════════════════════
//    //  GET APPOINTMENT BY ID
//    // ═══════════════════════════════════════════════════════════════════════
    public AppointmentResponseDTO getAppointmentById(Long appointmentId) {
        return mapToResponseDTO(findById(appointmentId), null);
    }
//
//    // ═══════════════════════════════════════════════════════════════════════
//    //  GET ALL APPOINTMENTS FOR PATIENT
//    // ═══════════════════════════════════════════════════════════════════════
    public List<AppointmentResponseDTO> getPatientAppointments(Long patientId) {
        patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Patient not found with ID: " + patientId));

        return appointmentRepository
                .findByPatient_IdOrderByDateAscTimeAsc(patientId)
                .stream()
                .map(a -> mapToResponseDTO(a, null))
                .collect(Collectors.toList());
    }

//    // ═══════════════════════════════════════════════════════════════════════
//    //  GET ALL APPOINTMENTS FOR DOCTOR
//    // ═══════════════════════════════════════════════════════════════════════
    public List<AppointmentResponseDTO> getDoctorAppointments(Long doctorId) {
        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Doctor not found with ID: " + doctorId));

        return appointmentRepository
                .findByDoctor_IdOrderByDateAscTimeAsc(doctorId)
                .stream()
                .map(a -> mapToResponseDTO(a, null))
                .collect(Collectors.toList());
    }

//    // ═══════════════════════════════════════════════════════════════════════
//    //  GET UPCOMING APPOINTMENTS FOR PATIENT
//    // ═══════════════════════════════════════════════════════════════════════
    public List<AppointmentResponseDTO> getUpcomingPatientAppointments(Long patientId) {
        return appointmentRepository
                .findByPatient_IdAndDateGreaterThanEqualOrderByDateAscTimeAsc(
                        patientId, LocalDate.now())
                .stream()
                .map(a -> mapToResponseDTO(a, null))
                .collect(Collectors.toList());
    }

//    // ═══════════════════════════════════════════════════════════════════════
//    //  PRIVATE HELPERS
    // ═══════════════════════════════════════════════════════════════════════

    private Appointments findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Appointment not found with ID: " + id));
    }

    private AppointmentResponseDTO mapToResponseDTO(Appointments a, String message) {
        AppointmentResponseDTO dto = new AppointmentResponseDTO();
        dto.setAppointmentId(a.getAppointmentId());
        dto.setPatientId(a.getPatient().getId());
        dto.setPatientName(a.getPatient().getFirstName() + " " + a.getPatient().getLastName());
        dto.setDoctorId(a.getDoctor().getId());
        dto.setDoctorName(a.getDoctor().getFirstName() + " " + a.getDoctor().getLastName());
        dto.setGender(a.getGender());
        dto.setAge(a.getAge());
        dto.setDate(a.getDate());
        dto.setTime(a.getTime());
       // dto.setEndTime(a.getEndTime());
        dto.setStatus(a.getStatus());
        dto.setReason(a.getReason());
        dto.setNotes(a.getNotes());
        //dto.setMode(a.getMode());
        dto.setMeetingLink(a.getMeetingLink());
       // dto.setCreatedAt(a.getCreatedAt());
        if (message != null) dto.setMessage(message);
        return dto;
    }
    
    
    
    
    
    public AvailableSlotsResponseDTO getAvailableSlots(Long doctorId, LocalDate date) {
    	 
        // Date must not be in the past
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidAppointmentException(
                "Cannot fetch slots for a past date. Please select today or a future date.");
        }
 
        // Doctor must exist
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Doctor not found with ID: " + doctorId));
 
        // Doctor shift info must exist
        AdditionalInformation info = additionalInformationRepository
                .findByDoctor_Id(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Doctor's schedule is not configured yet. Please contact the clinic."));
 
        if (info.getStartTime() == null || info.getEndTime() == null) {
            throw new InvalidAppointmentException(
                "Doctor's working hours are not set up. Please contact the clinic.");
        }
 
        if (info.getConsultDuration() == null || info.getConsultDuration() <= 0) {
            throw new InvalidAppointmentException(
                "Doctor's consultation duration is not configured.");
        }
 
        LocalTime shiftStart   = info.getStartTime();
        LocalTime shiftEnd     = info.getEndTime();
        long durationMins      = info.getConsultDuration().longValue();
 
        // Get all booked times for this doctor on this date (excluding CANCELLED)
        List<LocalTime> bookedTimes = appointmentRepository
                .findBookedTimesByDoctorAndDate(doctorId, date, Status.CANCELLED);
 
        // Walk shift window in duration steps — collect only FREE slots
        List<LocalTime> freeSlots  = new ArrayList<>();
        int totalSlots             = 0;
        LocalTime slot             = shiftStart;
 
        while (!slot.plusMinutes(durationMins).isAfter(shiftEnd)) {
 
            totalSlots++;
            final LocalTime currentSlot = slot;
            final LocalTime currentEnd  = slot.plusMinutes(durationMins);
 
            // Check if any booked time overlaps this slot window
            boolean isTaken = bookedTimes.stream().anyMatch(booked -> {
                LocalTime bookedEnd = booked.plusMinutes(durationMins);
                // Overlap: slot starts before booked ends AND slot ends after booked starts
                return currentSlot.isBefore(bookedEnd) && currentEnd.isAfter(booked);
            });
 
            // For today — only show slots at least 30 min from now
            boolean isFuture = !date.isEqual(LocalDate.now())
                    || slot.isAfter(LocalTime.now().plusMinutes(30));
 
            if (!isTaken && isFuture) {
                freeSlots.add(slot);
            }
 
            slot = slot.plusMinutes(durationMins);
        }
 
        // Build response
        AvailableSlotsResponseDTO response = new AvailableSlotsResponseDTO();
        response.setDoctorId(doctor.getId());
        response.setDoctorName(doctor.getFirstName() + " " + doctor.getLastName());
        response.setSpecialistName(doctor.getSpecialistName());
        response.setDepartmentName(doctor.getDepartmentName());
        response.setMode(info.getMode() != null ? info.getMode() : "OFFLINE");
        response.setDate(date);
        response.setShiftStart(shiftStart);
        response.setShiftEnd(shiftEnd);
        response.setConsultDurationMinutes(durationMins);
        response.setTotalSlots(totalSlots);
        response.setBookedSlots(bookedTimes.size());
        response.setAvailableSlots(freeSlots.size());
        response.setSlots(freeSlots);
 
        return response;
    }
 
    // ═══════════════════════════════════════════════════════════════════════
    // STEP 2 — BOOK APPOINTMENT
    // Patient picks a slot from available-slots response and submits booking.
    // URL: POST /api/auth/Appointments/book
    // ═══════════════════════════════════════════════════════════════════════
    
    public Map<String, Object> getDoctorFee(Long doctorId) {
        AdditionalInformation info = additionalInformationRepository
                .findByDoctor_Id(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Doctor's information not found for ID: " + doctorId));

        Map<String, Object> response = new HashMap<>();
        response.put("doctorId", doctorId);
        response.put("fee", info.getFee());
        response.put("mode", info.getMode());
        response.put("consultDuration", info.getConsultDuration());
        return response;
    }
    @Transactional
    public AppointmentResponseDTO bookAppointment(AppointmentRequestDTO req) {
 
        // ── VALIDATION 1: Today booking must be 30 min in advance ───────────
        if (req.getDate().isEqual(LocalDate.now())) {
            LocalTime minimumTime = LocalTime.now().plusMinutes(30);
            if (req.getTime().isBefore(minimumTime)) {
                throw new InvalidAppointmentException(
                    "For today's appointments, please book at least 30 minutes in advance. " +
                    "Earliest available time: " + minimumTime.withSecond(0).withNano(0));
            }
        }
 
        // ── VALIDATION 2: Patient must exist ────────────────────────────────
        Patient patient = patientRepository.findById(req.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Patient not found with ID: " + req.getPatientId()));
 
        // ── VALIDATION 3: Doctor must exist ─────────────────────────────────
        Doctor doctor = doctorRepository.findById(req.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Doctor not found with ID: " + req.getDoctorId()));
 
        // ── VALIDATION 4: Doctor shift info must exist ───────────────────────
        AdditionalInformation info = additionalInformationRepository
                .findByDoctor_Id(req.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Doctor's schedule is not configured yet. Please contact the clinic."));
 
        // ── VALIDATION 5: Shift fields must be configured ────────────────────
        if (info.getStartTime() == null || info.getEndTime() == null) {
            throw new InvalidAppointmentException(
                "Doctor's working hours are not set. Please contact the clinic.");
        }
        if (info.getConsultDuration() == null || info.getConsultDuration() <= 0) {
            throw new InvalidAppointmentException(
                "Doctor's consultation duration is not configured.");
        }
 
        LocalTime shiftStart     = info.getStartTime();
        LocalTime shiftEnd       = info.getEndTime();
        long      durationMins   = info.getConsultDuration().longValue();
        LocalTime appointmentEnd = req.getTime().plusMinutes(durationMins);
 
        // ── VALIDATION 6: Time must be within shift start ────────────────────
        if (req.getTime().isBefore(shiftStart)) {
            throw new InvalidAppointmentException(
                "Doctor's shift starts at " + shiftStart +
                ". Requested time " + req.getTime() + " is before shift start.");
        }
 
        // ── VALIDATION 7: Appointment must end within shift ──────────────────
        if (appointmentEnd.isAfter(shiftEnd)) {
            throw new InvalidAppointmentException(
                "Appointment would end at " + appointmentEnd +
                " but shift ends at " + shiftEnd +
                ". Last bookable slot: " + shiftEnd.minusMinutes(durationMins));
        }
 
        // ── VALIDATION 8: Same patient must not double-book ──────────────────
        Optional<Appointments> duplicate =
                appointmentRepository.findByPatient_IdAndDoctor_IdAndDateAndTime(
                        req.getPatientId(), req.getDoctorId(), req.getDate(), req.getTime());
 
        if (duplicate.isPresent()) {
            throw new DuplicateBookingException(
                "You already have an appointment with this doctor at " +
                req.getTime() + " on " + req.getDate() + ".");
        }
 
        // ── VALIDATION 9: Slot overlap check ─────────────────────────────────
        // One doctor → one patient per time slot.
        // Skip CANCELLED appointments — those slots are free again.
        List<Appointments> existingAppointments =
                appointmentRepository.findByDoctor_IdAndDate(
                        req.getDoctorId(), req.getDate());
 
        for (Appointments booked : existingAppointments) {
 
            if (booked.getStatus() == Status.CANCELLED) {
                continue; // Cancelled slot is free — skip
            }
 
            LocalTime bookedStart = booked.getTime();
            LocalTime bookedEnd   = bookedStart.plusMinutes(durationMins);
 
            // Overlap: new slot starts before existing ends AND new slot ends after existing starts
            boolean overlaps = req.getTime().isBefore(bookedEnd)
                            && appointmentEnd.isAfter(bookedStart);
 
            if (overlaps) {
                throw new SlotAlreadyBookedException(
                    "The slot at " + req.getTime() + " on " + req.getDate() +
                    " is already booked (occupied until " + bookedEnd + "). " +
                    "Please pick another slot. Next available: " + bookedEnd);
            }
        }
 
        // ── ALL VALIDATIONS PASSED — Save appointment ────────────────────────
        Appointments appointment = new Appointments();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setGender(req.getGender());
        appointment.setAge(req.getAge());
        appointment.setDate(req.getDate());
        appointment.setTime(req.getTime());
       // appointment.setEndTime(appointmentEnd);
        appointment.setReason(req.getReason());
        appointment.setNotes(req.getNotes());
        appointment.setStatus(Status.PENDING);
        appointment.setMode(info.getMode() != null ? info.getMode() : "OFFLINE");
        appointment.setPaymentMethod(req.getPaymentMethod());
        appointment.setPaymentStatus(PaymentStatus.PENDING);
        // Generate meeting link for ONLINE consults
        if ("ONLINE".equalsIgnoreCase(info.getMode())) {
            String link = "https://meet.pharmacy.com/consult/"
                    + doctor.getId() + "-"
                    + req.getDate() + "-"
                    + req.getTime().getHour()
                    + String.format("%02d", req.getTime().getMinute());
            appointment.setMeetingLink(link);
        }
 
        Appointments saved = appointmentRepository.save(appointment);
        return mapToResponse(saved,
            "Appointment booked successfully! Status: PENDING — awaiting doctor confirmation.");
    }
 
    // ═══════════════════════════════════════════════════════════════════════
    // Helper: Entity → Response DTO
    // ═══════════════════════════════════════════════════════════════════════
    private AppointmentResponseDTO mapToResponse(Appointments a, String message) {
        AppointmentResponseDTO dto = new AppointmentResponseDTO();
        dto.setAppointmentId(a.getAppointmentId());
        dto.setPatientId(a.getPatient().getId());
        dto.setPatientName(a.getPatient().getFirstName() + " " + a.getPatient().getLastName());
        dto.setDoctorId(a.getDoctor().getId());
        dto.setDoctorName(a.getDoctor().getFirstName() + " " + a.getDoctor().getLastName());
        dto.setGender(a.getGender());
        dto.setAge(a.getAge());
        dto.setDate(a.getDate());
        dto.setTime(a.getTime());
        dto.setStatus(a.getStatus());
        dto.setReason(a.getReason());
        dto.setNotes(a.getNotes());
        dto.setMode(a.getMode());
        dto.setMeetingLink(a.getMeetingLink());
        dto.setMessage(message);
        return dto;
    }
   

    @Autowired
    private RazorpayClient razorpayClient;

    @Transactional
    public RazorpayOrderResponseDTO createPaymentOrder(Long appointmentId, Long patientId) {
        Appointments appointment = findById(appointmentId);

        // ── Logs FIRST — before anything else ────────────────────────────
        System.out.println("=== CREATE ORDER HIT ===");
        System.out.println("Status: " + appointment.getStatus());
        System.out.println("PaymentStatus: " + appointment.getPaymentStatus());
        System.out.println("Amount: " + appointment.getAmount());
        System.out.println("RazorpayClient: " + razorpayClient);
        System.out.println("KeyId: " + razorpayKeyId);
        System.out.println("KeySecret: " + razorpayKeySecret);

        // Status check — must be COMPLETED
        if (appointment.getStatus() != Status.COMPLETED) {
            throw new InvalidAppointmentException(
                "Payment can only be initiated after appointment is completed. " +
                "Current status: " + appointment.getStatus());
        }

        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new InvalidAppointmentException(
                "Patient ID " + patientId + " does not match this appointment.");
        }

        // Payment check — must be PENDING
        if (appointment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new InvalidAppointmentException(
                "Payment already initiated or completed. " +
                "Current payment status: " + appointment.getPaymentStatus());
        }

        // ── NULL check on amount ──────────────────────────────────────────
        if (appointment.getAmount() == null || appointment.getAmount() <= 0) {
            throw new InvalidAppointmentException(
                "Appointment amount is not set. Cannot create payment order.");
        }

        try {
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", (int)(appointment.getAmount() * 100));
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "appt_" + appointmentId);

            System.out.println("Calling Razorpay with amount: " + (int)(appointment.getAmount() * 100));

            Order order = razorpayClient.orders.create(orderRequest);
            String razorpayOrderId = order.get("id");

            System.out.println("Razorpay Order Created: " + razorpayOrderId);

            appointment.setRazorpayOrderId(razorpayOrderId);
            appointmentRepository.save(appointment);

            RazorpayOrderResponseDTO response = new RazorpayOrderResponseDTO();
            response.setRazorpayOrderId(razorpayOrderId);
            response.setAmount(appointment.getAmount());
            response.setCurrency("INR");
            response.setKeyId(razorpayKeyId);
            response.setAppointmentId(appointmentId);
            response.setPatientName(appointment.getPatient().getLastName());
            response.setDoctorName(appointment.getDoctor().getLastName());
            return response;

        } catch (RazorpayException e) {
            System.out.println("Razorpay Error: " + e.getMessage());
            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage());
        }
    }
    // ── STEP 2: Verify Signature & Mark PAID ──────────────────────────────
    @Transactional
    public AppointmentResponseDTO verifyAndCompletePayment(PaymentVerificationRequestDTO req) {
        Appointments appointment = findById(req.getAppointmentId());

        // Status check — must be COMPLETED ← changed
        if (appointment.getStatus() != Status.COMPLETED) {
            throw new InvalidAppointmentException(
                "Payment can only be made after appointment is completed. " +
                "Current status: " + appointment.getStatus());
        }

        // Payment check — must be PENDING
        if (appointment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new InvalidAppointmentException(
                "Payment already completed. " +
                "Current payment status: " + appointment.getPaymentStatus());
        }

        // Order ID match
        if (!appointment.getRazorpayOrderId().equals(req.getRazorpayOrderId())) {
            throw new InvalidAppointmentException(
                "Order ID mismatch. Payment verification failed.");
        }

        // Signature verification
        try {
            String payload = req.getRazorpayOrderId() + "|" + req.getRazorpayPaymentId();

            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                razorpayKeySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            try {
				mac.init(secretKey);
			} catch (java.security.InvalidKeyException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }

            if (!hexString.toString().equals(req.getRazorpaySignature())) {
                appointment.setPaymentStatus(PaymentStatus.FAILED);
                appointmentRepository.save(appointment);
                throw new InvalidAppointmentException(
                    "Payment verification failed. Invalid signature.");
            }

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Signature verification error: " + e.getMessage());
        }

        appointment.setPaymentStatus(PaymentStatus.PAID);
        appointment.setRazorpayPaymentId(req.getRazorpayPaymentId());
        return mapToResponseDTO(appointmentRepository.save(appointment),
            "Payment of ₹" + appointment.getAmount() + " received successfully.");
    }

}

/*@Transactional
public AppointmentResponseDTO confirmAppointment(Long appointmentId, Long patientId, Long doctorId) {
Appointments appointment = findById(appointmentId);

if (!appointment.getPatient().getId().equals(patientId)) {
    throw new InvalidAppointmentException(
        "Patient ID " + patientId + " does not match the appointment's patient.");
}

if (!appointment.getDoctor().getId().equals(doctorId)) {
    throw new InvalidAppointmentException(
        "Doctor ID " + doctorId + " does not match the appointment's doctor.");
}

// ── NEW: Payment must be done before confirming ──────────────────
if (appointment.getPaymentStatus() != PaymentStatus.PAID) {
    throw new InvalidAppointmentException(
        "Payment is not completed yet. " +
        "Current payment status: " + appointment.getPaymentStatus() +
        ". Patient must pay ₹" + appointment.getAmount() + " before confirmation.");
}

if (appointment.getStatus() != Status.PENDING) {
    throw new InvalidAppointmentException(
        "Only PENDING appointments can be confirmed. " +
        "Current status: " + appointment.getStatus());
}

appointment.setStatus(Status.CONFIRMED);
return mapToResponseDTO(appointmentRepository.save(appointment),
        "Appointment confirmed successfully.");
}
=================================================================================
@Transactional
public AppointmentResponseDTO completeAppointment(Long appointmentId, Long patientId, Long doctorId) {
    Appointments appointment = findById(appointmentId);

    if (!appointment.getPatient().getId().equals(patientId)) {
        throw new InvalidAppointmentException(
            "Patient ID " + patientId + " does not match the appointment's patient.");
    }

    if (!appointment.getDoctor().getId().equals(doctorId)) {
        throw new InvalidAppointmentException(
            "Doctor ID " + doctorId + " does not match the appointment's doctor.");
    }

    // ── NEW: Safety check — payment must be PAID ─────────────────────
    if (appointment.getPaymentStatus() != PaymentStatus.PAID) {
        throw new InvalidAppointmentException(
            "Cannot complete appointment. Payment is not completed. " +
            "Current payment status: " + appointment.getPaymentStatus());
    }

    if (appointment.getStatus() != Status.CONFIRMED) {
        throw new InvalidAppointmentException(
            "Only CONFIRMED appointments can be marked as completed. " +
            "Current status: " + appointment.getStatus());
    }

    appointment.setStatus(Status.COMPLETED);
    return mapToResponseDTO(appointmentRepository.save(appointment),
            "Appointment marked as completed.");
}====================================================================================
@Transactional
public AppointmentResponseDTO cancelAppointment(Long appointmentId, Long patientId) {
    Appointments appointment = findById(appointmentId);

    if (!appointment.getPatient().getId().equals(patientId)) {
        throw new InvalidAppointmentException(
            "Patient ID " + patientId + " does not match the appointment's patient.");
    }

    if (appointment.getStatus() == Status.COMPLETED) {
        throw new InvalidAppointmentException(
            "COMPLETED appointments cannot be cancelled.");
    }

    if (appointment.getStatus() == Status.CANCELLED) {
        throw new InvalidAppointmentException(
            "Appointment is already CANCELLED.");
    }

    // ── NEW: If already paid → trigger Razorpay refund ───────────────
    String message = "Appointment cancelled successfully.";
    if (appointment.getPaymentStatus() == PaymentStatus.PAID) {
        try {
            JSONObject refundRequest = new JSONObject();
            refundRequest.put("amount", (int)(appointment.getAmount() * 100)); // paise

            razorpayClient.payments.refund(
                appointment.getRazorpayPaymentId(), refundRequest);

            appointment.setPaymentStatus(PaymentStatus.REFUNDED);
            message = "Appointment cancelled. ₹" + appointment.getAmount() +
                      " refund initiated to your original payment method.";

        } catch (RazorpayException e) {
            throw new RuntimeException("Refund failed: " + e.getMessage());
        }
    }

    appointment.setStatus(Status.CANCELLED);
    return mapToResponseDTO(appointmentRepository.save(appointment), message);
}*/