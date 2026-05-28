package com.pharmacy.dto;
 
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
 
public class AvailableSlotsResponseDTO {
 
    private Long doctorId;
    private String doctorName;
    private String specialistName;
    private String departmentName;
    private String mode;               // ONLINE or OFFLINE
    private LocalDate date;
    private LocalTime shiftStart;
    private LocalTime shiftEnd;
    private long consultDurationMinutes;
    private int totalSlots;            // total slots in shift
    private int bookedSlots;           // already taken
    private int availableSlots;        // free slots count
    private List<LocalTime> slots;     // list of free slot times
 
    // ── Getters & Setters ────────────────────────────────────────────────
 
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
 
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
 
    public String getSpecialistName() { return specialistName; }
    public void setSpecialistName(String specialistName) { this.specialistName = specialistName; }
 
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
 
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
 
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
 
    public LocalTime getShiftStart() { return shiftStart; }
    public void setShiftStart(LocalTime shiftStart) { this.shiftStart = shiftStart; }
 
    public LocalTime getShiftEnd() { return shiftEnd; }
    public void setShiftEnd(LocalTime shiftEnd) { this.shiftEnd = shiftEnd; }
 
    public long getConsultDurationMinutes() { return consultDurationMinutes; }
    public void setConsultDurationMinutes(long consultDurationMinutes) { this.consultDurationMinutes = consultDurationMinutes; }
 
    public int getTotalSlots() { return totalSlots; }
    public void setTotalSlots(int totalSlots) { this.totalSlots = totalSlots; }
 
    public int getBookedSlots() { return bookedSlots; }
    public void setBookedSlots(int bookedSlots) { this.bookedSlots = bookedSlots; }
 
    public int getAvailableSlots() { return availableSlots; }
    public void setAvailableSlots(int availableSlots) { this.availableSlots = availableSlots; }
 
    public List<LocalTime> getSlots() { return slots; }
    public void setSlots(List<LocalTime> slots) { this.slots = slots; }
}