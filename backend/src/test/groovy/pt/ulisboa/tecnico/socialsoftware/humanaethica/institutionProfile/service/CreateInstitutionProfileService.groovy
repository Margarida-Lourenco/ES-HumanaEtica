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
class CreateInstitutionProfileService extends SpockTest {
    def institution //with profile
    def otherInstitution //with no profile

    def setup() {
        deleteAll()

        institution = createInstitution(INSTITUTION_1_NAME, INSTITUTION_1_EMAIL, INSTITUTION_1_NIF)
        otherInstitution = createInstitution("institution2", "other@mail.com", "111111111")

        def activityDto = createActivityDto(ACTIVITY_NAME_2, ACTIVITY_REGION_2, 2,
                ACTIVITY_DESCRIPTION_2, THREE_DAYS_AGO, TWO_DAYS_AGO, ONE_DAY_AGO, null)

        def activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity) //institution must have one finished activity to have assessments

    }

    def "create valid institution profile" () {
        given:
        def volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        def assessment = createAssessment(institution, volunteer, ASSESSMENT_REVIEW_1)
        def assessmentDto = new AssessmentDto(assessment)

        def institutionProfileDto = createInstitutionProfileDto(1, institution.getId(), INSTITUTION_1_NAME,
                INSTITUTION_PROFILE_DESCRIPTION_1, 10, 5, 2, 20, 4.5, [assessmentDto])

        def initialSize = institutionProfileRepository.findAll().size()

        when:
        def createdProfile = institutionProfileService.createInstitutionProfile(institution.getId(), institutionProfileDto)

        then:
        createdProfile != null
        createdProfile.shortDescription == INSTITUTION_PROFILE_DESCRIPTION_1
        createdProfile.numMembers == 10
        createdProfile.numActivities == 5
        createdProfile.numAssessments == 2
        createdProfile.numVolunteers == 20
        createdProfile.averageRating == 4.5
        createdProfile.getSelectedAssessments().size() == 1

        and:
        institutionProfileRepository.findAll().size() == initialSize + 1

        def storedProfile = institutionProfileRepository.findAll().get(initialSize)
        storedProfile.shortDescription == createdProfile.shortDescription
        storedProfile.numMembers == createdProfile.numMembers
        storedProfile.numActivities == createdProfile.numActivities
        storedProfile.numAssessments == createdProfile.numAssessments
        storedProfile.numVolunteers == createdProfile.numVolunteers
        storedProfile.averageRating == createdProfile.averageRating
        storedProfile.getSelectedAssessments().size() == 1

    }

    def "institution already has a profile" () {
        given:
        def volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        def assessment = createAssessment(institution, volunteer, ASSESSMENT_REVIEW_1)
        def assessmentDto = new AssessmentDto(assessment)

        def institutionProfileDto = createInstitutionProfileDto(1, institution.getId(), INSTITUTION_1_NAME,
                INSTITUTION_PROFILE_DESCRIPTION_1, 10, 5, 2, 20, 4.5, [assessmentDto])

        def initialSize = institutionProfileRepository.findAll().size()

        and:
        saveInstitutionProfile(institution, institutionProfileDto)

        when:
        def createdProfile = institutionProfileService.createInstitutionProfile(institution.getId(), institutionProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.INSTITUTION_HAS_PROFILE

        and:
        institutionProfileRepository.findAll().size() == initialSize + 1 //previous save

    }

    def "institution ID is null or does not exit" () {
        given:
        def institutionProfileDto = new InstitutionProfileDto()

        when:
        institutionProfileService.createInstitutionProfile(null, institutionProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.INSTITUTION_NOT_FOUND

    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}

}
