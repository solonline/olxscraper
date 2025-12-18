package com.olxscraper.model;

public class CV {
    private String candidateName;
    private String candidateEmail;
    private String sentDate;
    private String link;
    private String phoneNumber;
    private String jobTitle;
    private String zoneCandidate;
    private boolean processed;

    // Construtor vazio
    public CV() {}

    // Construtor completo
    public CV(String candidateName, String candidateEmail, String sentDate, String link, String phoneNumber, String jobTitle, String zoneCandidate, boolean processed) {
        this.candidateName = candidateName;
        this.candidateEmail = candidateEmail;
        this.sentDate = sentDate;
        this.link = link;
        this.phoneNumber = phoneNumber;
        this.jobTitle = jobTitle;
        this.zoneCandidate = zoneCandidate;
        this.processed = processed;
    }

    // Getters e Setters
    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getCandidateEmail() {
        return candidateEmail;
    }

    public void setCandidateEmail(String candidateEmail) {
        this.candidateEmail = candidateEmail;
    }

    public String getSentDate() {
        return sentDate;
    }

    public void setSentDate(String sentDate) {
        this.sentDate = sentDate;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getZoneCandidate() {return zoneCandidate;}

    public void setZoneCandidate(String zoneCandidate) {this.zoneCandidate = zoneCandidate;}

    public boolean isProcessed() {
        return processed;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
    }


}
