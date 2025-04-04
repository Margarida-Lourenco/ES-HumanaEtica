describe('Institution Profile', () => {
  beforeEach(() => {
    cy.deleteAllButArs();
    cy.createDemoEntities();
  });
  afterEach(() => {
    cy.deleteAllButArs();
  });

  it('should list the institution profile after creation', () => {
    const INSTITUTION_NAME = 'DEMO INSTITUTION';
    const SHORT_DESCRIPTION = 'This is a test institution profile.';

    cy.demoMemberLogin();

    cy.intercept('POST', '/profile/institution').as('institutionProfile');

    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="member-profile"]').click();
    cy.get('[data-cy="create-institution-profile-btn"]').click();

    cy.get('[data-cy="institution-short-description"]').type(SHORT_DESCRIPTION);

    cy.get('[data-cy="create-profile-button"]').click();

    cy.visit('/profiles/view');
    cy.get('[data-cy="institutionProfileListView"]').should('exist');
    cy.get('[data-cy="institutionProfileListView"] tbody tr')
      .should('contain', INSTITUTION_NAME)
      .and('contain', SHORT_DESCRIPTION);

    cy.logout();
    cy.visit('/profiles/view');
    cy.get('[data-cy="institutionProfileListView"]').should('exist');
    cy.get('[data-cy="institutionProfileListView"] tbody tr')
      .should('contain', INSTITUTION_NAME);
  });

  it('check total assessment count', () => {
    cy.createDatabaseInfoForExistingInstitutionProfile();

    cy.demoMemberLogin();

    cy.intercept('POST', '/profile/institution').as('institutionProfile');
    cy.intercept('GET', '/assessments/volunteer').as('getAssessments');

    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="member-profile"]').click();

    cy.get('[data-cy="institutionAssessmentsTable"] tbody tr')
      .should('contain', "1");
    cy.get('[data-cy="institution-num-assessments"]')
      .should('contain', "1");
  
    cy.logout();
  });

  it('create institution profile (no assessments)', () => {
    const INSTITUTION_NAME = 'DEMO INSTITUTION';
    const SHORT_DESCRIPTION = 'This is a test institution profile.';

    cy.demoMemberLogin();

    cy.intercept('POST', '/profile/institution').as('institutionProfile');

    cy.get('[data-cy="profiles"]').click();
    cy.get('[data-cy="member-profile"]').click();
    cy.get('[data-cy="create-institution-profile-btn"]').click();

    cy.get('[data-cy="institution-short-description"]').type(SHORT_DESCRIPTION);

    cy.get('[data-cy="create-profile-button"]').click();

    cy.visit('/profiles/view');
    cy.get('[data-cy="institutionProfileListView"]').should('exist');
    cy.get('[data-cy="institutionProfileListView"] tbody tr')
      .should('contain', INSTITUTION_NAME)
      .and('contain', SHORT_DESCRIPTION);

    cy.logout();
  });
});
