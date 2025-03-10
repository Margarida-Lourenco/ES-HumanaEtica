package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain;

import jakarta.persistence.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.repository.ActivityRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "volunteerProfiles")
public class VolunteerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String shortBio;
    private Integer numTotalEnrollments;
    private Integer numTotalParticipations;
    private Integer numTotalAssessments;
    private Double averageRating;

    @OneToOne
    private Volunteer volunteer;

    @Transient
    private ActivityRepository activityRepository;

    @OneToMany(mappedBy = "volunteerProfile")
    private List<Participation> participations = new ArrayList<>();

    public VolunteerProfile() {
    }

    public VolunteerProfile(VolunteerProfileDto volunteerProfileDto, Volunteer volunteer) {
      setShortBio(volunteerProfileDto.getShortBio());
      setNumTotalEnrollments(volunteerProfileDto.getNumTotalEnrollments());
      setNumTotalParticipations(volunteerProfileDto.getNumTotalParticipations());
      setNumTotalAssessments(volunteerProfileDto.getNumTotalAssessments());
      setAverageRating(volunteerProfileDto.getAverageRating()); 

      this.participations = volunteerProfileDto.getParticipations().stream()
        .map(participationDto -> new Participation(
          activityRepository.findById(participationDto.getActivityId())
            .orElseThrow(() -> new HEException(ErrorMessage.ACTIVITY_NOT_FOUND, participationDto.getActivityId())),volunteer, participationDto))
        .toList();

      verifyInvariants();
    }

    public Integer getId() {
      return id;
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

    public Volunteer getVolunteer() {
      return volunteer;
    }

    public void setVolunteer(Volunteer volunteer) {
      this.volunteer = volunteer;
    }

    public List<Participation> getParticipations() {
      return participations;
    }

    public void setParticipations(List<Participation> newParticipations) {
      List<Participation> oldParticipations = new ArrayList<>(this.participations);
  
      newParticipations.forEach(newParticipation -> {
        if (!this.participations.contains(newParticipation)) {
          addParticipation(newParticipation);
        }
      });
  
      oldParticipations.forEach(participation -> {
        if (!newParticipations.contains(participation)) {
          removeParticipation(participation);
        }
      });
  }

    public void addParticipation(Participation participation) {
      participations.add(participation);
      participation.setVolunteerProfile(this);
    }

    public void removeParticipation(Participation participation) {
      this.participations.remove(participation);
      participation.removeVolunteerProfile(this);
      
    } 

    private void verifyInvariants() {
      shortBioIsRequired();
      numTotalEnrollmentsIsRequired();
      numTotalParticipationsIsRequired();
      numTotalAssessmentsIsRequired();
      averageRatingIsRequired();
      shortBioLengthIsValid();
      selectedParticipationsAreEvaluated();
      selectedParticipationsAreValid();

    }

    private void shortBioIsRequired() {
      if (this.shortBio == null || this.shortBio.trim().isEmpty()) {
        throw new HEException(ErrorMessage.VOLUNTEER_PROFILE_SHORT_BIO_INVALID, this.shortBio);
      }
    }

    private void numTotalEnrollmentsIsRequired() {
      if (this.numTotalEnrollments == null) {
        throw new HEException(ErrorMessage.VOLUNTEER_PROFILE_NUM_TOTAL_ENROLLMENTS_INVALID, this.numTotalEnrollments);
      }
    }

    private void numTotalParticipationsIsRequired() {
      if (this.numTotalParticipations == null) {
        throw new HEException(ErrorMessage.VOLUNTEER_PROFILE_NUM_TOTAL_PARTICIPATIONS_INVALID, this.numTotalParticipations);
      }
    }

    private void numTotalAssessmentsIsRequired() {
      if (this.numTotalAssessments == null) {
        throw new HEException(ErrorMessage.VOLUNTEER_PROFILE_NUM_TOTAL_ASSESSMENTS_INVALID, this.numTotalAssessments);
      }
    }

     private void averageRatingIsRequired() {
      if (this.averageRating == null) {
        throw new HEException(ErrorMessage.VOLUNTEER_PROFILE_AVERAGE_RATING_INVALID/*, Math.round(this.averageRating)*/);
      }
    } 

    private void shortBioLengthIsValid() {
      if (this.shortBio != null && this.shortBio.length() < 10) {
        throw new HEException(ErrorMessage.VOLUNTEER_PROFILE_SHORT_BIO_LENGTH_INVALID, this.shortBio);
      }
    }

    private void selectedParticipationsAreEvaluated() {
      if (participations == null || participations.isEmpty()) {
          return; // No participations to check
      }
  
      for (Participation participation : participations) {
          if (participation.getVolunteerRating() == null || participation.getMemberRating() == null) {
              throw new HEException(ErrorMessage.VOLUNTEER_PROFILE_SELECTED_PARTICIPATION_NOT_EVALUATED);
          }
      }
    }
  
    private void selectedParticipationsAreValid() {
      int totalParticipations = this.numTotalParticipations; // tp
      int totalAssessments = this.numTotalAssessments; // ta
      int selectedParticipations = this.participations.size(); // ns
  
      int minRequired = Math.min(totalParticipations / 2, totalAssessments);
  
      if (selectedParticipations < minRequired) {
        throw new HEException(ErrorMessage.VOLUNTEER_PROFILE_INVALID_SELECTED_PARTICIPATIONS);
      }
    }
  
}