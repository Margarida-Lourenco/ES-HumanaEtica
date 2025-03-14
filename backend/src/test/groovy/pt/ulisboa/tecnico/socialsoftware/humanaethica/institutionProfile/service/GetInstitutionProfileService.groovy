package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.dto.AssessmentDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto

@DataJpaTest
class GetInstitutionProfileService extends SpockTest {
    def institution
    def institutionProfile
    def institutionProfileDto
    def assessmentDtos

    def setup() {
        deleteAll()

        institution = Mock(Institution)
        institution.getId() >> 1
        institution.getName() >> "Test Institution"
        assert institution instanceof Institution

        def mockAssessment1 = Mock(Assessment)
        mockAssessment1.getId() >> 1
        def mockAssessment2 = Mock(Assessment)
        mockAssessment2.getId() >> 1
        institution.addAssessment(mockAssessment1)
        institution.addAssessment(mockAssessment2)

        assessmentDtos = new ArrayList<AssessmentDto>()
        def assessmentDto1 = new AssessmentDto(id: 1)
        assessmentDtos.add(assessmentDto1)

        institutionProfileDto = new InstitutionProfileDto()
        institutionProfileDto.shortDescription = "This is a valid short description"
        institutionProfileDto.numMembers = 10
        institutionProfileDto.numActivities = 5
        institutionProfileDto.numAssessments = 2
        institutionProfileDto.numVolunteers = 20
        institutionProfileDto.averageRating = 4.5
        institutionProfileDto.setSelectedAssessments(assessmentDtos)

        institutionProfile = new InstitutionProfile(institution, institutionProfileDto)
    }

    def "get institution profile valid" () {
        when:
        def fetchedProfile = institutionProfileService.getInstitutionProfile(institution.getId())

        then:
        fetchedProfile != null
        fetchedProfile.shortDescription == "This is a valid short description"
        fetchedProfile.numMembers == 10
        fetchedProfile.numActivities == 5
        fetchedProfile.numAssessments == 2
        fetchedProfile.numVolunteers == 20
        fetchedProfile.averageRating == 4.5

        cleanup:
        deleteAll()
    }

    def "institution ID is null or does not exist: institutionId=#institutionId" () {
        when:
        institutionProfileService.getInstitutionProfile(institutionId)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.INSTITUTION_NOT_FOUND

        where:
        institutionId << [null, 222]
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}

}
