package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain;

import jakarta.persistence.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "volunteer profiles")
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

    @OneToMany(mappedBy = "volunteerProfile")
    private List<Participation> participations = new ArrayList<>();

    public VolunteerProfile() {
    }

    public VolunteerProfile(VolunteerProfileDto volunteerProfileDto, Volunteer volunteer, List<Participation> participations) {
      setShortBio(volunteerProfileDto.getShortBio());
      setNumTotalEnrollments(volunteerProfileDto.getNumTotalEnrollments());
      setNumTotalParticipations(volunteerProfileDto.getNumTotalParticipations());
      setNumTotalAssessments(volunteerProfileDto.getNumTotalAssessments());
      setAverageRating(volunteerProfileDto.getAverageRating()); 

      for(Participation participation : participations) {
        addParticipation(participation);
      }

      //verifyInvariants();
    } 

   public void update(VolunteerProfileDto volunteerProfileDto, List<Participation> participations) {
      setShortBio(volunteerProfileDto.getShortBio());
      setNumTotalEnrollments(volunteerProfileDto.getNumTotalEnrollments());
      setNumTotalParticipations(volunteerProfileDto.getNumTotalParticipations());
      setNumTotalAssessments(volunteerProfileDto.getNumTotalAssessments());
      setAverageRating(volunteerProfileDto.getAverageRating());
      setParticipations(participations);


      //verifyInvariants();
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
      //participation.addVolunteerProfile(this);
    }

    public void removeParticipation(Participation participation) {
      this.participations.remove(participation);
      //participation.removeVolunteerProfile(this);
      
    }

    // define invariants here
  }