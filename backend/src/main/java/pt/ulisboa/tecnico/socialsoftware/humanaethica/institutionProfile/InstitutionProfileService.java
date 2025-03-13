package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.repository.InstitutionRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.repository.InstitutionProfileRepository;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User;

@Service
public class InstitutionProfileService {
    @Autowired
    private InstitutionProfileRepository institutionProfileRepository;
    
    @Autowired
    private InstitutionRepository institutionRepository;
    
    public InstitutionProfileService() {
    }
    
    // TODO createInstitutionProfile

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public InstitutionProfile getInstitutionProfile(Integer institutionId) {
        Institution institution = institutionRepository.findById(institutionId)
            .orElseThrow(() -> new HEException(ErrorMessage.INSTITUTION_NOT_FOUND));
            
        return institutionProfileRepository.findByInstitution(institution)
            .orElseThrow(() -> new HEException(ErrorMessage.INSTITUTION_PROFILE_NOT_FOUND));
    }
}
