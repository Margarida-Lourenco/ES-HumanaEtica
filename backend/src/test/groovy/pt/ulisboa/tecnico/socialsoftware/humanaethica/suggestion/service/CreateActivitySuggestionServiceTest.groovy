package pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.service

import org.checkerframework.checker.units.qual.A
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.domain.ActivitySuggestion
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.dto.ActivitySuggestionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import spock.lang.Unroll


@DataJpaTest
class CreateActivitySuggestionServiceTest extends SpockTest {

    def user
    def institution


    def setup() {
        institution = institutionService.getDemoInstitution()  
        volunteer = authUserService.loginDemoVolunteerAuth().getUser()  
    }

    def "create activity suggestion"() {
        given:
        def activitySuggestionDto = createActivitySuggestionDto(
            1, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 10, SUGGESTION_DESCRIPTION_1,
            IN_ONE_DAY,IN_TWO_DAYS,IN_THREE_DAYS
        )

        when:
        def result = activitySuggestionService.createActivitySuggestion(user.id, institution.id, activitySuggestionDto)

        then:
        result.name == SUGGESTION_NAME_1
        result.description == SUGGESTION_DESCRIPTION_1
        result.region == SUGGESTION_REGION_1
        result.participantsNumberLimit == 10
        result.startingDate != null
        result.endingDate != null
        result.applicationDeadline != null
        and:
        activitySuggestionRepository.findAll().size() == 1
        def storedSuggestion = activitySuggestionRepository.findAll().get(0)
        storedSuggestion.name == SUGGESTION_NAME_1
        storedSuggestion.region == SUGGESTION_REGION_1
        storedSuggestion.description == SUGGESTION_DESCRIPTION_1
        storedSuggestion.institution.id == institution.id
        storedSuggestion.user.id == user.id
    }

    @Unroll
    def "invalid arguments: userId=#userId | institutionId=#institutionId"() {
        given:
        def activitySuggestionDto = createActivitySuggestionDto(
            1, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 10, SUGGESTION_DESCRIPTION_1,
            IN_ONE_DAY,IN_TWO_DAYS,IN_THREE_DAYS
        )

        when:
        activitySuggestionService.createActivitySuggestion(getUserId(userId), getInstitutionId(institutionId), activitySuggestionDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage
        and:
        activitySuggestionRepository.findAll().size() == 0

        where:
        userId   | institutionId | errorMessage
        null     | EXIST         | ErrorMessage.USER_NOT_FOUND
        NO_EXIST | EXIST         | ErrorMessage.USER_NOT_FOUND
        EXIST    | null          | ErrorMessage.INSTITUTION_NOT_FOUND
        EXIST    | NO_EXIST      | ErrorMessage.INSTITUTION_NOT_FOUND
        EXIST    | EXIST         | ErrorMessage.ACTIVITY_SUGGESTION_REQUIRES_NAME
    }

    def getUserId(userId) {
        if (userId == "EXIST")
            return user.id
        else if (userId == "NO_EXIST")
            return 999  
        else
            return null
    }

    def getInstitutionId(institutionId) {
        if (institutionId == "EXIST")
            return institution.id
        else if (institutionId == "NO_EXIST")
            return 999  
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
