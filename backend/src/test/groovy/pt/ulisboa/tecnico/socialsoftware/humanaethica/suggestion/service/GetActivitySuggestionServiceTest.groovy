package pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.suggestion.domain.ActivitySuggestion
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Member
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthNormalUser

import spock.lang.Unroll

@DataJpaTest
class GetActivitySuggestionServiceTest extends SpockTest {

    public static final String EXIST = "exist"
    public static final String NO_EXIST = "noExist"
    def institution
    def member

    def setup() {
       // Autentica um usuário de teste (simulando o login)
        def user = authUserService.loginDemoMemberAuth().getUser() // ou como você queira obter o usuário
        
        // Cria um AuthenticationToken com o nome de usuário e senha (a senha pode ser qualquer coisa)
        def authentication = new UsernamePasswordAuthenticationToken(user.getUsername(), "anyPassword", user.getAuthorities())

        // Define o Authentication no SecurityContext
        SecurityContextHolder.getContext().setAuthentication(authentication)

        institution = institutionService.getDemoInstitution()
        
        /*// Criamos o utilizador (Volunteer)
        user = new Volunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, User.State.APPROVED)

        // Criamos um AuthNormalUser corretamente
        authUser = new AuthNormalUser(user, USER_1_USERNAME, USER_1_EMAIL)

        // Associamos o AuthUser ao utilizador
        user.setAuthUser(authUser)

        // Salvamos no repositório
        userRepository.save(user)*/


        // Criar sugestões de atividade para testar
        createActivitySuggestionDto(1, SUGGESTION_NAME_1, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1, IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS)
        createActivitySuggestionDto(2, SUGGESTION_NAME_2, SUGGESTION_REGION_2, 2, SUGGESTION_DESCRIPTION_2, IN_SEVEN_DAYS, IN_EIGHT_DAYS, IN_NINE_DAYS)
    }

    def "get activity suggestions by institution"() {
        //given: "o usuário faz login antes de buscar as sugestões"
        //authUserService.loginUserAuth(USER_1_USERNAME, USER_1_PASSWORD)

        when:
        def result = activitySuggestionService.getActivitySuggestionsByInstitution(institution.getId())

        then: "the returned data is correct"
        result.size() == expectedSize

        and: "all elements have correct data"
        result.eachWithIndex { suggestion, index ->
            suggestion.name == expectedNames[index]
            suggestion.region == expectedRegions[index]
            suggestion.participantsNumberLimit == expectedParticipants[index]
            suggestion.description == expectedDescriptions[index]
            suggestion.startingDate == DateHandler.toISOString(expectedStartDates[index])
            suggestion.endingDate == DateHandler.toISOString(expectedEndDates[index])
            suggestion.applicationDeadline == DateHandler.toISOString(expectedDeadlines[index])
            suggestion.institution.id == institution.id
            suggestion.getState() == ActivitySuggestion.State.APPROVED.name()
        }

        and: "the activity suggestions are saved in the database"
        activitySuggestionRepository.findAll().size() == expectedSize
    }

    @Unroll
    def 'invalid arguments: name=#name | institutionId=#institutionId'() {
        given: "an activity suggestion dto"
        def activitySuggestionDto = createActivitySuggestionDto(1, name, SUGGESTION_REGION_1, 1, SUGGESTION_DESCRIPTION_1, IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS)

        when:
        activitySuggestionService.getActivitySuggestionsByInstitution(getInstitutionId(institutionId))

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage
        
        and: "no activity suggestion is stored in the database"
        activitySuggestionRepository.findAll().size() == 0

        where:
        name              | institutionId | errorMessage
        null              | EXIST         | ErrorMessage.ACTIVITY_NAME_INVALID
        SUGGESTION_NAME_1 | null          | ErrorMessage.INSTITUTION_NOT_FOUND
        SUGGESTION_NAME_1 | NO_EXIST      | ErrorMessage.INSTITUTION_NOT_FOUND

    }

    def getInstitutionId(institutionId) {
        if (institutionId == EXIST)
            return institution.id
        else if (institutionId == NO_EXIST)
            return 222
        return null
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
