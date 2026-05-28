package com.pharmacy.dto;

import java.time.LocalDateTime;

public class LoginResponse {

    private String token;
    private String role;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDateTime dateTime;
    private Long id;

    public LoginResponse(String token, String role, String email,
                         String firstName, String lastName,LocalDateTime dateTime, Long id) {
        this.token     = token;
        this.role      = role;
        this.email     = email;
        this.firstName = firstName;
        this.lastName  = lastName;
        this.dateTime=dateTime;
        this.id=id;
    }

    public String getToken() { return token; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }

	public LocalDateTime getDateTime() {
		return dateTime;
	}

	public Long getId() {
		return id;
	}
    
}