package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain.VolunteerProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreateVolunteerProfileWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    def volunteerProfileDto
    def volunteer

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        given:
        volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        userRepository.save(volunteer)

        volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.shortBio = "short personal bio"
        volunteerProfileDto.numTotalEnrollments = 0
        volunteerProfileDto.numTotalParticipations = 0
        volunteerProfileDto.numTotalAssessments = 0
        volunteerProfileDto.averageRating = 0

        and: "a profile"
        def profile1 = new VolunteerProfile(volunteer, volunteerProfileDto)
        volunteerProfileRepository.save(profile1)
    }

    def 'volunteer creates volunteer profile'() {
        given: 
        demoVolunteerLogin()

        when:
        def response = webClient.post()
                .uri("/volunteer_profile/${volunteer.id}")
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()


        then: 
        response.shortBio == "short personal bio"
        response.numTotalAssessments == 0
        response.numTotalEnrollments == 0
        response.numTotalParticipations == 0
        response.averageRating == 0

        and:
        volunteerProfileRepository.count() == 2
        def volunteerProfile = volunteerProfileRepository.findAll().get(1)
        volunteerProfile.getShortBio() == "short personal bio"
        volunteerProfile.getNumTotalEnrollments() == 0
        volunteerProfile.getNumTotalParticipations() == 0
        volunteerProfile.getNumTotalAssessments() == 0
        volunteerProfile.getAverageRating() == 0

        cleanup:
        deleteAll()

    }


    def 'volunteer create volunteer profile with error'() {
        given:
        demoVolunteerLogin()
        and: 'a bio with blanks'
        volunteerProfileDto.shortBio = " "

        when:
        def response = webClient.post()
                .uri("/volunteer_profile/${volunteer.id}")
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST
        volunteerProfileRepository.count() == 1

        cleanup:
        deleteAll()
    }

    
    def 'member cannot create volunteer profile'() {
        given:
        demoMemberLogin()

        when:
        def response = webClient.post()
                .uri("/volunteer_profile/${volunteer.id}")
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        volunteerProfileRepository.count() == 1

        cleanup:
        deleteAll()
    }
    

    def 'admin cannot create volunteer profile'() {
        given:
        demoAdminLogin()

        when:
        def response = webClient.post()
                .uri("/volunteer_profile/${volunteer.id}")
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        volunteerProfileRepository.count() == 1
        
        cleanup:
        deleteAll()
    }

}