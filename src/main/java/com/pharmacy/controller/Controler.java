package com.pharmacy.controller;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.pharmacy.dto.ApiResponse;
import com.pharmacy.entity.BloodGroup;
import com.pharmacy.entity.BusinessType;
import com.pharmacy.entity.Country;
import com.pharmacy.entity.Department;
import com.pharmacy.entity.EducationQualification;
import com.pharmacy.entity.KnownLanguages;
import com.pharmacy.entity.LicenseType;
import com.pharmacy.entity.OtherDocuments;
import com.pharmacy.entity.ProductCategories;
import com.pharmacy.entity.Specialist;
import com.pharmacy.repository.BloodGroupRepo;
import com.pharmacy.repository.BusinessTypeRepo;
import com.pharmacy.repository.CountryRepo;
import com.pharmacy.repository.DepartmentRepository;
import com.pharmacy.repository.EducationQualificationRepo;
import com.pharmacy.repository.KnownLanguagesRepo;
import com.pharmacy.repository.LicenseTypeRepo;
import com.pharmacy.repository.OtherDocumentsRepo;
import com.pharmacy.repository.ProductCategoriesRepo;
import com.pharmacy.repository.SpecialistRepository;



@RestController
@RequestMapping("/pharmacy")
public class Controler {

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
    
    //-----------------BloodGroup--------------
    

        @Autowired
        private BloodGroupRepo bloodGroupRepo;

        // ================= POST API =================
        @PostMapping("/bloodgroupsave")
        public ResponseEntity<?> saveBloodGroup(@RequestBody BloodGroup bloodGroup) {
            try {
                BloodGroup saved = bloodGroupRepo.save(bloodGroup);

                return new ResponseEntity<>(saved, HttpStatus.CREATED);

            } catch (Exception e) {
                return new ResponseEntity<>("Error while saving BloodGroup : " + e.getMessage(),
                        HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }

        // ================= GET BY ID =================
        @GetMapping("/bloodgroupgetById")
        public ResponseEntity<?> getBloodGroupById(@RequestParam Long id) {
            try {
                Optional<BloodGroup> bloodGroup = bloodGroupRepo.findById(id);

                if (bloodGroup.isPresent()) {
                    return new ResponseEntity<>(bloodGroup.get(), HttpStatus.OK);
                } else {
                    return new ResponseEntity<>("BloodGroup not found with ID : " + id,
                            HttpStatus.NOT_FOUND);
                }

            } catch (Exception e) {
                return new ResponseEntity<>("Error while fetching BloodGroup : " + e.getMessage(),
                        HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }

        // ================= DELETE API =================
        @DeleteMapping("/bloodgroupdelete")
        public ResponseEntity<?> deleteBloodGroup(@RequestParam Long id) {
            try {
                if (bloodGroupRepo.existsById(id)) {

                    bloodGroupRepo.deleteById(id);

                    return new ResponseEntity<>("BloodGroup deleted successfully with ID : " + id,
                            HttpStatus.OK);

                } else {
                    return new ResponseEntity<>("BloodGroup not found with ID : " + id,
                            HttpStatus.NOT_FOUND);
                }

            } catch (Exception e) {
                return new ResponseEntity<>("Error while deleting BloodGroup : " + e.getMessage(),
                        HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }
    
    
        //--------------------KnownLanguages--------------

    @Autowired
    private KnownLanguagesRepo knownLanguagesRepo;

    // ================= POST API =================
    @PostMapping("/knownlanguagessave")
    public ResponseEntity<?> saveKnownLanguage(@RequestBody KnownLanguages knownLanguages) {
        try {
            KnownLanguages saved = knownLanguagesRepo.save(knownLanguages);

            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>("Error while saving KnownLanguages : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= GET BY ID =================
    @GetMapping("/knownlanguagesgetById")
    public ResponseEntity<?> getKnownLanguageById(@RequestParam Long id) {
        try {
            Optional<KnownLanguages> data = knownLanguagesRepo.findById(id);

            if (data.isPresent()) {
                return new ResponseEntity<>(data.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>("KnownLanguages not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while fetching KnownLanguages : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= DELETE API =================
    @DeleteMapping("/knownlanguagesdelete")
    public ResponseEntity<?> deleteKnownLanguage(@RequestParam Long id) {
        try {
            if (knownLanguagesRepo.existsById(id)) {

                knownLanguagesRepo.deleteById(id);

                return new ResponseEntity<>("KnownLanguages deleted successfully with ID : " + id,
                        HttpStatus.OK);

            } else {
                return new ResponseEntity<>("KnownLanguages not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while deleting KnownLanguages : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    
    //--------------------Specialist---------------------
    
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

//------------------Country----------------

@Autowired
private CountryRepo countryRepo;

// ================= POST API =================
@PostMapping("/countrysave")
public ResponseEntity<?> saveCountry(@RequestBody Country country) {
    try {

        Country saved = countryRepo.save(country);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);

    } catch (Exception e) {
        return new ResponseEntity<>("Error while saving Country : " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

// ================= GET BY ID =================
@GetMapping("/countrygetById")
public ResponseEntity<?> getCountryById(@RequestParam Long id) {
    try {

        Optional<Country> data = countryRepo.findById(id);

        if (data.isPresent()) {
            return new ResponseEntity<>(data.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Country not found with ID : " + id,
                    HttpStatus.NOT_FOUND);
        }

    } catch (Exception e) {
        return new ResponseEntity<>("Error while fetching Country : " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

// ================= DELETE API =================
@DeleteMapping("/countrydelete")
public ResponseEntity<?> deleteCountry(@RequestParam Long id) {
    try {

        if (countryRepo.existsById(id)) {

            countryRepo.deleteById(id);

            return new ResponseEntity<>("Country deleted successfully with ID : " + id,
                    HttpStatus.OK);

        } else {
            return new ResponseEntity<>("Country not found with ID : " + id,
                    HttpStatus.NOT_FOUND);
        }

    } catch (Exception e) {
        return new ResponseEntity<>("Error while deleting Country : " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}



//--------------------------BusinessType-------------------



@Autowired
private BusinessTypeRepo businessTypeRepo;

// ================= POST API =================
@PostMapping("/businesstypesave")
public ResponseEntity<?> saveBusinessType(@RequestBody BusinessType businessType) {
    try {

        BusinessType saved = businessTypeRepo.save(businessType);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);

    } catch (Exception e) {
        return new ResponseEntity<>("Error while saving BusinessType : " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

// ================= GET BY ID =================
@GetMapping("/businesstypegetById")
public ResponseEntity<?> getBusinessTypeById(@RequestParam Long id) {
    try {

        Optional<BusinessType> data = businessTypeRepo.findById(id);

        if (data.isPresent()) {
            return new ResponseEntity<>(data.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("BusinessType not found with ID : " + id,
                    HttpStatus.NOT_FOUND);
        }

    } catch (Exception e) {
        return new ResponseEntity<>("Error while fetching BusinessType : " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

// ================= DELETE API =================
@DeleteMapping("/businesstypedelete")
public ResponseEntity<?> deleteBusinessType(@RequestParam Long id) {
    try {

        if (businessTypeRepo.existsById(id)) {

            businessTypeRepo.deleteById(id);

            return new ResponseEntity<>("BusinessType deleted successfully with ID : " + id,
                    HttpStatus.OK);

        } else {
            return new ResponseEntity<>("BusinessType not found with ID : " + id,
                    HttpStatus.NOT_FOUND);
        }

    } catch (Exception e) {
        return new ResponseEntity<>("Error while deleting BusinessType : " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}





                     //----------------ProductCategories-------------


    @Autowired
    private ProductCategoriesRepo productCategoriesRepo;

    // ================= POST API =================
    @PostMapping("/productcategoriessave")
    public ResponseEntity<?> saveProductCategory(@RequestBody ProductCategories productCategories) {
        try {

            ProductCategories saved = productCategoriesRepo.save(productCategories);

            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>("Error while saving ProductCategories : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= GET BY ID =================
    @GetMapping("/productcategoriesgetById")
    public ResponseEntity<?> getProductCategoryById(@RequestParam Long id) {
        try {
        	
            Optional<ProductCategories> data = productCategoriesRepo.findById(id);

            if (data.isPresent()) {
                return new ResponseEntity<>(data.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>("ProductCategories not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while fetching ProductCategories : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= DELETE API =================
    @DeleteMapping("/productcategoriesdelete")
    public ResponseEntity<?> deleteProductCategory(@RequestParam Long id) {
        try {

            if (productCategoriesRepo.existsById(id)) {

                productCategoriesRepo.deleteById(id);

                return new ResponseEntity<>("ProductCategories deleted successfully with ID : " + id,
                        HttpStatus.OK);

            } else {
                return new ResponseEntity<>("ProductCategories not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while deleting ProductCategories : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    
    
    
    
    //-------------------------------EducationQualification----------------------
    
    
    @Autowired
    private EducationQualificationRepo educationQualificationRepo;

    // ================= POST API =================
    @PostMapping("/educationsave")
    public ResponseEntity<?> saveEducationQualification(@RequestBody EducationQualification educationQualification) {
        try {


            EducationQualification saved = educationQualificationRepo.save(educationQualification);

            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>("Error while saving EducationQualification : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= GET BY ID =================
    @GetMapping("/educationgetById")
    public ResponseEntity<?> getEducationQualificationById(@RequestParam Long id) {
        try {

            Optional<EducationQualification> data = educationQualificationRepo.findById(id);

            if (data.isPresent()) {
                return new ResponseEntity<>(data.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>("EducationQualification not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while fetching EducationQualification : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= DELETE API =================
    @DeleteMapping("/educationdelete")
    public ResponseEntity<?> deleteEducationQualification(@RequestParam Long id) {
        try {

            if (educationQualificationRepo.existsById(id)) {

                educationQualificationRepo.deleteById(id);

                return new ResponseEntity<>("EducationQualification deleted successfully with ID : " + id,
                        HttpStatus.OK);

            } else {
                return new ResponseEntity<>("EducationQualification not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while deleting EducationQualification : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    
    //------------------License Type----------------------
    
    
    
    @Autowired
    private LicenseTypeRepo licenseTypeRepo;

    // ================= POST API =================
    @PostMapping("/licensesave")
    public ResponseEntity<?> saveLicenseType(@RequestBody LicenseType licenseType) {
        try {

            LicenseType saved = licenseTypeRepo.save(licenseType);

            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>("Error while saving LicenseType : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= GET BY ID =================
    @GetMapping("/licensegetById")
    public ResponseEntity<?> getLicenseTypeById(@RequestParam Long id) {
        try {

            Optional<LicenseType> data = licenseTypeRepo.findById(id);

            if (data.isPresent()) {
                return new ResponseEntity<>(data.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>("LicenseType not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while fetching LicenseType : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= DELETE API =================
    @DeleteMapping("/licensedelete")
    public ResponseEntity<?> deleteLicenseType(@RequestParam Long id) {
        try {


            if (licenseTypeRepo.existsById(id)) {

                licenseTypeRepo.deleteById(id);

                return new ResponseEntity<>("LicenseType deleted successfully with ID : " + id,
                        HttpStatus.OK);

            } else {
                return new ResponseEntity<>("LicenseType not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while deleting LicenseType : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    
    
    //----------------------------OtherDocuments------------------------
    
    
    @Autowired
    private OtherDocumentsRepo otherDocumentsRepo;

    // ================= POST API =================
    @PostMapping("/otherdocumentssave")
    public ResponseEntity<?> saveOtherDocuments(@RequestBody OtherDocuments otherDocuments) {
        try {

            OtherDocuments saved = otherDocumentsRepo.save(otherDocuments);

            return new ResponseEntity<>(saved, HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>("Error while saving OtherDocuments : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= GET BY ID =================
    @GetMapping("/otherdocumentsgetById")
    public ResponseEntity<?> getOtherDocumentsById(@RequestParam Long id) {
        try {

            Optional<OtherDocuments> data = otherDocumentsRepo.findById(id);

            if (data.isPresent()) {
                return new ResponseEntity<>(data.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>("OtherDocuments not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while fetching OtherDocuments : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ================= DELETE API =================
    @DeleteMapping("/otherdocumentsdelete")
    public ResponseEntity<?> deleteOtherDocuments(@RequestParam Long id) {
        try {

            if (otherDocumentsRepo.existsById(id)) {

                otherDocumentsRepo.deleteById(id);

                return new ResponseEntity<>("OtherDocuments deleted successfully with ID : " + id,
                        HttpStatus.OK);

            } else {
                return new ResponseEntity<>("OtherDocuments not found with ID : " + id,
                        HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Error while deleting OtherDocuments : " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}