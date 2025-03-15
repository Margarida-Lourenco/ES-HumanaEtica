package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.beans.factory.annotation.Autowired
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.repository.InstitutionRepository
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.repository.ActivityRepository
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.ParticipationRepository

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GetInstitutionProfileWebServiceIT extends SpockTest {
    @Autowired
    InstitutionRepository institutionRepository
    
    @Autowired
    TestRestTemplate restTemplate
    
    @Autowired
    ParticipationRepository participationRepository
    
    @Autowired
    ActivityRepository activityRepository

    def institution

    def setup() {
        given: "create an institution"
        institution = new Institution("Test Institution", "test@institution.org", "123456789")
        institutionRepository.save(institution)
    }

    def cleanup() {
        participationRepository.deleteAll()
        activityRepository.deleteAll()
        institutionRepository.deleteAll()
    }

    def "get institution profile without authentication"() {
        given: "an institution with a profile"
        createOrUpdateInstitutionProfile(institution, "New detailed description")

        when: "requesting institution profile as unauthenticated user"
        def response = restTemplate.exchange(
                "/institutions/" + institution.getId() + "/profile",
                HttpMethod.GET, 
                null,
                InstitutionProfileDto.class)

        then: "access is allowed - returns 200 OK"
        response.statusCode == HttpStatus.OK
        
        and: "profile data is correctly returned"
        def responseData = response.body
        responseData.shortDescription == "New detailed description"
        responseData.numMembers == 1
    }

    def "get institution profile with invalid id"() {
        when: "requesting profile for non-existent institution"
        def response = restTemplate.exchange(
                "/institutions/99999/profile",
                HttpMethod.GET, 
                null,
                String.class)

        then: "server responds with 400 Bad Request"
        response.statusCode == HttpStatus.BAD_REQUEST
        
        and: "response contains expected error message"
        response.body.contains("Institution profile not found")
    }

    def "get institution profile returns correct institution data"() {
        given: "an institution with specific data and a profile"
        institution.setName("Updated Institution Name")
        institution.setEmail("updated@institution.org")
        institution.setNIF("987654321")
        institutionRepository.save(institution)
        createOrUpdateInstitutionProfile(institution, "Institution profile description")

        when: "requesting institution profile"
        def response = restTemplate.exchange(
                "/institutions/" + institution.getId() + "/profile",
                HttpMethod.GET, 
                null,
                InstitutionProfileDto.class)

        then: "request succeeds with 200 OK"
        response.statusCode == HttpStatus.OK
        
        and: "response includes correct institution data"
        def responseData = response.body
        responseData.institutionName == "Updated Institution Name"
        responseData.institutionId == institution.getId()
        responseData.shortDescription == "Institution profile description"
    }

    def createOrUpdateInstitutionProfile(Institution institution, String description) {
        InstitutionProfile profile = institution.getProfile()
        if (profile == null) {
            InstitutionProfileDto profileDto = new InstitutionProfileDto()
            profileDto.setShortDescription(description)
            profileDto.setNumMembers(1) 
            profileDto.setNumActivities(0)
            profileDto.setNumAssessments(0)
            profileDto.setNumVolunteers(0)
            profileDto.setAverageRating(0.0)
            
            profile = new InstitutionProfile(institution, profileDto)
        } else {
            profile.setShortDescription(description)
        }
        institutionRepository.save(institution)
        return profile
    }
}
