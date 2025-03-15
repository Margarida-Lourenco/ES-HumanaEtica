package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.dto.ActivitySuggestionDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser;


@RestController
public class ActivitySuggestionController {
    @Autowired
    private ActivitySuggestionService suggestionService;

    private static final Logger logger = LoggerFactory.getLogger(ActivitySuggestionController.class);

    @PreAuthorize("hasRole('ROLE_MEMBER')")
    @GetMapping("/institutions/{institutionId}/suggestions")
    public List<ActivitySuggestionDto> getActivitySuggestions(@PathVariable Integer institutionId){
        return suggestionService.getActivitySuggestionsByInstitution(institutionId);
    }

    @PostMapping("/institutions/{institutionId}/suggestions")
    @PreAuthorize("(hasRole('ROLE_VOLUNTEER'))")
    public ActivitySuggestionDto createActivitySuggestion(Principal principal, 
    @PathVariable Integer institutionId, @Valid @RequestBody ActivitySuggestionDto activitySuggestionDto) {
        int userId = ((AuthUser) ((Authentication) principal).getPrincipal()).getUser().getId();

        return suggestionService.createActivitySuggestion(userId, institutionId, activitySuggestionDto);
    }
}
