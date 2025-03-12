package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import org.springframework.http.HttpStatus

import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.domain.ActivitySuggestion
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.dto.ActivitySuggestionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Member



@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GetActivitySuggestionsWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    def institution

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        institution = institutionService.getDemoInstitution()
        // def volunteer = authUserService.loginDemoVolunteerAuth().getUser()
        // volunteer = userRepository.findById(volunteer.id).orElse(null)
        def volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)

        given: "suggestion info"
        def suggestionDto = createActivitySuggestionDto(0, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1,
            NOW, IN_NINE_DAYS,IN_TEN_DAYS,IN_EIGHT_DAYS)
        
        and: "a suggestion"
        def suggestion1 = new ActivitySuggestion(suggestionDto, institution, volunteer)
        activitySuggestionRepository.save(suggestion1)

        and: 'another suggestion'
        suggestionDto.name = SUGGESTION_NAME_2
        suggestionDto.id = 1
        def suggestion2 = new ActivitySuggestion(suggestionDto, institution, volunteer)
        activitySuggestionRepository.save(suggestion2)
        
    }

    def "get suggestions"() {
        given: "member login"
        demoMemberLogin()
        
        when:
        def response = webClient.get()
                .uri('/institutions/' + institution.id + '/suggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ActivitySuggestionDto.class)
                .collectList()
                .block()

        then: "check response"
        response.size() == 2
        response.get(1).name == SUGGESTION_NAME_2
        response.get(1).region == SUGGESTION_REGION_1
        response.get(1).participantsNumberLimit == 1
        response.get(1).description == SUGGESTION_DESCRIPTION_1
        DateHandler.toLocalDateTime(response.get(1).startingDate).withNano(0) == IN_NINE_DAYS.withNano(0)
        DateHandler.toLocalDateTime(response.get(1).endingDate).withNano(0) == IN_TEN_DAYS.withNano(0)
        DateHandler.toLocalDateTime(response.get(1).applicationDeadline).withNano(0) == IN_EIGHT_DAYS.withNano(0)

        cleanup:
        deleteAll()
    }

    def 'institution does not exist'() {
        given: "member login"
        demoMemberLogin()
        
        when:
        def response = webClient.get()
                .uri('/institutions/' + '222' + '/suggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ActivitySuggestionDto.class)
                .collectList()
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST

        cleanup:
        deleteAll()
    }

    def 'volunteer tries to get suggestions'() {
        given: "login volunteer"
        demoVolunteerLogin()

        when:
        def response = webClient.get()
                .uri('/institutions/' + institution.id + '/suggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ActivitySuggestionDto.class)
                .collectList()
                .block()

        then: "error is thrown"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN

        cleanup:
        deleteAll()
    }
}