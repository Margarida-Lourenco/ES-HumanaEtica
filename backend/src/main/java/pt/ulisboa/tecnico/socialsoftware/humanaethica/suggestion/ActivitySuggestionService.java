package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.domain.ActivitySuggestion;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.dto.ActivitySuggestionDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.repository.ActivitySuggestionRepository;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.INSTITUTION_NOT_FOUND;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.USER_NOT_FOUND;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.ACCESS_DENIED;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.repository.InstitutionRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser; 
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Member;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage;



@Service
public class ActivitySuggestionService {
    @Autowired
    ActivitySuggestionRepository suggestionRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    InstitutionRepository institutionRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<ActivitySuggestionDto> getActivitySuggestionsByInstitution(Integer institutionId){
        /*Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        int userId = ((AuthUser) authentication.getPrincipal()).getUser().getId();
        String username = ((AuthUser) authentication.getPrincipal()).getUsername();

        Member member = (Member) userRepository.findById(userId)
            .orElseThrow(() -> new HEException(USER_NOT_FOUND, username));

        if (!member.getInstitution().getId().equals(institutionId)) {
            throw new HEException(ErrorMessage.ACCESS_DENIED);
        }*/

        // verify if institution exists
        if(institutionId == null) throw new HEException(INSTITUTION_NOT_FOUND);
        institutionRepository.findById(institutionId).
                orElseThrow(() -> new HEException(INSTITUTION_NOT_FOUND, institutionId));

        return suggestionRepository.findAll().stream()
                .filter(activity -> activity.getInstitution().getId().equals(institutionId))
                .map(activity-> new ActivitySuggestionDto(activity))
                .sorted(Comparator.comparing(ActivitySuggestionDto::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ActivitySuggestionDto createActivitySuggestion(Integer userId, Integer institutionId, 
    ActivitySuggestionDto activitySuggestionDto){
        if (userId == null) throw new HEException(USER_NOT_FOUND);

        Volunteer volunteer = (Volunteer) userRepository.findById(userId).orElseThrow(() -> new HEException(USER_NOT_FOUND, userId));
        if(institutionId == null) throw new HEException(INSTITUTION_NOT_FOUND);
        Institution institution = (Institution) institutionRepository.findById(institutionId).orElseThrow(() -> new HEException(INSTITUTION_NOT_FOUND, institutionId));
        
        ActivitySuggestion activitySuggestion = new ActivitySuggestion(activitySuggestionDto, institution, volunteer);
        suggestionRepository.save(activitySuggestion);
        
        return new ActivitySuggestionDto(activitySuggestion);
    }

}