package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.Optional;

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
        
        if (institution != null) {
            List<Assessment> assessmentList = Optional.ofNullable(institutionProfileDto.getSelectedAssessments())
                .map(assessmentDtos -> assessmentDtos.stream()
                    .filter(dto -> dto != null && dto.getId() != null)
                    .map(dto -> {
                        return institution.getAssessments().stream()
                            .filter(assessment -> assessment != null && 
                                    assessment.getId() != null && 
                                    assessment.getId().equals(dto.getId()))
                            .findFirst()
                            .orElse(null);
                    })
                    .filter(assessment -> assessment != null)
                    .collect(Collectors.toList()))
                .orElse(new ArrayList<>());
            
            setSelectedAssessments(assessmentList);
        }
        
        checkInvariants();
    }
    
    private void checkInvariants() {
        if (institution == null) {
            throw new HEException(ErrorMessage.INSTITUTION_NULL);
        }
        
        if (shortDescription == null || shortDescription.length() < MIN_DESCRIPTION_LENGTH) {
            throw new HEException(ErrorMessage.SHORT_DESCRIPTION_TOO_SHORT, Integer.toString(MIN_DESCRIPTION_LENGTH));
        }
        
        if (numMembers < 0) {
            throw new HEException(ErrorMessage.NEGATIVE_NUMBER_OF_MEMBERS);
        }
        
        if (numActivities < 0) {
            throw new HEException(ErrorMessage.NEGATIVE_NUMBER_OF_ACTIVITIES);
        }
        
        if (numAssessments < 0) {
            throw new HEException(ErrorMessage.NEGATIVE_NUMBER_OF_ASSESSMENTS);
        }
        
        if (numVolunteers < 0) {
            throw new HEException(ErrorMessage.NEGATIVE_NUMBER_OF_VOLUNTEERS);
        }
        
        // Only check assessment percentage if we have assessments
        if (numAssessments > 0 && selectedAssessments != null && 
            (double) selectedAssessments.size() / numAssessments < MIN_SELECTED_ASSESSMENTS_PERCENTAGE) {
            throw new HEException(ErrorMessage.INSUFFICIENT_SELECTED_ASSESSMENTS, 
                                Double.toString(MIN_SELECTED_ASSESSMENTS_PERCENTAGE * 100));
        }

        // Only check recent assessments if we have selected assessments
        if (selectedAssessments != null && !selectedAssessments.isEmpty()) {
            int requiredRecentCount = (int) Math.ceil(selectedAssessments.size() * MIN_RECENT_ASSESSMENTS_PERCENTAGE);
            if (requiredRecentCount > 0) {
                List<Assessment> assessments = institution.getAssessments();
                if (assessments != null && !assessments.isEmpty()) {
                    List<Assessment> mostRecent = assessments.stream()
                            .sorted(Comparator.comparing(Assessment::getReviewDate).reversed())
                            .limit(requiredRecentCount)
                            .collect(Collectors.toList());
                    
                    if (!selectedAssessments.containsAll(mostRecent)) {
                        throw new HEException(ErrorMessage.INSUFFICIENT_RECENT_ASSESSMENTS, 
                                          Double.toString(MIN_RECENT_ASSESSMENTS_PERCENTAGE * 100));
                    }
                }
            }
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
        if (institution != null) {
            institution.setProfile(this);
        }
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
