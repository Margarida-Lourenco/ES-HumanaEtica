
describe('ActivitySuggestion', () => {
    beforeEach(() => {
        cy.deleteAllButArs();
        cy.createDemoEntities();
        cy.createDatabaseInfoForActivitySuggestions();
    });
    afterEach(() => {
       cy.deleteAllButArs(); //add everything that needs to be deleted that was added
    });
    it('create activity suggestions', () => {
        const NAME = 'Elderly Assistance';
        const REGION = 'Lisbon';
        const NUMBER = '3';
        const DESCRIPTION = 'Play card games with elderly over 80';
        const INSTITUTION = 'DEMO INSTITUTION'

        // TEST AS A VOLUNTEER ******************************************************
        cy.demoVolunteerLogin();
        // intercept requests
        cy.intercept('GET', '/activitySuggestions/volunteer/3').as('getVolunteer');
        cy.intercept('GET', '/institutions').as('getInstitution');
        // go to volunteer activity Suggestions view
        cy.get('[data-cy="volunteerActivitySuggestions"]').click();
        // check request was done
        cy.wait('@getVolunteer');
        cy.wait('@getInstitution');
        // check there are already two suggestions
        cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
        .should('have.length', 2)
        // intercept create activity request and inject date values in the request body
        cy.intercept('POST', 'activitySuggestions/institution/1', (req) => {
            req.body = {
            applicationDeadline: '2026-01-13T12:00:00+00:00',
            startingDate: '2026-02-20T12:00:00+00:00',
            endingDate: '2026-02-21T12:00:00+00:00'
            };
        }).as('register');
        // click to open the dialog
        cy.get('[data-cy="newActivitySuggestion"]').click();
        // fill form
        cy.get('[data-cy="nameInput"]').type(NAME);
        cy.get('[data-cy="regionInput"]').type(REGION);
        cy.get('[data-cy="participantsNumberInput"]').type(NUMBER);
        // selecionar instituição
        cy.get('[data-cy="institutionSelect"]').click(); 
        cy.get('.v-list-item') 
            .contains('DEMO INSTITUTION') 
            .click(); 
        cy.get('[data-cy="descriptionInput"]').type(DESCRIPTION);
        cy.get('#applicationDeadlineInput-input').click();
        cy.selectDateTimePickerDateMultiple();
        cy.get('#startingDateInput-input').click();
        cy.selectDateTimePickerDateMultiple();
          cy.get('#endingDateInput-input').click();
        cy.selectDateTimePickerDateMultiple();
        cy.get('[data-cy="createButton"]').click();
        // check request was done
        cy.wait('@register')

        // check if activity suggestion was created
        cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
        .should('have.length', 3)
        
        cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
        .eq(0).children().eq(0).should('contain', NAME)
        cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
        .eq(0).children().eq(1).should('contain', INSTITUTION)
        cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
        .eq(0).children().eq(4).should('contain', NUMBER)

        cy.logout();



        // TEST AS A mEMBER ******************************************************
        cy.demoMemberLogin(); 
        
        // intercept requests
        cy.intercept('GET', '/activitySuggestions/member/3').as('getVolunteer');
        cy.intercept('GET', '/institutions').as('getInstitution');
        
        cy.intercept('GET', '/activitySuggestions/institution/*').as('getInstitutionActivities');
        cy.intercept('PUT', '/activitySuggestions/*/approve').as('approveActivity');
        cy.intercept('PUT', '/activitySuggestions/*/reject').as('rejectActivity');
        
        // go to member activity Suggestions view
        cy.get('[data-cy="institution"]').click(); 
        cy.get('[data-cy="activitysuggestions"]').click();
        
        // check request was done
        cy.wait('@getInstitutionActivities');
        
        // check there are already two suggestions
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .should('have.length', 3)
        
        // approve actvitity suggestion when state is IN_REVIEW
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .eq(0)
        .find('[data-cy="ApproveButton"]')
        .click();
        
        // check request was done
        cy.wait('@approveActivity');
        
        // checks if state changed to APPROVED
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .should('have.length', 3)
        .eq(0)
        .should('contain', 'APPROVED');
        
        // reject actvitity suggestion when state is APPROVED
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .eq(0)
        .find('[data-cy="RejectButton"]')
        .click();
        
        // check request was done
        cy.wait('@rejectActivity');
        
        // checks if state changed to REJECTED
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .should('have.length', 3)
        .eq(0)
        .should('contain', 'REJECTED');
        
        // approve actvitity suggestion when state is REJECTED
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .eq(0)
        .find('[data-cy="ApproveButton"]')
        .click();
        
        // check request was done
        cy.wait('@approveActivity');
        
        // checks if state changed to APPROVED
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .should('have.length', 3)
        .eq(0)
        .should('contain', 'APPROVED');
        
        
        // reject actvitity suggestion when state is IN_REVIEW
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .eq(1)
        .find('[data-cy="RejectButton"]')
        .click();
        
        // check request was done
        cy.wait('@rejectActivity');
        
        // checks if state changed to REJECTED
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .should('have.length', 3)
        .eq(1)
        .should('contain', 'REJECTED');
        
        // approve actvitity suggestion when state is REJECTED
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .eq(1)
        .find('[data-cy="ApproveButton"]')
        .click();
        
        // check request was done
        cy.wait('@approveActivity');
        
        // checks if state changed to APPROVED
        cy.get('[data-cy="InstitutionActivitySuggestionsTable"] tbody tr')
        .should('have.length', 3)
        .eq(1)
        .should('contain', 'APPROVED');
        
        cy.logout();
    });
});
