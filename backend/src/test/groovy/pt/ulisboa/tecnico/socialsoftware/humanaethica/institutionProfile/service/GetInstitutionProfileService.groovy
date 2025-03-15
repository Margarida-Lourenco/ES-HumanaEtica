package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.dto.ActivityDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.dto.AssessmentDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.dto.InstitutionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto


@DataJpaTest
class GetInstitutionProfileService extends SpockTest {
    def institution //with profile
    def otherInstitution //with no profile

    def setup() {
        deleteAll()

        institution = createInstitution(INSTITUTION_1_NAME, INSTITUTION_1_EMAIL, INSTITUTION_1_NIF)
        institution.setId(1)
        otherInstitution = createInstitution("institution2", "other@mail.com", "111111111")

        def activityDto = createActivityDto(ACTIVITY_NAME_2, ACTIVITY_REGION_2, 2,
        ACTIVITY_DESCRIPTION_2, THREE_DAYS_AGO, TWO_DAYS_AGO, ONE_DAY_AGO, null)

        def activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity) //institution must have one finished activity to have assessments

    }

    def "get institution profile valid" () {
        given:
        def volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        def assessment = createAssessment(institution, volunteer, ASSESSMENT_REVIEW_1)
        def assessmentDto = new AssessmentDto(assessment)

        def institutionProfileDto = createInstitutionProfileDto(1, 1, INSTITUTION_1_NAME,
                INSTITUTION_PROFILE_DESCRIPTION_1, 10, 5, 2, 20, 4.5, [assessmentDto])

        and:
        saveInstitutionProfile(institution, institutionProfileDto)

        when:
        def fetchedProfile = institutionProfileService.getInstitutionProfile(1)

        then:
        fetchedProfile != null
        fetchedProfile.shortDescription == INSTITUTION_PROFILE_DESCRIPTION_1
        fetchedProfile.numMembers == 10
        fetchedProfile.numActivities == 5
        fetchedProfile.numAssessments == 2
        fetchedProfile.numVolunteers == 20
        fetchedProfile.averageRating == 4.5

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

    def "institution exists but does not have a profile" () {
        when:
        institutionProfileService.getInstitutionProfile(otherInstitution.getId())

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.INSTITUTION_PROFILE_NOT_FOUND

    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}

}
