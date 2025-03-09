package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain.VolunteerProfile;

import java.util.List;

@Repository
@Transactional
public interface VolunteerProfileRepository extends JpaRepository<VolunteerProfile, Integer> {

    @Query("SELECT vp FROM VolunteerProfile vp WHERE vp.volunteer.id = :volunteerId") 
    VolunteerProfile getVolunteerProfileByVolunteerId(Integer volunteerId); 

    /* @Query("SELECT vp FROM VolunteerProfile vp WHERE vp.participation.id = :participationId")
    List<VolunteerProfile> getVolunteerProfileByParticipationId(Integer participationId); */

}
