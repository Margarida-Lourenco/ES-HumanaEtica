package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.VolunteerProfileService
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain.VolunteerProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto

@DataJpaTest
class GetVolunteerProfileMethodTest extends SpockTest{
  def volunteer

  def setup(){
    deleteAll()

    given:
    def volunteerProfileDto = new VolunteerProfileDto()
    def volunteerProfile

    volunteer = authUserService.loginDemoVolunteerAuth().getUser()
    volunteer = userRepository.findById(volunteer.id).orElse(null)
    assert volunteer instanceof Volunteer

    volunteerProfileDto.shortBio = "short personal bio"
    volunteerProfileDto.numTotalEnrollments = 0
    volunteerProfileDto.numTotalParticipations = 0
    volunteerProfileDto.numTotalAssessments = 0
    volunteerProfileDto.averageRating = 0
    volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto)
  }

  def "getVolunteerProfile: success"() {
    when:
    def result = volunteerProfileService.getVolunteerProfile(volunteer.getId())

    then:
    result != null
    // check if the volunteer profile is the same as the one created in the setup
    result.getShortBio() == "short personal bio"
    result.getNumTotalEnrollments() == 0
    result.getNumTotalParticipations() == 0
    result.getNumTotalAssessments() == 0
    result.getAverageRating() == 0
    result.getVolunteer().id == volunteer.id

    cleanup:
    deleteAll()
  }

  def "userId does not exist or is null: userId=#userId"() {
    when:
    volunteerProfileService.getVolunteerProfile(userId)

    then:
    def error = thrown(HEException)
    error.getErrorMessage() == ErrorMessage.USER_NOT_FOUND

    where:
    userId << [null, 222]
  }

  @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {
  }
}