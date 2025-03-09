package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile;


import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteerProfile.dto.VolunteerProfileDto;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/volunteerProfiles")

public class VolunteerProfileController {

  private VolunteerProfileService volunteerProfileService;

  @GetMapping()
    public List<VolunteerProfileDto> getVolunteerProfiles(Principal principal) {
        return volunteerProfileService.getVolunteerProfiles();
    }

  @PostMapping()
    @PreAuthorize("(hasRole('ROLE_VOLUNTEER'))")
    public VolunteerProfileDto registerVolunteerProfile(Principal principal, @Valid @RequestBody VolunteerProfileDto volunteerProfileDto){
        int userId = ((AuthUser) ((Authentication) principal).getPrincipal()).getUser().getId();
        return volunteerProfileService.registerVolunteerProfile(userId, volunteerProfileDto);  
    }
  
    @PutMapping("/{volunteerProfileId}")
    @PreAuthorize("hasRole('ROLE_VOLUNTEER')")
    public VolunteerProfileDto updateVolunteerProfile(@PathVariable int volunteerProfileId, @Valid @RequestBody VolunteerProfileDto volunteerProfileDto){
        return volunteerProfileService.updateVolunteerProfile(volunteerProfileId, volunteerProfileDto); 
    }

    // erase a volunteer profile
    @DeleteMapping("/{volunteerProfileId}")
    @PreAuthorize("hasRole('ROLE_VOLUNTEER')")
    public void deleteVolunteerProfile(@PathVariable int volunteerProfileId){
        volunteerProfileService.deleteVolunteerProfile(volunteerProfileId);  
    }
}
