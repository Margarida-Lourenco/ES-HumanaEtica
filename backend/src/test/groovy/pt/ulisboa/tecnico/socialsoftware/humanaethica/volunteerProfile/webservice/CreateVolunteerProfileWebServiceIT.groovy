/*package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.webservice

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

        volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)

        volunteerProfileDto = new VolunteerProfileDto(
                id: 1,
                shortBio: "short valid bio",
                numTotalAssessments: 0,
                numTotalEnrollments: 0,
                numTotalParticipations: 0,
                averageRating: 0,
        )

        def volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto)
        volunteerProfileRepository.save(volunteerProfile)
    }

    def 'volunteer creates volunteer profile'() {
        given: 
        demoVolunteerLogin()

        when:
        def response = webClient.post()
                .uri("/volunteer_profile/{volunteerId}", volunteer.id)
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()


        then: 
        response.shortBio == "short valid bio"
        response.numTotalAssessments == 0
        response.numTotalEnrollments == 0
        response.numTotalParticipations == 0
        response.averageRating == 0
        //response.volunteer.id == volunteer.id

        and:
        volunteerProfileRepository.count() == 1
        //def volunteer = volunteerProfileRepository.findAll().get(1)
        def user = userRepository.findById(1).orElse(null)
        assert user instanceof Volunteer
        user.volunteerProfile.getShortBio() == "short valid bio"
        user.volunteerProfile.getNumTotalAssessments() == 0
        user.volunteerProfile.getNumTotalEnrollments() == 0
        user.volunteerProfile.getNumTotalParticipations() == 0
        user.volunteerProfile.getAverageRating() == 0
        //user.volunteerProfile.getVolunteer() == volunteer

    }


    def 'volunteer create volunteer profile with error'() {
        given:
        demoVolunteerLogin()
        and: 'a name with blanks'
        volunteerProfileDto.shorBio = " "

        when:
        def response = webClient.post()
                .uri("/volunteer_profile/{volunteerId}", volunteer.id)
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

    
    def 'member cannot create activity suggestion'() {
        given:
        demoMemberLogin()

        when:
        def response = webClient.post()
                .uri("/volunteer_profile/{volunteerId}", volunteer.id)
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
    

    def 'admin cannot create activity suggestion'() {
        given:
        demoAdminLogin()

        when:
        def response = webClient.post()
                .uri("/volunteer_profile/{volunteerId}", volunteer.id)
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
*/