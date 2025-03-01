package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.dto.ActivitySuggestionDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage;

import java.io.*;

import java.util.List;


@Entity
@Table(name = "activitySuggestion")
public class ActivitySuggestion {
    //private static final int MIN_JUSTIFICATION_SIZE = 10;
    //private static final int MAX_JUSTIFICATION_SIZE = 250;

    public enum State {APPROVED, REJECTED, IN_REVIEW}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String name;
    private String region;
    private String description;
    private Integer participantsNumberLimit;
    private LocalDateTime startingDate;
    private LocalDateTime endingDate;
    private LocalDateTime applicationDeadline;

    //private String suspensionJustification;
    //private Integer suspendedByUserId;
    //private LocalDateTime suspensionDate;
    @Column(name = "creation_date")
    private LocalDateTime creationDate;

    // sets the default value of the state to IN_REVIEW
    @Enumerated(EnumType.STRING)
    private ActivitySuggestion.State state = ActivitySuggestion.State.IN_REVIEW;
    
    @ManyToOne
    private Institution institution;

    @ManyToOne
    private Volunteer volunteer;

    public ActivitySuggestion() {
    }

    private void descriptionHasMinLength() {
        if (this.description != null && this.description.length() < 10) {
            throw new HEException(ErrorMessage.INVALID_ACTIVITY_LENGTH);
        }
    }

    public void nameIsUniqueForVolunteer(List<ActivitySuggestion> activitySuggestions) {
        // Verifica se já existe uma atividade sugerida com o mesmo nome e voluntário
        if (activitySuggestions.stream()
                .anyMatch(activitySuggestion -> 
                        activitySuggestion != this &&  // Verifica se não é a própria sugestão
                        activitySuggestion.getName().equals(this.getName()) && 
                        activitySuggestion.getVolunteer().equals(this.getVolunteer()))) {
            throw new HEException(ErrorMessage.ACTIVITY_NAME_INVALID);
        }
    }

    private void validateApplicationDeadline() {
        if (this.applicationDeadline.isBefore(this.creationDate.plusDays(7))) {
            System.out.println("Lançando exceção: " + ErrorMessage.SUGGESTION_DEADLINE_TOO_CLOSE);
            throw new HEException(ErrorMessage.SUGGESTION_DEADLINE_TOO_CLOSE);
        }
    }



    public ActivitySuggestion(ActivitySuggestionDto suggestionDtoDto, Institution institution, Volunteer volunteer) {
        setInstitution(institution);
        setVolunteer(volunteer);
        setName(suggestionDtoDto.getName());
        setRegion(suggestionDtoDto.getRegion());
        setParticipantsNumberLimit(suggestionDtoDto.getParticipantsNumberLimit());
        setDescription(suggestionDtoDto.getDescription());
        setCreationDate(DateHandler.now());
        setStartingDate(DateHandler.toLocalDateTime(suggestionDtoDto.getStartingDate()));
        setEndingDate(DateHandler.toLocalDateTime(suggestionDtoDto.getEndingDate()));
        setApplicationDeadline(DateHandler.toLocalDateTime(suggestionDtoDto.getApplicationDeadline()));
        descriptionHasMinLength();
        //nameIsUniqueForVolunteer();
        validateApplicationDeadline();
        //verifyInvariants();
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    public void setVolunteer (Volunteer volunteer) {
        this.volunteer = volunteer;
        volunteer.addSuggestion(this);
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
       this.name = name;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Integer getParticipantsNumberLimit() {
        return participantsNumberLimit;
    }

    public void setParticipantsNumberLimit(Integer participantsNumberLimit) {
        this.participantsNumberLimit = participantsNumberLimit;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getStartingDate() {
        return startingDate;
    }

    public void setStartingDate(LocalDateTime startingDate) {
        this.startingDate = startingDate;
    }

    public LocalDateTime getEndingDate() {
        return endingDate;
    }

    public void setEndingDate(LocalDateTime endingDate) {
        this.endingDate = endingDate;
    }

    public LocalDateTime getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDateTime applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public ActivitySuggestion.State getState() {
        return state;
    }

    public void setState(ActivitySuggestion.State state) {
        this.state = state;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public void setInstitution(Institution institution) {
        this.institution = institution;
        institution.addSuggestion(this);
    }

    public Institution getInstitution() {
        return institution;
    }

    /*private void verifyInvariants() {
        nameIsRequired();
        regionIsRequired();
        descriptionIsRequired();
        hasOneToFiveParticipants();
        applicationDeadlineIsRequired();
        startingDateIsRequired();
        endingDateIsRequired();
        applicationBeforeStart();
        startBeforeEnd();
        themesAreApproved();
        nameIsUnique();
        suspensionJustificationTextSize();
        suspensionBeforeEnd();
    }

    private void nameIsRequired() {
        if (this.name == null || this.name.trim().isEmpty()) {
            throw new HEException(ACTIVITY_NAME_INVALID, this.name);
        }
    }

    private void regionIsRequired() {
        if (this.region == null || this.region.trim().isEmpty()) {
            throw new HEException(ACTIVITY_REGION_NAME_INVALID, this.region);
        }
    }

    private void descriptionIsRequired() {
        if (this.description == null || this.description.trim().isEmpty()) {
            throw new HEException(ACTIVITY_DESCRIPTION_INVALID, this.description);
        }
    }


    private void hasOneToFiveParticipants() {
        if (this.participantsNumberLimit == null || this.participantsNumberLimit <= 0 || this.participantsNumberLimit > 5) {
            throw new HEException(ACTIVITY_SHOULD_HAVE_ONE_TO_FIVE_PARTICIPANTS);
        }
    }

    private void applicationDeadlineIsRequired() {
        if (this.applicationDeadline == null) {
            throw new HEException(ACTIVITY_INVALID_DATE, "Enrollment deadline");
        }
    }

    private void startingDateIsRequired() {
        if (this.startingDate == null) {
            throw new HEException(ACTIVITY_INVALID_DATE, "starting date");
        }
    }

    private void endingDateIsRequired() {
        if (this.endingDate == null) {
            throw new HEException(ACTIVITY_INVALID_DATE, "ending date");
        }
    }

    private void applicationBeforeStart() {
        if (!this.applicationDeadline.isBefore(this.startingDate)) {
            throw new HEException(ACTIVITY_APPLICATION_DEADLINE_AFTER_START);
        }
    }

    private void startBeforeEnd() {
        if (!this.startingDate.isBefore(this.endingDate)) {
            throw new HEException(ACTIVITY_START_AFTER_END);
        }
    }

    private void themesAreApproved() {
        for (Theme theme : this.themes) {
            if (theme.getState() != Theme.State.APPROVED) {
                throw new HEException(THEME_NOT_APPROVED, theme.getCompleteName());
            }
        }
    }

    private void nameIsUnique() {
        if (this.institution.getActivities().stream()
                .anyMatch(activity -> activity != this && activity.getName().equals(this.getName()))) {
            throw new HEException(ACTIVITY_ALREADY_EXISTS);
        }
    }

    private void suspensionJustificationTextSize() {
        if (this.state != State.SUSPENDED) {
            return;
        }

        if (this.suspensionJustification == null) {
            throw new HEException(ACTIVITY_SUSPENSION_JUSTIFICATION_INVALID);
        }

        var textSize = this.suspensionJustification.length();
        if (textSize < MIN_JUSTIFICATION_SIZE || textSize > MAX_JUSTIFICATION_SIZE) {
            throw new HEException(ACTIVITY_SUSPENSION_JUSTIFICATION_INVALID);
        }
    }

    private void suspensionBeforeEnd() {
        if (this.suspensionDate != null && this.suspensionDate.isAfter(this.endingDate)) {
            throw new HEException(ACTIVITY_SUSPENSION_AFTER_END);
        }
    }*/

}
