describe('Institution Profile', () => {
  beforeEach(() => {
    cy.deleteAllButArs();
    cy.createDemoEntities();
  });
  afterEach(() => {
    cy.deleteAllButArs();
  });

  it('should list the institution profile after creation', () => {
    const INSTITUTION_NAME = 'Test Institution';
    const SHORT_DESCRIPTION = 'This is a test institution profile.';

    cy.demoMemberLogin();

    cy.get('[data-cy="create-institution-profile-btn"]').click();

    cy.get('[data-cy="institution-short-description"]').type(SHORT_DESCRIPTION);

    cy.get('[data-cy="create-profile-button"]').click();

    cy.visit('/profiles/view');
    cy.get('[data-cy="institutionAssessmentsTable"]').should('exist');
    cy.get('[data-cy="institutionAssessmentsTable"] tbody tr')
      .should('contain', SHORT_DESCRIPTION);

    cy.logout();

    cy.visit('/profiles/view');
    cy.get('[data-cy="institutionProfilesTable"]').should('exist');
    cy.get('[data-cy="institutionProfilesTable"] tbody tr')
      .should('contain', INSTITUTION_NAME);
  });
});
