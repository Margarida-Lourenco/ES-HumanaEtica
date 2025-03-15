package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.webservice

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain.VolunteerProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Member

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GetVolunteerProfileWebServiceIT extends SpockTest{ 
    @LocalServerPort
    private int port

    @Autowired
    TestRestTemplate restTemplate

    def volunteer

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        given:
        volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        userRepository.save(volunteer)

        def volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.shortBio = "short personal bio"
        volunteerProfileDto.numTotalEnrollments = 0
        volunteerProfileDto.numTotalParticipations = 0
        volunteerProfileDto.numTotalAssessments = 0
        volunteerProfileDto.averageRating = 0

        and: "a profile"
        def profile1 = new VolunteerProfile(volunteer, volunteerProfileDto)
        volunteerProfileRepository.save(profile1)

    }

    def "member gets volunteer profile"() {
        given: "member login"
        demoMemberLogin()
        
        when:
        def response = webClient.get()
                .uri("/volunteer_profile/${volunteer.id}")
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "check response"
        response.shortBio == "short personal bio"
        response.numTotalParticipations == 0
        response.numTotalEnrollments == 0
        response.numTotalAssessments == 0
        response.averageRating == 0

        cleanup:
        deleteAll()
    }

    def 'volunteer gets volunteer profile'() {
        given: "login volunteer"
        demoVolunteerLogin()

        when:
        def response = webClient.get()
                .uri("/volunteer_profile/${volunteer.id}")
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "check response"
        response.shortBio == "short personal bio"
        response.numTotalParticipations == 0
        response.numTotalEnrollments == 0
        response.numTotalAssessments == 0
        response.averageRating == 0

        cleanup:
        deleteAll()
    }

    def "not authenticated user gets volunteer profile"() {
        when: "requesting volunteer profile as unauthenticated user"

        def response = restTemplate.exchange(
               "/volunteer_profile/${volunteer.id}",
                HttpMethod.GET, 
                null,
                VolunteerProfileDto.class)

        then: "access is allowed - returns 200 OK"
        response.statusCode == HttpStatus.OK

        and: "response includes correct volunteer profile data"
        def responseData = response.body
        responseData.shortBio == "short personal bio"
        responseData.numTotalParticipations == 0
        responseData.numTotalEnrollments == 0
        responseData.numTotalAssessments == 0
        responseData.averageRating == 0

        cleanup:
        deleteAll()
    }

}


