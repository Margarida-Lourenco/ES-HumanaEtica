describe('VolunteerProfile', () => {
  beforeEach(() => {
    cy.deleteAllButArs();
    cy.createDemoEntities();
  });

  afterEach(() => {
    cy.deleteAllButArs();
  }); 

  it('create volunteer profile with no participations', () => {
    const SHORT_BIO = 'I am a volunteer';
  
    cy.demoVolunteerLogin()

    // intercept create volunteer profile request 
    cy.intercept('POST', '/profile/volunteer').as('volunteerProfile');

    // go to the volunteer profile page
    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="volunteer-profile"]').click();
    cy.get('[data-cy="newVolunteerProfile"]').click();

    // fill in the short bio field
    cy.get('[data-cy="shortBioInput"]').type(SHORT_BIO);

   // click the create button
   cy.get('[data-cy="createButton"]').click();

   // check request was done
   cy.wait('@volunteerProfile');
   
   // check results
   cy.get('[data-cy="shortBio"]').should('contain', "Short Bio: ", SHORT_BIO);

   cy.logout();
  });
  
  it('create volunteer profile with participations', () => {
    const SHORT_BIO = 'I am a volunteer';

    cy.createDatabaseInfoForCreationOfVolunteerProfile();

    cy.demoVolunteerLogin()

    // intercept create volunteer profile request 
    cy.intercept('POST', '/profile/volunteer').as('volunteerProfile');
    cy.intercept('GET', '/participations/volunteer').as('getParticipations');

    // go to the volunteer profile page
    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="volunteer-profile"]').click();
    cy.get('[data-cy="newVolunteerProfile"]').click();

    // fill in the short bio field
    cy.get('[data-cy="shortBioInput"]').type(SHORT_BIO);

    cy.wait('@getParticipations');

    // check the first two participations
    cy.get('[data-cy="participationsDialogTable"] tbody tr')
      .should('have.length', 2)

    cy.get('[data-cy="participationsDialogTable"] tbody tr')
    .eq(0)
    .children()
    .eq(0)
    .click(); 

    cy.get('[data-cy="participationsDialogTable"] tbody tr')
    .eq(1)
    .children()
    .eq(0)
    .click(); 
      
    // click the create button
    cy.get('[data-cy="createButton"]').click();

    // check request was done
    cy.wait('@volunteerProfile');
    
    // check results
    cy.get('[data-cy="shortBio"]').should('contain', "Short Bio: ", SHORT_BIO)

    cy.get('[data-cy="participationsViewTable"] tbody tr')
    .should('have.length', 2) // two rows -> two participations

    // check the first row of the table
    cy.get('[data-cy="participationsViewTable"] tbody tr')
      .eq(0).children().should('have.length', 4) // four columns -> ActivityName, InstitutionName, Rating, Review

    cy.logout();
  });

  it('checking total participations count', () => {
    cy.createDatabaseInfoForExistingVolunteerProfile();

    cy.demoVolunteerLogin()

    // intercept create volunteer profile request 
    cy.intercept('POST', '/profile/volunteer').as('volunteerProfile');
    cy.intercept('GET', '/participations/volunteer').as('getParticipations');
 
    // go to the volunteer profile page
    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="volunteer-profile"]').click();

    cy.get('[data-cy="totalParticipations"]').should('contain', "4") 

    cy.logout();
  });
  
  it('view profile as a non authenticated user', () => {

    cy.createDatabaseInfoForExistingVolunteerProfile();

    // intercept create volunteer profile request 
    cy.intercept('POST', '/profile/volunteer').as('volunteerProfile');
    cy.intercept('GET', '/participations/volunteer').as('getParticipations');

    cy.visit('/'); // go to the home page

    // go to the volunteer profile page
    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="view-profiles"]').click();

    cy.get('[data-cy="volunteerProfileListView"] tbody tr')
    .eq(0)
    .children()
    .eq(4)
    .click(); 

    cy.get('[data-cy="shortBio"]').should('contain', "Short Bio: ", "I am a volunteer ")

    cy.get('[data-cy="participationsViewTable"] tbody tr')
    .should('have.length', 2) // two rows -> two participations

    // check the first row of the table
    cy.get('[data-cy="participationsViewTable"] tbody tr')
      .eq(0).children().should('have.length', 4) // four columns -> ActivityName, InstitutionName, Rating, Review

  });
});
