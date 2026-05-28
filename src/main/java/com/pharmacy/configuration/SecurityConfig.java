 package com.pharmacy.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.pharmacy.exception.CustomAccessDeniedHandler;
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserAuthenticationEntryPoint userAuthenticationEntryPoint;

    @Autowired
    private CustomAccessDeniedHandler accessDeniedHandler;

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    // ─── Public URLs — No Token Required ─────────────────────────────────────
    private static final String[] PUBLIC_AUTH_URLS = {
             //Doctor
            "/api/auth/doctor/register",
            "/api/auth/doctor/login",
            "/api/auth/doctor/forgotPassword",      // ✅ public — no token needed
            "/api/auth/doctor/resetPassword",  // ✅ public — no token needed
            "/api/auth/doctor/resetPassword",
            "/api/auth/doctor/getByDepartment",
            "/api/auth/doctor/getDoctorCount",
            "/api/auth/doctor/findDcoctorInCity",
            "/api/auth/doctor/findDcoctorInEasySteps",
            "/api/auth/doctor/getDoctorAddress",

            //Patient
            "/api/auth/patient/register",
            "/api/auth/patient/login",
            "/api/auth/patient/forgotPassword",     // ✅ public
            "/api/auth/patient/resetPassword", // ✅ public
            "/api/auth/patient/getPatientCount",
            
            //Nurse
            "/api/auth/nurse/register",
            "/api/auth/nurse/login",
            "/api/auth/nurse/forgotPassword",       // ✅ public
            "/api/auth/nurse/resetPassword",
            "/api/auth/nurse/getByDepartment",
            "/api/auth/nurse/getNurseCount",// ✅ public
            "/api/auth/nurse/getNurseAddress",

            //Vendor
            "/api/auth/VendorRegister/register",
            "/api/auth/VendorRegister/login",
            "/api/auth/VendorRegister/forgotPassword",  // ✅ public
            "/api/auth/VendorRegister/resetPassword",// ✅ public
            "/api/auth/VendorRegister/getVendorCount",
            "/api/auth/VendorRegister/getVendorAddress",
           
            //allservices
            "/pharmacy/otherdocumentsdelete",
            "/pharmacy/otherdocumentsgetById",
            "/pharmacy/otherdocumentssave",
            "/pharmacy/licensesave",
            "/pharmacy/licensegetById",
            "/pharmacy/licensedelete",
            "/pharmacy/educationdelete",
            "/pharmacy/educationgetById",
            "/pharmacy/educationsave",
            "/pharmacy/productcategoriesdelete",
            "/pharmacy/productcategoriesgetById",
            "/pharmacy/productcategoriessave",
            "/pharmacy/businesstypedelete",
            "/pharmacy/businesstypesave",
            "/pharmacy/businesstypegetById",
            "/pharmacy/addDepartment",
            "/pharmacy/getAllDepartment",
            "/pharmacy/getDepartment",
            "/pharmacy/bloodgroupsave",
            "/pharmacy/bloodgroupgetById",
            "/pharmacy/bloodgroupdelete",
            "/pharmacy/knownlanguagessave",
            "/pharmacy/knownlanguagesgetById",
            "/pharmacy/knownlanguagesdelete",
            "/pharmacy/addSpecialist",
            "/pharmacy/getAllSpecialist",
            "/pharmacy/getSpecialist",
            "/pharmacy/countrysave",
            "/pharmacy/countrygetById",
            "/pharmacy/countrydelete",
            
            "/brand/getAll",
            "/brand/getById",
            "/brand/delete",
            "/brand/update",
            "/brand/add",

          //Appointments
            "/api/auth/Appointments/addAppointment",
            "/api/auth/Appointments/getAllAppointments",
            "/api/auth/Appointments/getByAppointmentid",
            "/api/auth/Appointments/getAppointmentsByStatus",
            "/api/auth/Appointments/getappointmentsbydoctorid",
            "/api/auth/Appointments/book",
            "/api/auth/Appointments/filterDoctors",
            "/api/auth/Appointments/doctor/fee",
            "/api/auth/Appointments/pay/verify",
            "/api/auth/Appointments/pay/create-order",

            

            //additional information,
            "/api/auth/addInfo/addAddInfo",
            "/api/auth/addInfo/getByDoctorId",
            "/api/auth/addInfo/updateAdditionalInfo",
            "/api/auth/addInfo/addProfile",
            "/api/auth/addInfo/getProfileByDoctorId",
            "/api/auth/addInfo/updateProfile",
            "/api/auth/addInfo/getBySocialMediaDoctorId",
            "/api/auth/addInfo/getById",
            
            "/api/products/getBycategory",
            "/api/products/getByvendor",
            "/api/products/getByProductId",
            "/api/products/getCategoryByName",

            "/api/products/all",
            
            "/api/reviews/DeleteReview",
            "/api/reviews/patient",
            "/api/reviews/product/productId",
            "/api/reviews/reviewId",
            "/api/reviews/All",
            "/api/reviews/SaveRating",

            "/nurseAppointment/filterNurses",

                      "/test/verify",
            
          
                    "/payment.html",
                    "/static/**",
                    "/css/**",
                    "/js/**",
                    "/images/**"
              

    };

  
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {})
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(userAuthenticationEntryPoint)  // 401
                    .accessDeniedHandler(accessDeniedHandler)                // 403
            )
            .authorizeHttpRequests(auth -> auth

                // ─── Preflight ────────────────────────────────────────────────
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // ─── All methods on public URLs → wrong method = 405 not 401 ─
                .requestMatchers(HttpMethod.GET,    PUBLIC_AUTH_URLS).permitAll()
                .requestMatchers(HttpMethod.PUT,    PUBLIC_AUTH_URLS).permitAll()
                .requestMatchers(HttpMethod.DELETE, PUBLIC_AUTH_URLS).permitAll()
                .requestMatchers(HttpMethod.PATCH,  PUBLIC_AUTH_URLS).permitAll()
                .requestMatchers(HttpMethod.POST,   PUBLIC_AUTH_URLS).permitAll()

                
                
                .requestMatchers(
                        "/payment.html",
                        "/static/**",
                        "/css/**",
                        "/js/**",
                        "/images/**"
                    ).permitAll()

                // ══════════════════════════════════════════════════════════════
                // ADMIN
                // ══════════════════════════════════════════════════════════════
                .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                     
                // ══════════════════════════════════════════════════════════════
                // DOCTOR
                // ══════════════════════════════════════════════════════════════
                .requestMatchers(HttpMethod.GET,
                        "/api/auth/doctor/getAll",
                        "/api/auth/doctor/getById/**",
                        "/api/auth/doctor/profile",
                         "/api/auth/Appointments/doctor/pending",
//                         "/api/auth/Appointments/confirm",
//                         "/api/auth/Appointments/complete",
                         "/api/auth/Appointments/doctor/complete"

                ).hasAnyRole("DOCTOR", "ADMIN")

                .requestMatchers(HttpMethod.PUT,
                        "/api/auth/doctor/update/**",
                        "/api/auth/doctor/update/profileImage",
                        "/api/auth/Appointments/complete",
                        "/api/auth/Appointments/confirm"
                   
                ).hasAnyRole("DOCTOR", "ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                        "/api/auth/doctor/delete/**",
                        "/api/auth/doctor/delete/profileImage"
                ).hasAnyRole("DOCTOR", "ADMIN")

                // ═════════════════════════════════════════════════════════════
                // PRESCRIPTIONS — Doctor only
                // ══════════════════════════════════════════════════════════════
                .requestMatchers(HttpMethod.POST,
                        "/api/prescriptions/**",
                        "/api/auth/doctor/addDoctorAddress"
                ).hasAnyRole("DOCTOR", "ADMIN")

                .requestMatchers(HttpMethod.PUT,
                        "/api/prescriptions/**"
                ).hasAnyRole("DOCTOR", "ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                        "/api/prescriptions/**",
                        "/DashBoard",
                        "/doctorByIdpatientsRegistered",
                        "/doctorByIdcompletedConsultations",
                        "/doctorByIdupcomingPatients",
                        "/doctorRevenue",
                        "/doctorByIdfemalePatients",
                        "/doctorByIdmalePatients",
                        "/doctorByIdpendingConsultations"
                ).hasAnyRole("DOCTOR", "ADMIN")

                .requestMatchers(HttpMethod.GET,
                        "/api/prescriptions/**"
                ).hasAnyRole("DOCTOR", "PATIENT", "ADMIN")
                // ══════════════════════════════════════════════════════════════
                // PATIENT
                // ══════════════════════════════════════════════════════════════
                .requestMatchers(HttpMethod.GET,
                        "/api/auth/patient/getAll",
                        "/api/auth/patient/getById/**",
                        "/api/auth/patient/profile",
                        "/api/cart/getpatient",
                        "/api/cart/getByCart",
                        "/api/cart/review-products"
                ).hasAnyRole("PATIENT", "DOCTOR", "ADMIN")

                .requestMatchers(HttpMethod.PUT,
                        "/api/auth/patient/update/**",
                        "/api/auth/patient/update/profileImage",
                        "/api/cart/Updatecartquantity"
                ).hasAnyRole("PATIENT", "ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                        "/api/auth/patient/delete/**",
                        "/api/auth/patient/delete/profileImage",
                        "/api/cart/RemoveCart",
                        "/api/cart/RemoveCartIdAndpatientId"
                ).hasAnyRole("PATIENT", "ADMIN")
                .requestMatchers(HttpMethod.POST,
                		"/nurseAppointment/Save",
                		"/api/cart/addCart"
                ).hasAnyRole("PATIENT", "ADMIN","NURSE")

                // ══════════════════════════════════════════════════════════════
                // NURSE
                // ══════════════════════════════════════════════════════════════
                .requestMatchers(HttpMethod.GET,
                        "/api/auth/nurse/getAll",
                        "/api/auth/nurse/getById/**",
                        "/api/auth/nurse/profile",
                        "/api/patients/*/vitals",
                        "/nurseAppointment/getNurseCompleted",
                        "/nurseAppointment/getNursePending",
                        "/nurseAppointment/getNurseInProgress",
                        "/NurseDashBoard",
                        "/nurseByIdpatientsRegistered",
                        "/nurseByIdcompletedConsultations",
                        "/nurseByIdpendingConsultations",
                        "/nurseByIdfemalePatients",
                        "/nurseByIdmalePatients",
                        "/nurseByIdupcomingPatients",
                        "/nurseRevenue",
                        "/currentWeekPatientsChart",
                        "/currentMonthWeekdayPatientsChart",
                        "/Nurse/getByNurseId"
                        


                ).hasAnyRole("NURSE", "DOCTOR", "ADMIN")

                .requestMatchers(HttpMethod.POST,
                        "/api/patients/*/vitals",
                        "/api/auth/nurse/addNurseAddress",
                        "/Nurse/addAddInformation"
                      
                ).hasAnyRole("NURSE", "DOCTOR", "ADMIN")

                .requestMatchers(HttpMethod.PUT,
                        "/api/auth/nurse/update/**",
                        "/api/auth/nurse/update/profileImage",
                        "/Nurse/updateAdditionalInfo"
                ).hasAnyRole("NURSE", "ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                        "/api/auth/nurse/delete/**",
                        "/api/auth/nurse/delete/profileImage"
                ).hasAnyRole("NURSE", "ADMIN")

                // ══════════════════════════════════════════════════════════════
                // VENDOR
                // ══════════════════════════════════════════════════════════════
                .requestMatchers(HttpMethod.GET,
                        "/api/auth/VendorRegister/getAll",
                        "/api/auth/VendorRegister/getById/**",
                        "/api/auth/VendorRegister/profile",
                        "/api/products/getBycategory",
                        "/api/products/getByvendor",
                        "/api/products/getByProductId",
                        "/api/products/all"
                        
                ).hasAnyRole("VENDOR", "ADMIN")

                .requestMatchers(HttpMethod.PUT,
                        "/api/auth/VendorRegister/update/**",
                        "/api/auth/VendorRegister/update/profileImage",
                        "/api/products/productUpdate"

                ).hasAnyRole("VENDOR", "ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                        "/api/auth/VendorRegister/delete/**",
                        "/api/auth/VendorRegister/delete/profileImage",
                        "/api/products/deleteproduct",
                        "/api/products/deleteproduct"

                ).hasAnyRole("VENDOR", "ADMIN")
                .requestMatchers(HttpMethod.POST,
                        "/api/patients/*/vitals",
                        "/api/auth/VendorRegister/addVendorAddress",
                        "/api/products/add",
                        "/MainCategory/postMainCategory",
                        "/SubCategory/postSubCategory",
                        "/Category/postCategory"
                ).hasAnyRole("VENDOR", "DOCTOR", "ADMIN")

                // ══════════════════════════════════════════════════════════════
                // PHARMACYSHOP
                // ══════════════════════════════════════════════════════════════
                .requestMatchers(HttpMethod.GET,
                        "/api/pharmacy/**",
                        "/api/medicines/**"
                ).hasAnyRole("PHARMACYSHOP", "ADMIN")

                .requestMatchers(HttpMethod.POST,
                        "/api/medicines/**"
                ).hasAnyRole("PHARMACYSHOP", "ADMIN")

                .requestMatchers(HttpMethod.PUT,
                        "/api/medicines/**",
                        "/api/pharmacy/**"
                ).hasAnyRole("PHARMACYSHOP", "ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                        "/api/medicines/**",
                        "/api/pharmacy/**"
                ).hasAnyRole("PHARMACYSHOP", "ADMIN")

                // ══════════════════════════════════════════════════════════════
                // LANGUAGE
                // ══════════════════════════════════════════════════════════════
                .requestMatchers(HttpMethod.POST,
                        "/Language/SaveLanguage"
                ).hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET,
                        "/api/languages/**"
                ).hasAnyRole("ADMIN", "DOCTOR", "NURSE",
                             "PATIENT", "PHARMACYSHOP", "VENDOR")

                // ─── Everything else needs authentication ─────────────────────
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}