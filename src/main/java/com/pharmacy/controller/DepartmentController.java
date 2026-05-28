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
import com.pharmacy.entity.Department;
import com.pharmacy.repository.DepartmentRepository;

@RestController
@RequestMapping("/Department")
public class DepartmentController
{
    @Autowired
    private DepartmentRepository departmentRepository;

    @PostMapping("/addDepartment")
    public ResponseEntity<?> addDepartment(@RequestBody Department department)
    {
        try
        {
            if (department == null || department.getDepartmentName().isEmpty()||department.getDepartmentName()==null)
            {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>("400", "Department cannot be empty", null));
            }
            if (departmentRepository.existsByDepartmentName(department.getDepartmentName()))
            {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>("400", "Department already exists", null));
            }
            
            Department savedDept = departmentRepository.save(department);
            return ResponseEntity.ok()
                    .body(new ApiResponse<>("200", "Department created successfully", savedDept));
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>("500", e.getMessage(), null));
        }
    }

    @GetMapping("/getAllDepartment")
    public ResponseEntity<?> getAllDepartment()
    {
        try
        {
            List<Department> departments = departmentRepository.findAll();
            if (departments.isEmpty())
            {
                return ResponseEntity.status(404)
                        .body(new ApiResponse<>("404", "No departments found", null));
            }
            return ResponseEntity.ok()
                    .body(new ApiResponse<>("200", "Departments fetched successfully", departments));
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>("500", e.getMessage(), null));
        }
    }

    @GetMapping("/getDepartment")
    public ResponseEntity<?> getDepartment(@RequestParam Long id)
    {
        try
        {
            if (id == null)
            {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>("400", "ID cannot be empty", null));
            }
            Optional<Department> department = departmentRepository.findById(id);
            if (department.isEmpty())
            {
                return ResponseEntity.status(404)
                        .body(new ApiResponse<>("404", "Department not found", null));
            }
            return ResponseEntity.ok()
                    .body(new ApiResponse<>("200", "Department fetched successfully", department.get()));
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>("500", e.getMessage(), null));
        }
    }
}