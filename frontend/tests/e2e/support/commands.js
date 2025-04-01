Cypress.Commands.add('selectDateTimePickerDate', () => {
  cy.get(
    '.datetimepicker > .datepicker > .datepicker-buttons-container > .datepicker-button > .datepicker-button-content'
  )
    .first()
    .click({force: true});
});

Cypress.Commands.add('selectDateTimePickerDateMultiple', () => {
  cy.get('.datetimepicker .datepicker-button-content')
    .click({ force: true, multiple: true }); 
});

