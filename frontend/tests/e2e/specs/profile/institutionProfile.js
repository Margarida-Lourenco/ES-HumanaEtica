describe('Institution Profile', () => {
  beforeEach(() => {
    cy.deleteAllButArs();
    cy.createDemoEntities();
  });
  afterEach(() => {
    cy.deleteAllButArs();
  });

  it('create institution profile with no assessments', () => {
    const SHORT_DESCRIPTION = 'Short description of institution';

    cy.demoMemberLogin();

    // intercept request to create institution profile 
    cy.intercept('POST', '/profile/institution').as('institutionProfile');

    // navigate to institution profile page
    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="institution-profile"]').click();
    cy.get('[data-cy="create-institution-profile-btn"]').click();

    // fill the short description
    cy.get('[data-cy="institution-short-description"]').type(SHORT_DESCRIPTION);

    // create button
    cy.get('[data-cy="create-profile-button"]').click();

    //check request completion
    cy.wait('@institutionProfile');

    cy.get('[data-cy="profile-description"]').should('contain', "Short Description: ", SHORT_DESCRIPTION);
    
    cy.logout();
  });
});
