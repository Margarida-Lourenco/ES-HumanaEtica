package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer

@DataJpaTest
class CreateVolunteerProfileMethodTest extends SpockTest {
    def volunteer = Mock(Volunteer)
    def volunteerProfileDto = new VolunteerProfileDto()

    def setup() {
        given:
        volunteerProfileDto.shortBio = VOLUNTEER_PROFILE_SHORT_BIO_1
        volunteerProfileDto.numTotalEnrollments = VOLUNTEER_PROFILE_NUM_TOTAL_ENROLLMENTS_1
        volunteerProfileDto.numTotalParticipations = VOLUNTEER_PROFILE_NUM_TOTAL_PARTICIPATIONS_1
        volunteerProfileDto.numTotalAssessments = VOLUNTEER_PROFILE_NUM_TOTAL_ASSESSMENTS_1
        volunteerProfileDto.averageRating = VOLUNTEER_PROFILE_AVERAGE_RATING_1

        // Participations for a volunteer
        def participation1 = Mock(Participation) {
            getId() >> 1
            getMemberRating() >> 4
            getVolunteerRating() >> 5
        }
        def participation2 = Mock(Participation) {
            getId() >> 2
            getMemberRating() >> 3
            getVolunteerRating() >> 4
        }
        def participation3 = Mock(Participation) {
            getId() >> 3
            getMemberRating() >> 2
            getVolunteerRating() >> 3
        }

        def participations = [participation1, participation2, participation3]

        volunteer.getParticipations() >> participations

        // Create ParticipationDto
        def participationDto1 = Mock(ParticipationDto) {
            getId() >> 1
            getMemberRating() >> 4
            getVolunteerRating() >> 5
        }
        def participationDto2 = Mock(ParticipationDto) {
            getId() >> 2
            getMemberRating() >> 3
            getVolunteerRating() >> 4
        }

        volunteerProfileDto.participations = [participationDto1, participationDto2]
    }

    def "create VolunteerProfile with volunteer and participations"() {
        when:
        def volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        volunteerProfile.getShortBio() == VOLUNTEER_PROFILE_SHORT_BIO_1
        volunteerProfile.getNumTotalEnrollments() == VOLUNTEER_PROFILE_NUM_TOTAL_ENROLLMENTS_1
        volunteerProfile.getNumTotalParticipations() == VOLUNTEER_PROFILE_NUM_TOTAL_PARTICIPATIONS_1
        volunteerProfile.getNumTotalAssessments() == VOLUNTEER_PROFILE_NUM_TOTAL_ASSESSMENTS_1
        volunteerProfile.getAverageRating() == VOLUNTEER_PROFILE_AVERAGE_RATING_1
        volunteerProfile.getVolunteer() == volunteer
        volunteerProfile.getParticipations().size() == 2

    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}