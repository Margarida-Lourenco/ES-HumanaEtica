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
        volunteerProfileDto.shortBio = "short personal bio"
        volunteerProfileDto.numTotalEnrollments = 1
        volunteerProfileDto.numTotalParticipations = 2
        volunteerProfileDto.numTotalAssessments = 1
        volunteerProfileDto.averageRating = 4.5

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
        volunteerProfile.getShortBio() == "short personal bio"
        volunteerProfile.getNumTotalEnrollments() == 1
        volunteerProfile.getNumTotalParticipations() == 2
        volunteerProfile.getNumTotalAssessments() == 1
        volunteerProfile.getAverageRating() == 4.5
        volunteerProfile.getVolunteer() == volunteer
        volunteerProfile.getParticipations().size() == 2


    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}