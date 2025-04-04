describe('Institution Profile', () => {
  beforeEach(() => {
    cy.deleteAllButArs();
    cy.createDemoEntities();
  });
  afterEach(() => {
  });

  it('should list the institution profile after creation', () => {
    const INSTITUTION_NAME = 'Test Institution';
    const SHORT_DESCRIPTION = 'This is a test institution profile.';

    cy.demoMemberLogin();

    cy.intercept('POST', '/profile/institution').as('institutionProfile');

    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="member-profile"]').click();
    cy.get('[data-cy="create-institution-profile-btn"]').click();

    cy.get('[data-cy="institution-short-description"]').type(SHORT_DESCRIPTION);

    cy.get('[data-cy="create-profile-button"]').click();

    cy.visit('/profiles/view');
    cy.get('[data-cy="institutionProfilesTable"]').should('exist');
    cy.get('[data-cy="institutionProfilesTable"] tbody tr')
      .should('contain', INSTITUTION_NAME)
      .and('contain', SHORT_DESCRIPTION);

    cy.logout();
    cy.visit('/profiles/view');
    cy.get('[data-cy="institutionProfilesTable"]').should('exist');
    cy.get('[data-cy="institutionProfilesTable"] tbody tr')
      .should('contain', INSTITUTION_NAME);
  });
});
