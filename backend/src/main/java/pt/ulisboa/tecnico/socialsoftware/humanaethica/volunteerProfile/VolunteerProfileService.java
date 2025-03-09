package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.domain.VolunteerProfile;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.repository.VolunteerProfileRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.repository.UserRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.ParticipationRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;

import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class VolunteerProfileService {
  @Autowired
  VolunteerProfileRepository volunteerProfileRepository;
  @Autowired
  UserRepository userRepository;
  @Autowired
  ParticipationRepository participationRepository;

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public List<VolunteerProfileDto> getVolunteerProfiles() {
        return volunteerProfileRepository.findAll().stream()
                .map(volunteerProfile-> new VolunteerProfileDto(volunteerProfile))
                .sorted(Comparator.comparing(VolunteerProfileDto::getId))   // sort by id
                .toList();
    }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public VolunteerProfileDto registerVolunteerProfile(Integer userId, VolunteerProfileDto volunteerProfileDto) {
        if (userId == null) throw new HEException(USER_NOT_FOUND);
        Volunteer volunteer = (Volunteer) userRepository.findById(userId).orElseThrow(() -> new HEException(USER_NOT_FOUND, userId));

        List<Participation> participations = getParticipations(volunteerProfileDto);

        VolunteerProfile volunteerProfile = new VolunteerProfile(volunteerProfileDto, volunteer, participations);

        volunteerProfileRepository.save(volunteerProfile);

        return new VolunteerProfileDto(volunteerProfile);
    }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public VolunteerProfileDto updateVolunteerProfile(Integer volunteerProfileId, VolunteerProfileDto volunteerProfileDto) {
        if (volunteerProfileId == null) throw new HEException(VOLUNTEER_PROFILE_NOT_FOUND);
        VolunteerProfile volunteerProfile = volunteerProfileRepository.findById(volunteerProfileId)
                .orElseThrow(() -> new HEException(VOLUNTEER_PROFILE_NOT_FOUND, volunteerProfileId));
        
        List<Participation> participations = getParticipations(volunteerProfileDto);

        volunteerProfile.update(volunteerProfileDto, participations);
        
        return new VolunteerProfileDto(volunteerProfile);
    }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public VolunteerProfileDto deleteVolunteerProfile(Integer volunteerProfileId) {
        VolunteerProfile volunteerProfile = volunteerProfileRepository.findById(volunteerProfileId)
                .orElseThrow(() -> new HEException(VOLUNTEER_PROFILE_NOT_FOUND, volunteerProfileId));
        volunteerProfileRepository.delete(volunteerProfile);
        return new VolunteerProfileDto(volunteerProfile);
    }

    private List<Participation> getParticipations(VolunteerProfileDto volunteerProfileDto) {
        List<Participation> participations = new ArrayList<>();
        volunteerProfileDto.getParticipations().forEach(participationDto -> {
            if (participationDto.getId() == null)
                throw new HEException(PARTICIPATION_NOT_FOUND);

            Participation participation = participationRepository.findById(participationDto.getId())
                .orElseThrow(() -> new HEException(PARTICIPATION_NOT_FOUND));
            participations.add(participation);
        });
        return participations;
    }
}
