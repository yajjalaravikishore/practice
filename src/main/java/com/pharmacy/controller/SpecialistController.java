package com.pharmacy.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pharmacy.dto.ApiResponse;
import com.pharmacy.entity.Specialist;
import com.pharmacy.repository.SpecialistRepository;

@RestController
@RequestMapping("/Specialist")
public class SpecialistController
{
    @Autowired
    private SpecialistRepository specialistRepository;

    @PostMapping("/addSpecialist")
    public ResponseEntity<?> addSpecialist(@RequestBody Specialist specialist)
    {
        try
        {
            if (specialist == null || specialist.getSpecialistName().isEmpty()||specialist.getSpecialistName()==null)
            {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>("400", "Specialist cannot be empty", null));
            }
            if (specialistRepository.existsBySpecialistName(specialist.getSpecialistName()))
            {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>("400", "Specialist already exists", null));
            }
           
            Specialist savedSpel = specialistRepository.save(specialist);
            return ResponseEntity.ok()
                    .body(new ApiResponse<>("200", "Specialist created successfully", savedSpel));
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>("500", e.getMessage(), null));
        }
    }

    @GetMapping("/getAllSpecialist")
    public ResponseEntity<?> getAllSpecialist()
    {
        try
        {
            List<Specialist> specialists = specialistRepository.findAll();
            if (specialists.isEmpty())
            {
                return ResponseEntity.status(404)
                        .body(new ApiResponse<>("404", "No specialists found", null));
            }
            return ResponseEntity.ok()
                    .body(new ApiResponse<>("200", "Specialists fetched successfully", specialists));
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>("500", e.getMessage(), null));
        }
    }

    @GetMapping("/getSpecialist")
    public ResponseEntity<?> getSpecialist(@RequestParam Long id)
    {
        try
        {
            if (id == null)
            {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>("400", "ID cannot be empty", null));
            }
            Optional<Specialist> specialist = specialistRepository.findById(id);
            if (specialist.isEmpty())
            {
                return ResponseEntity.status(404)
                        .body(new ApiResponse<>("404", "Specialist not found", null));
            }
            return ResponseEntity.ok()
                    .body(new ApiResponse<>("200", "Specialist fetched successfully", specialist.get()));
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>("500", e.getMessage(), null));
        }
    }
}