package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain.VolunteerProfile;

@Repository
@Transactional
public interface VolunteerProfileRepository extends JpaRepository<VolunteerProfile, Integer> {

    @Query("SELECT vp FROM VolunteerProfile vp WHERE vp.volunteer.id = :volunteerId") 
    VolunteerProfile getVolunteerProfileByVolunteerId(Integer volunteerId); 

}
