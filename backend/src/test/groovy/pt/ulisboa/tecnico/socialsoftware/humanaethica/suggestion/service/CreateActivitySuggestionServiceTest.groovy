package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.service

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
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import spock.lang.Unroll


@DataJpaTest
class CreateActivitySuggestionServiceTest extends SpockTest {
    public static final String EXIST = 'exist'
    public static final String NO_EXIST = 'noExist'
   
    def volunteer
    def institution


    def setup() {
        deleteAll()

        institution = institutionService.getDemoInstitution()  
        volunteer = authUserService.loginDemoVolunteerAuth().getUser()  
        volunteer = userRepository.findById(volunteer.id).orElse(null)
        assert volunteer instanceof Volunteer

        if (activitySuggestionRepository.findAll().size() == 0) {
            def suggestionDto = createActivitySuggestionDto(1, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1,
                NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)
            def activitySuggestion = new ActivitySuggestion(suggestionDto, institution, volunteer)
            activitySuggestionRepository.save(activitySuggestion)
        }
    }

    def "create activity suggestion"() {
        given:
        def activitySuggestionDto = createActivitySuggestionDto(
            1, SUGGESTION_NAME_2, SUGGESTION_REGION_2, 1, SUGGESTION_DESCRIPTION_2,
            NOW, IN_NINE_DAYS, IN_TEN_DAYS, IN_EIGHT_DAYS
        )

        def initialSize = activitySuggestionRepository.findAll().size() 

        when:
        def result = activitySuggestionService.createActivitySuggestion(volunteer.id, institution.id, activitySuggestionDto)

        then:
        result.name == SUGGESTION_NAME_2
        result.description == SUGGESTION_DESCRIPTION_2
        result.region == SUGGESTION_REGION_2
        result.participantsNumberLimit == 1
        result.startingDate != null
        result.endingDate != null
        result.applicationDeadline != null

        and:
        activitySuggestionRepository.findAll().size() == initialSize + 1 

        def storedSuggestion = activitySuggestionRepository.findAll().get(initialSize)
        storedSuggestion.name == SUGGESTION_NAME_2
        storedSuggestion.region == SUGGESTION_REGION_2
        storedSuggestion.description == SUGGESTION_DESCRIPTION_2
        storedSuggestion.institution.id == institution.id
        storedSuggestion.volunteer.id == volunteer.id

        cleanup:
        deleteAll()
    }


    @Unroll
    def "invalid arguments: volunteerId=#volunteerId | institutionId=#institutionId"() {
        //def initialSize = activitySuggestionRepository.findAll().size()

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
       // EXIST         | EXIST         |   NO_EXIST  || ErrorMessage.INSTITUTION_NOT_FOUND
        
    }

    def cleanup() {
        deleteAll()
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
