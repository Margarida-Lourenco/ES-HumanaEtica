package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.dto.AssessmentDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InstitutionProfileDto {
    private Integer id;
    private Integer institutionId;
    private String institutionName;
    private String shortDescription;
    private int numMembers;
    private int numActivities;
    private int numAssessments;
    private int numVolunteers;
    private double averageRating;
    private List<AssessmentDto> selectedAssessments = new ArrayList<>();

    public InstitutionProfileDto() {
    }

    public InstitutionProfileDto(InstitutionProfile institutionProfile) {
        this.id = institutionProfile.getId();
        this.institutionId = institutionProfile.getInstitution().getId();
        this.institutionName = institutionProfile.getInstitution().getName();
        this.shortDescription = institutionProfile.getShortDescription();
        this.numMembers = institutionProfile.getNumMembers();
        this.numActivities = institutionProfile.getNumActivities();
        this.numAssessments = institutionProfile.getNumAssessments();
        this.numVolunteers = institutionProfile.getNumVolunteers();
        this.averageRating = institutionProfile.getAverageRating();
        
        if (institutionProfile.getSelectedAssessments() != null) {
            this.selectedAssessments = institutionProfile.getSelectedAssessments().stream()
                    .map(assessment -> new AssessmentDto(assessment))
                    .collect(Collectors.toList());
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getInstitutionId() {
        return institutionId;
    }

    public void setInstitutionId(Integer institutionId) {
        this.institutionId = institutionId;
    }

    public String getInstitutionName() {
        return institutionName;
    }

    public void setInstitutionName(String institutionName) {
        this.institutionName = institutionName;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public int getNumMembers() {
        return numMembers;
    }

    public void setNumMembers(int numMembers) {
        this.numMembers = numMembers;
    }

    public int getNumActivities() {
        return numActivities;
    }

    public void setNumActivities(int numActivities) {
        this.numActivities = numActivities;
    }

    public int getNumAssessments() {
        return numAssessments;
    }

    public void setNumAssessments(int numAssessments) {
        this.numAssessments = numAssessments;
    }

    public int getNumVolunteers() {
        return numVolunteers;
    }

    public void setNumVolunteers(int numVolunteers) {
        this.numVolunteers = numVolunteers;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public List<AssessmentDto> getSelectedAssessments() {
        return selectedAssessments;
    }

    public void setSelectedAssessments(List<AssessmentDto> selectedAssessments) {
        this.selectedAssessments = selectedAssessments;
    }
}
