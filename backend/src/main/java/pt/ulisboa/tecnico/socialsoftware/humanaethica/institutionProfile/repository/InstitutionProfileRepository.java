package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile;


@Repository
@Transactional
public interface InstitutionProfileRepository extends JpaRepository<InstitutionProfile, Integer> {
    Optional<InstitutionProfile> findByInstitutionId(Integer institutionId);
}
