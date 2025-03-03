package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain.VolunteerProfile;

public class VolunteerProfileDto {
  private Integer id;
  private String shortBio;
  private Integer numTotalEnrollments;
  private Integer numTotalParticipations;
  private Integer numTotalAssessments;
  private Double averageRating;

  public VolunteerProfileDto() {
  }

  public VolunteerProfileDto(VolunteerProfile volunteerProfile, boolean deepCopyVolunteer) { 
    setId(volunteerProfile.getId());
    setShortBio(volunteerProfile.getShortBio());
    setNumTotalEnrollments(volunteerProfile.getNumTotalAssessments());
    setNumTotalParticipations(volunteerProfile.getNumTotalParticipations());
    setNumTotalAssessments(volunteerProfile.getNumTotalAssessments());
    setAverageRating(volunteerProfile.getAverageRating());
  }

  public Integer getId() {
    return id;
  }

  public void setId(Integer id) {
    this.id = id;
  }

  public String getShortBio() {
    return shortBio;
  }

  public void setShortBio(String shortBio) {
    this.shortBio = shortBio;
  }

  public Integer getNumTotalEnrollments() {
    return numTotalEnrollments;
  }

  public void setNumTotalEnrollments(Integer numTotalEnrollments) {
    this.numTotalEnrollments = numTotalEnrollments;
  }

  public Integer getNumTotalParticipations() {
    return numTotalParticipations;
  }

  public void setNumTotalParticipations(Integer numTotalParticipations) {
    this.numTotalParticipations = numTotalParticipations;
  }

  public Integer getNumTotalAssessments() {
    return numTotalAssessments;
  }

  public void setNumTotalAssessments(Integer numTotalAssessments) {
    this.numTotalAssessments = numTotalAssessments;
  }

  public Double getAverageRating() {
    return averageRating;
  }

  public void setAverageRating(Double averageRating) {
    this.averageRating = averageRating;
  }
  
} 
