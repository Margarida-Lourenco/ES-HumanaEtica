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
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.dto.InstitutionProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.repository.InstitutionProfileRepository;

@Service
public class InstitutionProfileService {
    @Autowired
    private InstitutionProfileRepository institutionProfileRepository;
    
    @Autowired
    private InstitutionRepository institutionRepository;

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public InstitutionProfileDto createInstitutionProfile(Integer institutionId, InstitutionProfileDto institutionProfileDto) {
        if(institutionId == null) throw new HEException(ErrorMessage.INSTITUTION_NOT_FOUND);
        
        Institution institution = (Institution) institutionRepository.findById(institutionId)
                .orElseThrow(() -> new HEException(ErrorMessage.INSTITUTION_NOT_FOUND));

        if (institution.getProfile() != null) throw new HEException(ErrorMessage.INSTITUTION_HAS_PROFILE);

        InstitutionProfile profile = new InstitutionProfile(institution, institutionProfileDto);
        institutionProfileRepository.save(profile);

        return new InstitutionProfileDto(profile);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public InstitutionProfileDto getInstitutionProfile(Integer institutionId) {
        if (institutionId == null) throw new HEException(ErrorMessage.INSTITUTION_NOT_FOUND);

        InstitutionProfile profile = institutionProfileRepository.findByInstitutionId(institutionId)
            .orElseThrow(() -> new HEException(ErrorMessage.INSTITUTION_PROFILE_NOT_FOUND));

        return new InstitutionProfileDto(profile);

    }
}
