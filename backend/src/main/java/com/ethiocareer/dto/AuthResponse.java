package com.ethiocareer.dto;
public class AuthResponse {
    private String token;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private Long userId;
    public AuthResponse(String token,String email,String firstName,String lastName,String role,Long userId){
        this.token=token;this.email=email;this.firstName=firstName;this.lastName=lastName;this.role=role;this.userId=userId;
    }
    public String getToken(){return token;}
    public String getEmail(){return email;}
    public String getFirstName(){return firstName;}
    public String getLastName(){return lastName;}
    public String getRole(){return role;}
    public Long getUserId(){return userId;}
}
