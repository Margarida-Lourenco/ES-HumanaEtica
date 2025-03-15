package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.UserDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto
import spock.lang.Unroll

@DataJpaTest
class CreateVolunteerProfileServiceMethodTest extends SpockTest{
    public static final String EXIST = 'exist'
    public static final String NO_EXIST = 'noExist'
    def volunteer
    def volunteerProfileDto

    def setup() {
        given:
        deleteAll()
        volunteer = authUserService.loginDemoVolunteerAuth().getUser()
        volunteer = userRepository.findById(volunteer.id).orElse(null)
        assert volunteer instanceof Volunteer
        volunteerProfileDto = new VolunteerProfileDto()
    }
    

    def "create volunteer profile"(){
        given:
        volunteerProfileDto.volunteer = new UserDto(volunteer)
        volunteerProfileDto.shortBio = "short personal bio"
        volunteerProfileDto.numTotalEnrollments = 0
        volunteerProfileDto.numTotalParticipations = 0
        volunteerProfileDto.numTotalAssessments = 0
        volunteerProfileDto.averageRating = 0

        when:
        def result = volunteerProfileService.createVolunteerProfile(volunteer.id, volunteerProfileDto)

        then:
        result instanceof VolunteerProfileDto
        result.volunteer.id == volunteer.id
        result.shortBio == "short personal bio"
        result.numTotalEnrollments == 0
        result.numTotalParticipations == 0
        result.numTotalAssessments == 0
        result.averageRating == 0
    }

    @Unroll
    def 'invalid arguments: userId=#userId | volunteerProfileDtoArg=#volunteerProfileDtoArg'() {

        when:
        volunteerProfileService.createVolunteerProfile(getUserId(userId), getVolunteerProfileDto(volunteerProfileDto))

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        userId            || volunteerProfileDtoArg || errorMessage
        null              || null                   || ErrorMessage.USER_NOT_FOUND
        222               || EXIST                  || ErrorMessage.USER_NOT_FOUND
        EXIST             || null                   || ErrorMessage.VOLUNTEER_PROFILE_DTO_INVALID
        null              || EXIST                  || ErrorMessage.USER_NOT_FOUND

    }

    def getUserId(userId) {
        if (userId == EXIST)
            return volunteer.id
        else
            return null
    }

    def getVolunteerProfileDto(volunteerProfileDto) {
        if (volunteerProfileDto == EXIST) {
            return volunteerProfileDto
        }
        return null
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {
    }
}