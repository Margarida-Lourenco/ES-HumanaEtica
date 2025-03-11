package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.dto.ActivitySuggestionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import spock.lang.Unroll

import java.time.LocalDateTime

@DataJpaTest
class CreateActivitySuggestionMethodTest extends SpockTest {
    Institution institution = Mock()
    Volunteer volunteer = Mock()
    ActivitySuggestion otherActivitySuggestion = Mock()
    def activitySuggestionDto

    def setup() {
        given: "suggestion info"
        activitySuggestionDto = new ActivitySuggestionDto()
        activitySuggestionDto.name = SUGGESTION_NAME_1
        activitySuggestionDto.region = SUGGESTION_REGION_1
        activitySuggestionDto.participantsNumberLimit = 2
        activitySuggestionDto.description = SUGGESTION_DESCRIPTION_1
        activitySuggestionDto.startingDate = DateHandler.toISOString(IN_NINE_DAYS)
        activitySuggestionDto.endingDate = DateHandler.toISOString(IN_TEN_DAYS)
        activitySuggestionDto.applicationDeadline = DateHandler.toISOString(IN_SEVEN_DAYS_AND_FIVE_MIN)
    }

    def "create suggestion with volunteer and institution, has another suggestion"() {
        given:
        otherActivitySuggestion.getName() >> SUGGESTION_NAME_2
        institution.getSuggestions >> [otherActivitySuggestion]
        volunteer.getSuggestions >> [otherActivitySuggestion]

        when:
        def result = new ActivitySuggestion(activitySuggestionDto, institution, volunteer)

        then: "check result"
        result.getInstitution() == institution
        result.getVolunteer() == volunteer 
        result.getName() == SUGGESTION_NAME_1
        result.getRegion() == SUGGESTION_REGION_1
        result.getParticipantsNumberLimit() == 2
        result.getDescription() == SUGGESTION_DESCRIPTION_1
        result.getStartingDate() == IN_NINE_DAYS
        result.getEndingDate() == IN_TEN_DAYS
        result.getApplicationDeadline() == IN_SEVEN_DAYS_AND_FIVE_MIN
        and: "invocations"
        1 * institution.addSuggestion(_)
        1 * volunteer.addSuggestion(_)
    }

    
    @Unroll
    def "create suggestion and violate invariants name, region, and description are required: name=#name | region=#region | description=#description"() {
        given:
        otherActivitySuggestion.getName() >> SUGGESTION_NAME_2
        institution.getSuggestions() >> [otherActivitySuggestion]
        volunteer.getSuggestions >> [otherActivitySuggestion]

        and: "a suggestion dto"
        activitySuggestionDto = new ActivitySuggestionDto()
        activitySuggestionDto.setName(name)
        activitySuggestionDto.setRegion(region)
        activitySuggestionDto.setParticipantsNumberLimit(1)
        activitySuggestionDto.setDescription(description)
        activitySuggestionDto.setApplicationDeadline(DateHandler.toISOString(IN_SEVEN_DAYS_AND_FIVE_MIN))
        activitySuggestionDto.setStartingDate(DateHandler.toISOString(IN_NINE_DAYS))
        activitySuggestionDto.setEndingDate(DateHandler.toISOString(IN_TEN_DAYS))

        when:
        new ActivitySuggestion(activitySuggestionDto, institution, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        name                        | region                | description               || errorMessage
        null                        | SUGGESTION_REGION_1   | SUGGESTION_DESCRIPTION_1  || ErrorMessage.SUGGESTION_NAME_INVALID
        " "                         | SUGGESTION_REGION_1   | SUGGESTION_DESCRIPTION_1  || ErrorMessage.SUGGESTION_NAME_INVALID          
        SUGGESTION_NAME_1           | null                  | SUGGESTION_DESCRIPTION_1  || ErrorMessage.SUGGESTION_REGION_NAME_INVALID   
        SUGGESTION_NAME_1           | " "                   | SUGGESTION_DESCRIPTION_1  || ErrorMessage.SUGGESTION_REGION_NAME_INVALID   
        SUGGESTION_NAME_1           | SUGGESTION_REGION_1   | null                      || ErrorMessage.SUGGESTION_DESCRIPTION_INVALID   
        SUGGESTION_NAME_1           | SUGGESTION_REGION_1   | "  "                      || ErrorMessage.SUGGESTION_DESCRIPTION_INVALID
    }
    

    
    @Unroll
    def "create suggestion and violate dates are required invariant: deadline=#deadline | start=#start | end=#end"() {
        given:
        otherActivitySuggestion.getName() >> SUGGESTION_NAME_2
        institution.getSuggestions() >> [otherActivitySuggestion]
        volunteer.getSuggestions >> [otherActivitySuggestion]

        and: "a suggestion dto"
        activitySuggestionDto = new ActivitySuggestionDto()
        activitySuggestionDto.setName(SUGGESTION_NAME_1)
        activitySuggestionDto.setRegion(SUGGESTION_REGION_1)
        activitySuggestionDto.setParticipantsNumberLimit(1)
        activitySuggestionDto.setDescription(SUGGESTION_DESCRIPTION_1)
        activitySuggestionDto.setApplicationDeadline(deadline instanceof LocalDateTime ? DateHandler.toISOString(deadline) : deadline as String)
        activitySuggestionDto.setStartingDate(start instanceof LocalDateTime ? DateHandler.toISOString(start) : start as String)
        activitySuggestionDto.setEndingDate(end instanceof LocalDateTime ? DateHandler.toISOString(end) : end as String)

        when:
        new ActivitySuggestion(activitySuggestionDto, institution, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage


        where:
        deadline        | start                 | end           || errorMessage
        null            | IN_NINE_DAYS           | IN_TEN_DAYS || ErrorMessage.SUGGESTION_INVALID_DATE
        "  "            | IN_NINE_DAYS           | IN_TEN_DAYS || ErrorMessage.SUGGESTION_INVALID_DATE
        "2024-01-12"    | IN_NINE_DAYS           | IN_TEN_DAYS || ErrorMessage.SUGGESTION_INVALID_DATE
        IN_SEVEN_DAYS   | null                  | IN_TEN_DAYS || ErrorMessage.SUGGESTION_INVALID_DATE
        IN_SEVEN_DAYS   | "   "                 | IN_TEN_DAYS || ErrorMessage.SUGGESTION_INVALID_DATE
        IN_SEVEN_DAYS   | "2024-01-12 12:00:00" | IN_TEN_DAYS || ErrorMessage.SUGGESTION_INVALID_DATE
        IN_SEVEN_DAYS   | IN_NINE_DAYS           | null          || ErrorMessage.SUGGESTION_INVALID_DATE
        IN_SEVEN_DAYS   | IN_NINE_DAYS           | "     "       || ErrorMessage.SUGGESTION_INVALID_DATE
        IN_SEVEN_DAYS   | IN_NINE_DAYS           | "12:00:00"    || ErrorMessage.SUGGESTION_INVALID_DATE
    }
    

    
    @Unroll
    def "create activity and violate has 1 to 5 participants : participants=#participants"() {
        given:
        otherActivitySuggestion.getName() >> SUGGESTION_NAME_2
        institution.getSuggestions() >> [otherActivitySuggestion]
        volunteer.getSuggestions >> [otherActivitySuggestion]
        
        and: "a suggestion dto"
        activitySuggestionDto = new ActivitySuggestionDto()
        activitySuggestionDto.setName(SUGGESTION_NAME_1)
        activitySuggestionDto.setRegion(SUGGESTION_REGION_1)
        activitySuggestionDto.setParticipantsNumberLimit(participants)
        activitySuggestionDto.setDescription(SUGGESTION_DESCRIPTION_1)
        activitySuggestionDto.setApplicationDeadline(DateHandler.toISOString(IN_SEVEN_DAYS_AND_FIVE_MIN))
        activitySuggestionDto.setStartingDate(DateHandler.toISOString(IN_NINE_DAYS))
        activitySuggestionDto.setEndingDate(DateHandler.toISOString(IN_TEN_DAYS))

        when:
        new ActivitySuggestion(activitySuggestionDto, institution, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SUGGESTION_SHOULD_HAVE_ONE_TO_FIVE_PARTICIPANTS

        where:
        participants << [null, -5, 0, 6, 10]
    }
    

    
    @Unroll
    def "create activity suggestion violate date precedence invariants: deadline=#deadline | start=#start | end=#end"() {
        given:
        otherActivitySuggestion.getName() >> SUGGESTION_NAME_2
        institution.getSuggestions() >> [otherActivitySuggestion]
        volunteer.getSuggestions >> [otherActivitySuggestion]

        and: "a suggestion dto"
        activitySuggestionDto = new ActivitySuggestionDto()
        activitySuggestionDto.setName(SUGGESTION_NAME_1)
        activitySuggestionDto.setRegion(SUGGESTION_REGION_1)
        activitySuggestionDto.setParticipantsNumberLimit(1)
        activitySuggestionDto.setDescription(SUGGESTION_DESCRIPTION_1)
        activitySuggestionDto.setApplicationDeadline(deadline instanceof LocalDateTime ? DateHandler.toISOString(deadline) : deadline as String)
        activitySuggestionDto.setStartingDate(start instanceof LocalDateTime ? DateHandler.toISOString(start) : start as String)
        activitySuggestionDto.setEndingDate(end instanceof LocalDateTime ? DateHandler.toISOString(end) : end as String)

        when:
        new ActivitySuggestion(activitySuggestionDto, institution, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        deadline        | start         | end           || errorMessage
        IN_SEVEN_DAYS   | NOW           | IN_THREE_DAYS || ErrorMessage.SUGGESTION_APPLICATION_DEADLINE_AFTER_START
        IN_SEVEN_DAYS   | IN_SEVEN_DAYS | IN_THREE_DAYS || ErrorMessage.SUGGESTION_APPLICATION_DEADLINE_AFTER_START
        IN_TWO_DAYS     | IN_SEVEN_DAYS | NOW           || ErrorMessage.SUGGESTION_START_AFTER_END
        IN_TWO_DAYS     | IN_SEVEN_DAYS | IN_TWO_DAYS   || ErrorMessage.SUGGESTION_START_AFTER_END
    }
    

    
    // same name suggestion by that volunteer - CHECK IF CORRECT AFTER INVARIANTS FINISHED
    @Unroll
    def "create suggestion violate unique name per volunteer invariant"() {
        given:
        otherActivitySuggestion.getName() >> SUGGESTION_NAME_2
        institution.getSuggestions() >> [otherActivitySuggestion]
        volunteer.getSuggestions() >> [otherActivitySuggestion]

        and: "a suggestion dto"
        activitySuggestionDto = new ActivitySuggestionDto()
        activitySuggestionDto.setName(SUGGESTION_NAME_2)
        activitySuggestionDto.setRegion(SUGGESTION_REGION_1)
        activitySuggestionDto.setParticipantsNumberLimit(1)
        activitySuggestionDto.setDescription(SUGGESTION_DESCRIPTION_1)
        activitySuggestionDto.setApplicationDeadline(DateHandler.toISOString(IN_SEVEN_DAYS_AND_FIVE_MIN))
        activitySuggestionDto.setStartingDate(DateHandler.toISOString(IN_NINE_DAYS))
        activitySuggestionDto.setEndingDate(DateHandler.toISOString(IN_TEN_DAYS))

        when:
        new ActivitySuggestion(activitySuggestionDto, institution, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SUGGESTION_MADE_BY_SAME_VOLUNTEER
    }
    
    
    // description shorter than 10 caracters - CHECK IF CORRECT AFTER INVARIANTS FINISHED
    @Unroll
    def "create suggestion violate description lenght invariant"() {
        given:
        otherActivitySuggestion.getName() >> SUGGESTION_NAME_2
        institution.getSuggestions() >> [otherActivitySuggestion]
        volunteer.getSuggestions >> [otherActivitySuggestion]

        and: "a suggestion dto"
        activitySuggestionDto = new ActivitySuggestionDto()
        activitySuggestionDto.setName(SUGGESTION_NAME_2)
        activitySuggestionDto.setRegion(SUGGESTION_REGION_1)
        activitySuggestionDto.setParticipantsNumberLimit(1)
        activitySuggestionDto.setDescription("short")
        activitySuggestionDto.setApplicationDeadline(DateHandler.toISOString(IN_SEVEN_DAYS_AND_FIVE_MIN))
        activitySuggestionDto.setStartingDate(DateHandler.toISOString(IN_NINE_DAYS))
        activitySuggestionDto.setEndingDate(DateHandler.toISOString(IN_TEN_DAYS))

        when:
        new ActivitySuggestion(activitySuggestionDto, institution, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SUGGESTION_LENGTH_TOO_SHORT
    }



    // deadline deve é menos de 7 dias - CHECK IF CORRECT AFTER INVARIANTS FINISHED
    @Unroll
    def "create suggestion violate deadline distance to creation date invariant"() {
        given:
        otherActivitySuggestion.getName() >> SUGGESTION_NAME_2
        institution.getSuggestions() >> [otherActivitySuggestion]
        volunteer.getSuggestions >> [otherActivitySuggestion]

        and: "a suggestion dto"
        activitySuggestionDto = new ActivitySuggestionDto()
        activitySuggestionDto.setName(SUGGESTION_NAME_2)
        activitySuggestionDto.setRegion(SUGGESTION_REGION_1)
        activitySuggestionDto.setParticipantsNumberLimit(1)
        activitySuggestionDto.setDescription(SUGGESTION_DESCRIPTION_1)
        activitySuggestionDto.setApplicationDeadline(deadline instanceof LocalDateTime ? DateHandler.toISOString(deadline) : deadline as String)
        activitySuggestionDto.setStartingDate(DateHandler.toISOString(IN_NINE_DAYS))
        activitySuggestionDto.setEndingDate(DateHandler.toISOString(IN_TEN_DAYS))

        when:
        new ActivitySuggestion(activitySuggestionDto, institution, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        deadline        || errorMessage
        IN_TWO_DAYS     || ErrorMessage.SUGGESTION_DEADLINE_TOO_CLOSE
        IN_SEVEN_DAYS   || ErrorMessage.SUGGESTION_DEADLINE_TOO_CLOSE // or null?
    }


    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}