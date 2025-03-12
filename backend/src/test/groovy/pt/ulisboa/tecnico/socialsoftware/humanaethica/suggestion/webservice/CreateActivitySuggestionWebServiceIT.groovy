package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.domain.ActivitySuggestion
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.dto.ActivitySuggestionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Member
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler




@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreateActivitySuggestionWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    def institution
    def suggestionDto
    def volunteer


    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        institution = institutionService.getDemoInstitution()
        def volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
 

        suggestionDto = createActivitySuggestionDto(1, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1,
            NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)
        
        def activitySuggestion = new ActivitySuggestion(suggestionDto, institution, volunteer)
        activitySuggestionRepository.save(activitySuggestion)

    }

    def 'volunteer create activity suggestion'() {
        given:
        demoVolunteerLogin()

        when:
        def response = webClient.post()
                .uri('/institutions/' + institution.id + '/suggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(suggestionDto)
                .retrieve()
                .bodyToMono(ActivitySuggestionDto.class)
                .block()

        then: "check response data"
        //response.id == 2
        response.name == SUGGESTION_NAME_1
        response.region == SUGGESTION_REGION_1
        response.participantsNumberLimit == 1
        response.description == SUGGESTION_DESCRIPTION_1
        response.startingDate == DateHandler.toISOString(IN_NINE_DAYS)
        response.endingDate == DateHandler.toISOString(IN_TEN_DAYS)
        response.applicationDeadline == DateHandler.toISOString(IN_EIGHT_DAYS)

        and: 'check database data'
        activitySuggestionRepository.count() == 2
        def suggestion = activitySuggestionRepository.findAll().get(1)
        //suggestion.getId() == 2
        suggestion.getName() == SUGGESTION_NAME_1
        suggestion.getRegion() == SUGGESTION_REGION_1
        suggestion.getParticipantsNumberLimit() == 1
        suggestion.getDescription() == SUGGESTION_DESCRIPTION_1
        suggestion.getStartingDate().withNano(0) == IN_NINE_DAYS.withNano(0)
        suggestion.getEndingDate().withNano(0) == IN_TEN_DAYS.withNano(0)
        suggestion.getApplicationDeadline().withNano(0) == IN_EIGHT_DAYS.withNano(0)

        cleanup:
        deleteAll()
    }

    def 'volunteer create activity suggestion with error'() {
        given:
        demoVolunteerLogin()
        and: 'a name with blanks'
        suggestionDto.name = "  "

        when:
        def response = webClient.post()
                .uri('/institutions/' + institution.id + '/suggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(suggestionDto)
                .retrieve()
                .bodyToMono(ActivitySuggestionDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST
        activitySuggestionRepository.count() == 1

        cleanup:
        deleteAll()
    }

    
    def 'member cannot create activity suggestion'() {
        given:
        demoMemberLogin()

        when:
        def response = webClient.post()
                .uri('/institutions/' + institution.id + '/suggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(suggestionDto)
                .retrieve()
                .bodyToMono(ActivitySuggestionDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        activitySuggestionRepository.count() == 1

        cleanup:
        deleteAll()
    }
    

    def 'admin cannot create activity suggestion'() {
        given:
        demoAdminLogin()

        when:
        def response = webClient.post()
                .uri('/institutions/' + institution.id + '/suggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(suggestionDto)
                .retrieve()
                .bodyToMono(ActivitySuggestionDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        activitySuggestionRepository.count() == 1
        
        cleanup:
        deleteAll()
    }

}
