package com.ethiocareer.dto;
import com.ethiocareer.entity.Application;
import java.time.LocalDateTime;
public class ApplicationResponse {
    private Long id;
    private Long vacancyId;
    private String vacancyTitle;
    private String companyName;
    private Long jobSeekerId;
    private String jobSeekerName;
    private String jobSeekerEmail;
    private String coverLetter;
    private String status;
    private LocalDateTime appliedAt;
    private String cvFilePath;
    public static ApplicationResponse from(Application a, String companyName, String cvFilePath){
        ApplicationResponse r=new ApplicationResponse();
        r.id=a.getId();r.vacancyId=a.getVacancy().getId();r.vacancyTitle=a.getVacancy().getTitle();
        r.companyName=companyName;r.jobSeekerId=a.getJobSeeker().getId();
        r.jobSeekerName=a.getJobSeeker().getFirstName()+" "+a.getJobSeeker().getLastName();
        r.jobSeekerEmail=a.getJobSeeker().getEmail();r.coverLetter=a.getCoverLetter();
        r.status=a.getStatus().name();r.appliedAt=a.getAppliedAt();r.cvFilePath=cvFilePath;
        return r;
    }
    public Long getId(){return id;}public Long getVacancyId(){return vacancyId;}
    public String getVacancyTitle(){return vacancyTitle;}public String getCompanyName(){return companyName;}
    public Long getJobSeekerId(){return jobSeekerId;}public String getJobSeekerName(){return jobSeekerName;}
    public String getJobSeekerEmail(){return jobSeekerEmail;}public String getCoverLetter(){return coverLetter;}
    public String getStatus(){return status;}public LocalDateTime getAppliedAt(){return appliedAt;}
    public String getCvFilePath(){return cvFilePath;}
}
