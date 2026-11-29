package com.ethiocareer.dto;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
public class VacancyRequest {
    @NotBlank private String title;
    @NotBlank private String description;
    private String requirements;
    private String location;
    private String category;
    private String employmentType;
    private String salaryRange;
    private LocalDate deadline;
    public String getTitle(){return title;}public void setTitle(String v){title=v;}
    public String getDescription(){return description;}public void setDescription(String v){description=v;}
    public String getRequirements(){return requirements;}public void setRequirements(String v){requirements=v;}
    public String getLocation(){return location;}public void setLocation(String v){location=v;}
    public String getCategory(){return category;}public void setCategory(String v){category=v;}
    public String getEmploymentType(){return employmentType;}public void setEmploymentType(String v){employmentType=v;}
    public String getSalaryRange(){return salaryRange;}public void setSalaryRange(String v){salaryRange=v;}
    public LocalDate getDeadline(){return deadline;}public void setDeadline(LocalDate v){deadline=v;}
}
