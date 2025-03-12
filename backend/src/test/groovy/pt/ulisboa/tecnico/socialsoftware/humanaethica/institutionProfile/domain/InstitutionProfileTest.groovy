package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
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
        exception.message == ErrorMessage.INSTITUTION_NULL.label_FOUND.label
    }
    
    def "create institution profile with short description"() {
        given:
        validDto.shortDescription = "Too short"
        
        when:
        new InstitutionProfile(institution, validDto)
        
        then:
        def exception = thrown(HEException)
        exception.message == "Short description must be at least 10 characters"HORT.label, 10)
    }
    
    @Unroll
    def "create institution profile with negative #field"() {
        given:
        validDto."$field" = -1
        
        when:
        new InstitutionProfile(institution, validDto)
        
        then:
        def exception = thrown(HEException)
        exception.message == "Number of $exceptionMessage cannot be negative"
        
        where:
        field           | exceptionMessage
        "numMembers"    | "members"age.NEGATIVE_NUMBER_OF_MEMBERS
        "numActivities" | "activities".NEGATIVE_NUMBER_OF_ACTIVITIES
        "numAssessments"| "assessments"NEGATIVE_NUMBER_OF_ASSESSMENTS
        "numVolunteers" | "volunteers".NEGATIVE_NUMBER_OF_VOLUNTEERS
    }
    
    def "create institution profile with insufficient selected assessments"() {
        given:
        validDto.numAssessments = 10
        validDto.selectedAssessments = []
        
        when:
        new InstitutionProfile(institution, validDto)
        
        then:
        def exception = thrown(HEException)
        exception.message.startsWith("Selected assessments must be at least 50.0% of total assessments")
    }

    def "create institution profile with insufficient recent selected assessments"() {
        given:
        // Create mock assessments with different dates
        def assessmentMock1 = Mock(Assessment)
        def assessmentMock2 = Mock(Assessment)
        def assessmentMock3 = Mock(Assessment)
        def assessmentMock4 = Mock(Assessment)
        
        // Set up dates for assessments - newest to oldest
        def now = LocalDateTime.now()
        assessmentMock1.getReviewDate() >> now
        assessmentMock2.getReviewDate() >> now.minusDays(1)
        assessmentMock3.getReviewDate() >> now.minusDays(2)
        assessmentMock4.getReviewDate() >> now.minusDays(3)
        
        // Create a list of all assessments
        def allAssessments = [assessmentMock1, assessmentMock2, assessmentMock3, assessmentMock4]
        
        // Mock the institution to return all assessments
        institution.getAllAssessments() >> allAssessments
        
        // Create selected assessments - missing the most recent ones
        def selectedAssessments = [assessmentMock3, assessmentMock4]
        
        // Create DTOs for the selected assessments
        validDto.selectedAssessments = [3, 4].collect { new AssessmentDto() }
        validDto.numAssessments = 4
        
        // Mock the conversion from DTO to Assessment
        // We need to override the map behavior in the constructor to return our mocked assessments
        InstitutionProfile.metaClass.constructor = { Institution inst, InstitutionProfileDto dto ->
            def profile = new InstitutionProfile()
            profile.institution = inst
            profile.shortDescription = dto.shortDescription
            profile.numMembers = dto.numMembers
            profile.numActivities = dto.numActivities
            profile.numAssessments = dto.numAssessments
            profile.numVolunteers = dto.numVolunteers
            profile.averageRating = dto.averageRating
            profile.selectedAssessments = selectedAssessments
            profile.checkInvariants()
            profile
        }
        
        when:
        new InstitutionProfile(institution, validDto)
        
        then:
        def exception = thrown(HEException)
        exception.message == String.format(ErrorMessage.INSUFFICIENT_RECENT_ASSESSMENTS.label, "20.0")
    }
}
