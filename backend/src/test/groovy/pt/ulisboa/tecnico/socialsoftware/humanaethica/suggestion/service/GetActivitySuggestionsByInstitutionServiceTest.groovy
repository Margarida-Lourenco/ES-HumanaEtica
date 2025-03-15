package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.domain.ActivitySuggestion
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Member
import org.checkerframework.checker.units.qual.A
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.dto.ActivitySuggestionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import spock.lang.Unroll
import org.springframework.security.core.context.SecurityContextHolder;


@DataJpaTest
class GetActivitySuggestionsByInstitutionServiceTest extends SpockTest {
    public static final String EXIST = 'exist'
    public static final String NO_EXIST = 'noExist'
    def institution
    def otherInstitution
    def volunteer
    def member

    def setup() {
        deleteAll()
        institution = institutionService.getDemoInstitution()
        otherInstitution = createInstitution(INSTITUTION_1_NAME, INSTITUTION_1_EMAIL, INSTITUTION_1_NIF)
        volunteer = authUserService.loginDemoVolunteerAuth().getUser()
        volunteer = userRepository.findById(volunteer.id).orElse(null)
        assert volunteer instanceof Volunteer

        def suggestionDto_1 = createActivitySuggestionDto(1, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1,
            NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)

        def suggestionDto_2 = createActivitySuggestionDto(1, SUGGESTION_NAME_2, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1,
                NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)

        def activitySuggestion_1 = new ActivitySuggestion(suggestionDto_1, institution, volunteer)
        activitySuggestionRepository.save(activitySuggestion_1)

        def activitySuggestion_2 = new ActivitySuggestion(suggestionDto_2, otherInstitution, volunteer)
        activitySuggestionRepository.save(activitySuggestion_2)
    }

    def "get two suggestions of the same institution"() {
        given:

        def volunteerOne = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        def volunteerTwo = createVolunteer(USER_2_NAME, USER_2_USERNAME, USER_2_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
       
        def suggestionDto_1 = createActivitySuggestionDto(1, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1,
            NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)

        def suggestionDto_2 = createActivitySuggestionDto(2, SUGGESTION_NAME_2, SUGGESTION_REGION_2, 2, SUGGESTION_DESCRIPTION_2,
            NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)

        and:
        saveSuggestion(institution, volunteerOne, suggestionDto_1)
        saveSuggestion(institution, volunteerTwo, suggestionDto_2)

        when:
        def suggestionsByInstitution = activitySuggestionService.getActivitySuggestionsByInstitution(institution.id)

        then:
        suggestionsByInstitution.size() == 3
        suggestionsByInstitution.get(1).getName() == SUGGESTION_NAME_1
        suggestionsByInstitution.get(2).getName() == SUGGESTION_NAME_2

        cleanup:
        deleteAll()
    }

    def "get one suggestion of an institution"() {
        given:
        def volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        
        def suggestionDto_1 = createActivitySuggestionDto(1, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1,
            NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)

        def suggestionDto_2 = createActivitySuggestionDto(2, SUGGESTION_NAME_2, SUGGESTION_REGION_2, 2, SUGGESTION_DESCRIPTION_2,
            NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)

        and:
        saveSuggestion(institution, volunteer, suggestionDto_1)
        saveSuggestion(otherInstitution, volunteer, suggestionDto_2)

        when:
        def suggestionsByInstitution = activitySuggestionService.getActivitySuggestionsByInstitution(institution.id)

        then:
        suggestionsByInstitution.size() == 2
        suggestionsByInstitution.get(1).getName() == SUGGESTION_NAME_1

        cleanup:
        deleteAll()
    }

    @Unroll
    def "invalid arguments: volunteerId=#volunteerId | institutionId=#institutionId"() {
        given:
        def suggestionDto = new ActivitySuggestionDto()

        def initialSize = activitySuggestionRepository.findAll().size()

        when:
        activitySuggestionService.createActivitySuggestion(getVolunteerId(volunteerId), getInstitutionId(institutionId), getActivitySuggestionDto(value,suggestionDto))

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage
        and:
        activitySuggestionRepository.findAll().size() == initialSize

        where:
        volunteerId   | institutionId |   value     || errorMessage
        null          | EXIST         |   EXIST     || ErrorMessage.USER_NOT_FOUND
        NO_EXIST      | EXIST         |   EXIST     || ErrorMessage.USER_NOT_FOUND
        EXIST         | null          |   EXIST     || ErrorMessage.INSTITUTION_NOT_FOUND
        EXIST         | NO_EXIST      |   EXIST     || ErrorMessage.INSTITUTION_NOT_FOUND
        
    }

    def cleanup() {
        deleteAll()
    }


    def "institution does not exist or is null: institutionId=#institutionId"() {
        when:
        activitySuggestionService.getActivitySuggestionsByInstitution(institutionId)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.INSTITUTION_NOT_FOUND

        where:
        institutionId << [null, 222]
    }

    def getVolunteerId(volunteerId) {
        if (volunteerId == EXIST)
            return volunteer.id
        else if (volunteerId == NO_EXIST)
            return 222
        else
            return null
    }

    def getInstitutionId(institutionId) {
        if (institutionId == "EXIST")
            return institution.id
        else if (institutionId == "NO_EXIST")
            return 222  
        else
            return null
    }

    def getActivitySuggestionDto(value, activitySuggestionDto) {
        if (value == EXIST) {
            return activitySuggestionDto
        }
        return null
    }



    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
