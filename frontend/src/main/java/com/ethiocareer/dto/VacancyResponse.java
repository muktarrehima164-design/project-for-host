package com.ethiocareer.dto;
import com.ethiocareer.entity.Vacancy;
import java.time.LocalDate;
import java.time.LocalDateTime;
public class VacancyResponse {
    private Long id;
    private String title;
    private String description;
    private String requirements;
    private String location;
    private String category;
    private String employmentType;
    private String salaryRange;
    private LocalDate deadline;
    private String status;
    private LocalDateTime createdAt;
    private Long employerId;
    private String companyName;
    public static VacancyResponse from(Vacancy v, String companyName){
        VacancyResponse r=new VacancyResponse();
        r.id=v.getId();r.title=v.getTitle();r.description=v.getDescription();
        r.requirements=v.getRequirements();r.location=v.getLocation();r.category=v.getCategory();
        r.employmentType=v.getEmploymentType();r.salaryRange=v.getSalaryRange();
        r.deadline=v.getDeadline();r.status=v.getStatus().name();r.createdAt=v.getCreatedAt();
        r.employerId=v.getEmployer().getId();r.companyName=companyName;
        return r;
    }
    public Long getId(){return id;}public String getTitle(){return title;}
    public String getDescription(){return description;}public String getRequirements(){return requirements;}
    public String getLocation(){return location;}public String getCategory(){return category;}
    public String getEmploymentType(){return employmentType;}public String getSalaryRange(){return salaryRange;}
    public LocalDate getDeadline(){return deadline;}public String getStatus(){return status;}
    public LocalDateTime getCreatedAt(){return createdAt;}public Long getEmployerId(){return employerId;}
    public String getCompanyName(){return companyName;}
}
