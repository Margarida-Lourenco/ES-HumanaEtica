package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

@Entity
public class InstitutionProfile {
    public static final int MIN_DESCRIPTION_LENGTH = 10;
    public static final double MIN_RECENT_ASSESSMENTS_PERCENTAGE = 0.2;
    public static final double MIN_SELECTED_ASSESSMENTS_PERCENTAGE = 0.5;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @OneToOne
    private Institution institution;
    
    private String shortDescription;
    private int numMembers;
    private int numActivities;
    private int numAssessments;
    private int numVolunteers;
    private double averageRating;
    
    @OneToMany
    private List<Assessment> selectedAssessments = new ArrayList<>();
    
    // Required by JPA
    protected InstitutionProfile() {
    }
    
    public InstitutionProfile(Institution institution, InstitutionProfileDto institutionProfileDto) {
        setInstitution(institution);
        setShortDescription(institutionProfileDto.getShortDescription());
        setNumMembers(institutionProfileDto.getNumMembers());
        setNumActivities(institutionProfileDto.getNumActivities());
        setNumAssessments(institutionProfileDto.getNumAssessments());
        setNumVolunteers(institutionProfileDto.getNumVolunteers());
        setAverageRating(institutionProfileDto.getAverageRating());
        setSelectedAssessments(institutionProfileDto.getSelectedAssessments() != null ? 
                               institutionProfileDto.getSelectedAssessments().stream()
                                   .<Assessment>map(assessmentDto -> {
                                       // TODO: you would convert dto to Assessment entity
                                       return null; 
                                   })
                                   .collect(Collectors.toList()) : 
                               new ArrayList<>());
        
        checkInvariants();
    }
    
    private void checkInvariants() {
        if (institution == null) {
            throw new HEException("Institution cannot be null");
        }
        
        if (shortDescription == null || shortDescription.length() < MIN_DESCRIPTION_LENGTH) {
            throw new HEException("Short description must be at least " + MIN_DESCRIPTION_LENGTH + " characters");
        }
        
        if (numMembers < 0) {
            throw new HEException("Number of members cannot be negative");
        }
        
        if (numActivities < 0) {
            throw new HEException("Number of activities cannot be negative");
        }
        
        if (numAssessments < 0) {
            throw new HEException("Number of assessments cannot be negative");
        }
        
        if (numVolunteers < 0) {
            throw new HEException("Number of volunteers cannot be negative");
        }
        
        if (averageRating < 0 || averageRating > 5) {
            throw new HEException("Average rating must be between 0 and 5");
        }
        
        if (selectedAssessments != null && numAssessments > 0 && 
            (double) selectedAssessments.size() / numAssessments < MIN_SELECTED_ASSESSMENTS_PERCENTAGE) {
            throw new HEException("Selected assessments must be at least " + 
                                  MIN_SELECTED_ASSESSMENTS_PERCENTAGE * 100 + "% of total assessments");
        }
    }
    
    public Integer getId() {
        return id;
    }
    
    public Institution getInstitution() {
        return institution;
    }
    
    public void setInstitution(Institution institution) {
        this.institution = institution;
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
    
    public List<Assessment> getSelectedAssessments() {
        return selectedAssessments;
    }
    
    public void setSelectedAssessments(List<Assessment> selectedAssessments) {
        if (selectedAssessments != null) {
            this.selectedAssessments = selectedAssessments;
        }
    }
    
    public void addSelectedAssessment(Assessment assessment) {
        if (assessment != null) {
            this.selectedAssessments.add(assessment);
        }
    }
    
    public void removeSelectedAssessment(Assessment assessment) {
        if (assessment != null) {
            this.selectedAssessments.remove(assessment);
        }
    }
}
