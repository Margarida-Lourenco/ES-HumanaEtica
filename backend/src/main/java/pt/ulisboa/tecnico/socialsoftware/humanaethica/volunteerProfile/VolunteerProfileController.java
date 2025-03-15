package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto;
import java.security.Principal;

@RestController
public class VolunteerProfileController {

  @Autowired
  private VolunteerProfileService volunteerProfileService;

  @GetMapping("/volunteer_profile/{volunteerId}")
  @PreAuthorize("permitAll()") // anyone can see the volunteer profiles, no need to be authenticated
  public VolunteerProfileDto getVolunteerProfile(@PathVariable Integer volunteerId){
      return volunteerProfileService.getVolunteerProfile(volunteerId);
  }

  @PostMapping("/volunteer_profile/{volunteerId}")
  @PreAuthorize("(hasRole('ROLE_VOLUNTEER'))")
  public VolunteerProfileDto createVolunteerProfile(Principal principal, @PathVariable Integer volunteerId, @Valid @RequestBody VolunteerProfileDto volunteerProfileDto){
      int userId = ((AuthUser) ((Authentication) principal).getPrincipal()).getUser().getId();
      return volunteerProfileService.createVolunteerProfile(userId, volunteerProfileDto);
  }
  
}
