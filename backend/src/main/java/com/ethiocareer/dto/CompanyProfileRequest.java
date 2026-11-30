package com.ethiocareer.dto;
public class CompanyProfileRequest {
    private String companyName;
    private String companyDescription;
    private String website;
    private String industry;
    private String location;
    public String getCompanyName(){return companyName;}public void setCompanyName(String v){companyName=v;}
    public String getCompanyDescription(){return companyDescription;}public void setCompanyDescription(String v){companyDescription=v;}
    public String getWebsite(){return website;}public void setWebsite(String v){website=v;}
    public String getIndustry(){return industry;}public void setIndustry(String v){industry=v;}
    public String getLocation(){return location;}public void setLocation(String v){location=v;}
}
