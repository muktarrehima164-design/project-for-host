package com.ethiocareer.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class RegisterRequest {
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    @Email @NotBlank private String email;
    @NotBlank @Size(min=6) private String password;
    @NotBlank private String role;
    public String getFirstName(){return firstName;}public void setFirstName(String v){firstName=v;}
    public String getLastName(){return lastName;}public void setLastName(String v){lastName=v;}
    public String getEmail(){return email;}public void setEmail(String v){email=v;}
    public String getPassword(){return password;}public void setPassword(String v){password=v;}
    public String getRole(){return role;}public void setRole(String v){role=v;}
}
