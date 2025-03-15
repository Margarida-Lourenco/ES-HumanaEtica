package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import spock.lang.Unroll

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

    @Unroll
    def "create volunteer profile and violate invariants: shortBio=#shortBio | enrollments=#numTotalEnrollments | participations=#numTotalParticipations | assessments=#numTotalAssessments | rating=#averageRating"() {
        given:
        def volunteer = Mock(Volunteer)

        and:
        def volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.setShortBio(shortBio)
        volunteerProfileDto.setNumTotalEnrollments(numTotalEnrollments)
        volunteerProfileDto.setNumTotalParticipations(numTotalParticipations)
        volunteerProfileDto.setNumTotalAssessments(numTotalAssessments)
        volunteerProfileDto.setAverageRating(averageRating)

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        shortBio         | numTotalEnrollments | numTotalParticipations | numTotalAssessments | averageRating || errorMessage
        null             | 1                   | 2                      | 1                   | 4.5           || ErrorMessage.VOLUNTEER_PROFILE_SHORT_BIO_INVALID
        " "              | 1                   | 2                      | 1                   | 4.5           || ErrorMessage.VOLUNTEER_PROFILE_SHORT_BIO_INVALID
        "Valid short Bio"| null                | 2                      | 1                   | 4.5           || ErrorMessage.VOLUNTEER_PROFILE_NUM_TOTAL_ENROLLMENTS_INVALID
        "Valid short Bio"| 1                   | null                   | 1                   | 4.5           || ErrorMessage.VOLUNTEER_PROFILE_NUM_TOTAL_PARTICIPATIONS_INVALID
        "Valid short Bio"| 1                   | 2                      | null                | 4.5           || ErrorMessage.VOLUNTEER_PROFILE_NUM_TOTAL_ASSESSMENTS_INVALID
        "Valid short Bio"| 1                   | 2                      | 1                   | null          || ErrorMessage.VOLUNTEER_PROFILE_AVERAGE_RATING_INVALID
    }

    @Unroll
    def "create volunteer profile that violates description length invariant"() {
        given:
        def volunteer = Mock(Volunteer)

        and:
        def volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.setShortBio(shortBio)
        volunteerProfileDto.setNumTotalEnrollments(1)
        volunteerProfileDto.setNumTotalParticipations(2)
        volunteerProfileDto.setNumTotalAssessments(1)
        volunteerProfileDto.setAverageRating(4.5)

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.VOLUNTEER_PROFILE_SHORT_BIO_LENGTH_INVALID

        where:
        shortBio      || errorMessage
        "TooShort"    || ErrorMessage.VOLUNTEER_PROFILE_SHORT_BIO_LENGTH_INVALID  
        "aabbccdde"   || ErrorMessage.VOLUNTEER_PROFILE_SHORT_BIO_LENGTH_INVALID  
    }

    @Unroll
    def "create volunteer profile and participations are not rated"() {
        given:
        def volunteer = Mock(Volunteer)

        def participation1 = Mock(Participation) {
            getId() >> 1
            getMemberRating() >> memberRating
            getVolunteerRating() >> volunteerRating
        }
        def participation2 = Mock(Participation) {
            getId() >> 2
            getMemberRating() >> memberRating
            getVolunteerRating() >> volunteerRating
        }
        def participation3 = Mock(Participation) {
            getId() >> 3
            getMemberRating() >> memberRating
            getVolunteerRating() >> volunteerRating
        }

        def participations = [participation1, participation2, participation3]
        volunteer.getParticipations() >> participations

        def selectedParticipationDtos = selectedIds.collect { id ->
            def participationDto = new ParticipationDto()
            participationDto.setId(id)
            return participationDto
        }

        volunteerProfileDto.participations = selectedParticipationDtos

        when: 
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.VOLUNTEER_PROFILE_SELECTED_PARTICIPATION_NOT_EVALUATED

        where:
        memberRating | volunteerRating | selectedIds
        null         | 5               | [1, 2]
        4            | null            | [1]
        null         | null            | [1, 2, 3]
    }

    @Unroll
    def "create volunteer profile that violates selected participations invariation"() {
        given:
        volunteerProfileDto.numTotalParticipations = totalParticipations
        volunteerProfileDto.numTotalAssessments = totalAssessments

        def selectedParticipationDtos = selectedIds.collect { id ->
            def participationDto = Mock(ParticipationDto)
            participationDto.getId() >> id
            return participationDto
        }

        volunteerProfileDto.participations = selectedParticipationDtos

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.VOLUNTEER_PROFILE_INVALID_SELECTED_PARTICIPATIONS

        where:
        totalParticipations | totalAssessments | selectedIds
        6                   | 3                | [1, 2]      // min(3, 3) = 3 -> FAILS
        4                   | 2                | [1]         // min(2, 2) = 2 -> FAILS
        8                   | 5                | [1, 2, 3]   // min(4, 5) = 4 -> FAILS
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}