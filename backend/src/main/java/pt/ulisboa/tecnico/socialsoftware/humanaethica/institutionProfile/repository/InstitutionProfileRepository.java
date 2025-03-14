package pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Query;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institutionProfile.domain.InstitutionProfile;

import java.util.Optional;

@Repository
@Transactional
public interface InstitutionProfileRepository extends JpaRepository<InstitutionProfile, Integer> {

    @Query("SELECT ip FROM InstitutionProfile ip WHERE ip.institution.id = :institutionId")
    InstitutionProfile getInstitutionProfileById(Integer institutionId);
}
