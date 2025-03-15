package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile;

import java.security.Principal;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser;

@RestController
public class InstitutionProfileController {

    @Autowired
    private InstitutionProfileService institutionProfileService;

    @PostMapping("/institutions/{institutionId}/profile")
    @PreAuthorize("hasRole('ROLE_MEMBER')")
    public InstitutionProfileDto createInstitutionProfile(Principal principal,
    @PathVariable Integer institutionId, @Valid @RequestBody InstitutionProfileDto institutionProfileDto) {

        return institutionProfileService.createInstitutionProfile(institutionId, institutionProfileDto);
    }

    @GetMapping("/institutions/{institutionId}/profile")
    @PreAuthorize("permitAll()") //any user can obtain an institution's profile
    public InstitutionProfileDto getInstitutionProfile(@PathVariable Integer institutionId) {
        return institutionProfileService.getInstitutionProfile(institutionId);
    }
}
