package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.dto.AssessmentDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto
import spock.lang.Specification
import spock.lang.Unroll

import java.time.LocalDateTime

class InstitutionProfileTest extends Specification {

    def institution
    def validDto
    def assessmentDtos
    
    def setup() {
        institution = Mock(Institution)
        institution.getId() >> 1
        institution.getName() >> "Test Institution"
        
        assessmentDtos = []
        def assessmentDto = new AssessmentDto()
        assessmentDtos.add(assessmentDto)
        
        validDto = new InstitutionProfileDto()
        validDto.with {
            shortDescription = "This is a valid short description"
            numMembers = 10
            numActivities = 5
            numAssessments = 2
            numVolunteers = 20
            averageRating = 4.5
            selectedAssessments = assessmentDtos
        }
    }
    
    def "create valid institution profile"() {
        given:
        def mockAssessment = Mock(Assessment)
        mockAssessment.getId() >> 1

        def assessmentDto = new AssessmentDto(id: 1)
        validDto.selectedAssessments = [assessmentDto] 
        
        institution.getAssessments() >> [mockAssessment]
        
        when:
        def profile = new InstitutionProfile(institution, validDto)
        
        then:
        profile.institution == institution
        profile.shortDescription == "This is a valid short description"
        profile.numMembers == 10
        profile.numActivities == 5
        profile.numAssessments == 2
        profile.numVolunteers == 20
        profile.averageRating == 4.5
    }
    
    def "create institution profile with null institution"() {
        when:
        new InstitutionProfile(null, validDto)
        
        then:
        def exception = thrown(HEException)
        exception.message == ErrorMessage.INSTITUTION_NULL.label
    }
    
    def "create institution profile with short description"() {
        given:
        validDto.shortDescription = "Too short"
        
        when:
        new InstitutionProfile(institution, validDto)
        
        then:
        def exception = thrown(HEException)
        exception.message == "Short description is too short. Minimum length is 10 characters"
    }
    
    
    def "create institution profile with insufficient selected assessments"() {
        given:
        validDto.numAssessments = 10
        validDto.selectedAssessments = []
        
        when:
        new InstitutionProfile(institution, validDto)
        
        then:
        def exception = thrown(HEException)
        exception.message == "Insufficient selected assessments. Minimum percentage is 50.0%"
    }

    def "create institution profile with insufficient recent selected assessments"() {
        given:
        def now = LocalDateTime.now()
        def mock1 = Mock(Assessment)
        mock1.getReviewDate() >> now
        mock1.getId() >> 1
        def mock2 = Mock(Assessment)
        mock2.getReviewDate() >> now.minusDays(1)
        mock2.getId() >> 2
        def mock3 = Mock(Assessment)
        mock3.getReviewDate() >> now.minusDays(2)
        mock3.getId() >> 3
        def mock4 = Mock(Assessment)
        mock4.getReviewDate() >> now.minusDays(3)
        mock4.getId() >> 4

        institution.getAssessments() >> [mock1, mock2, mock3, mock4]

        validDto.numAssessments = 4
        validDto.selectedAssessments = [new AssessmentDto(id: 3), new AssessmentDto(id: 4)]

        when:
        new InstitutionProfile(institution, validDto)
        
        then:
        def exception = thrown(HEException)
        exception.message == String.format(ErrorMessage.INSUFFICIENT_RECENT_ASSESSMENTS.label, "20.0")
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
