package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.InstitutionProfileService;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User;

@RestController
public class InstitutionProfileController {

    @Autowired
    private InstitutionProfileService institutionProfileService;

    /* 
    @PostMapping("/institutions/{institutionId}/profile")
    @PreAuthorize("hasRole('ROLE_MEMBER')") */
    // TODO: createInstitutionProfile

    @GetMapping("/institutions/{institutionId}/profile")
    public InstitutionProfileDto getInstitutionProfile(@PathVariable Integer institutionId) {
        InstitutionProfile profile = institutionProfileService.getInstitutionProfile(institutionId);
        return new InstitutionProfileDto(profile);
    }
}
