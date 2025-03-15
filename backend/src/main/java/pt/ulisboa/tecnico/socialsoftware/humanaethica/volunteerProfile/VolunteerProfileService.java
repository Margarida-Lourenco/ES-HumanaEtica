package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain.VolunteerProfile;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.repository.VolunteerProfileRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.repository.UserRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;

import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.*;


@Service
public class VolunteerProfileService {
  @Autowired
  VolunteerProfileRepository volunteerProfileRepository;
  @Autowired
  UserRepository userRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public VolunteerProfileDto getVolunteerProfile(Integer userId) {
        // verify if user exists
        if (userId == null) throw new HEException(USER_NOT_FOUND);

        Volunteer volunteer = (Volunteer) userRepository.findById(userId).orElseThrow(() -> new HEException(USER_NOT_FOUND));
        VolunteerProfile volunteerProfile = volunteerProfileRepository.getVolunteerProfileByVolunteerId(userId);

        if (volunteerProfile == null) throw new HEException(VOLUNTEER_PROFILE_NOT_FOUND);

        return new VolunteerProfileDto(volunteerProfile);
    }

    public VolunteerProfileDto createVolunteerProfile(Integer userId, VolunteerProfileDto volunteerProfileDto){
        if (userId == null) throw new HEException(USER_NOT_FOUND);
        if (volunteerProfileDto == null) throw new HEException(VOLUNTEER_PROFILE_DTO_INVALID);
        Volunteer volunteer = (Volunteer) userRepository.findById(userId).orElseThrow(() -> new HEException(USER_NOT_FOUND));

        VolunteerProfile volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto);
        volunteerProfileRepository.save(volunteerProfile);

        return new VolunteerProfileDto(volunteerProfile);
    }
}
