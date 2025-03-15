package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.dto.AssessmentDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Member

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreateInstitutionProfileWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    def institution
    def otherInstitution
    def institutionProfileDto

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        institution = createInstitution(INSTITUTION_1_NAME, INSTITUTION_1_EMAIL, INSTITUTION_1_NIF)
        otherInstitution = createInstitution("Institution 2", "other@mail.com", "111111111")
        def validDto = createInstitutionProfileDto(1, otherInstitution.getId(), "Institution 2",
                INSTITUTION_PROFILE_DESCRIPTION_1, 0, 0, 0, 0, 0.0, null)

        saveInstitutionProfile(otherInstitution, validDto)

        institutionProfileDto = createInstitutionProfileDto(2, institution.getId(), INSTITUTION_1_NAME,
                INSTITUTION_PROFILE_DESCRIPTION_1, 10, 5, 0, 20, 4.5, null)

    }

    def "member creates profile" () {
        given: "member login"
        demoMemberLogin()

        when:
        def response = webClient.post()
                .uri('/institutions/' + institution.getId() + '/profile')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(institutionProfileDto)
                .retrieve()
                .bodyToMono(InstitutionProfileDto.class)
                .block()

        then: "check response data"
        response != null
        response.shortDescription == INSTITUTION_PROFILE_DESCRIPTION_1
        response.numMembers == 10
        response.numActivities == 5
        response.numAssessments == 2
        response.numVolunteers == 20
        response.averageRating == 4.5
        response.getSelectedAssessments().size() == 1

        and: 'check database data'
        institutionProfileRepository.count() == 2
        def profile = institutionProfileRepository.findAll().get(0)
        profile.getShortDescription() == response.shortDescription
        profile.getNumMembers() == response.numMembers
        profile.getNumActivities() == response.numActivities
        profile.getNumAssessments() == response.numAssessments
        profile.getNumVolunteers() == response.numVolunteers
        profile.getAverageRating() == response.averageRating

    }

    def "member creates profile for institution with profile" () {
        given: "member login"
        demoMemberLogin()

        when:
        def response = webClient.post()
                .uri('/institutions/' + otherInstitution.getId() + '/profile')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(institutionProfileDto)
                .retrieve()
                .bodyToMono(InstitutionProfileDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST
        institutionProfileRepository.count() == 2
    }

    def "volunteer cannot create profile" () {
        given: "volunteer login"
        demoVolunteerLogin()

        when:
        def response = webClient.post()
                .uri('/institutions/' + institution.getId() + '/profile')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(institutionProfileDto)
                .retrieve()
                .bodyToMono(InstitutionProfileDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        institutionProfileRepository.count() == 2
    }

    def "admin cannot create profile" () {
        given: "admin login"
        demoAdminLogin()

        when:
        def response = webClient.post()
                .uri('/institutions/' + institution.getId() + '/profile')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(institutionProfileDto)
                .retrieve()
                .bodyToMono(InstitutionProfileDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        institutionProfileRepository.count() == 2
    }
}