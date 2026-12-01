// Draait de collectie met Newman. Het wachtwoord komt uit de omgevingsvariabele QA_PASSWORD
// (nooit uit de repository). Werkt op Windows, macOS en Linux en is hetzelfde commando als in CI.
//
//   npm test                  volledige suite
//   SUITE=smoke npm test      smoke-suite (zie SMOKE_FOLDERS)
//
// Optioneel: BASE_URL, KEYCLOAK_URL. Rapporten komen in reports/ (HTML, JUnit, JSON, allure-results).
const newman = require('newman');

const password = process.env.QA_PASSWORD;
if (!password) {
  console.error('QA_PASSWORD is niet gezet. Voorbeeld: QA_PASSWORD=... npm test');
  process.exit(1);
}

// Smoke: setup, het kritieke pad (catalogusdetail, rolcontrole, inschrijven en betalen) en opruimen.
// Bewust zonder folders met gekende bugs, zodat een rode smoke-run altijd iets nieuws betekent.
const SMOKE_FOLDERS = [
  '00 Setup',
  'TC03 Publiek cursusdetail en curriculum',
  'TC04 Authenticatie en autorisatie (RBAC)',
  'TC09 Inschrijven en eigen overzicht',
  'TC10 Betalen van een inschrijving',
  '99 Opruimen'
];

const suite = (process.env.SUITE || 'full').toLowerCase();
if (!['full', 'smoke'].includes(suite)) {
  console.error(`Onbekende SUITE "${suite}" (gebruik full of smoke).`);
  process.exit(1);
}

const envVar = [{ key: 'password', value: password }];
if (process.env.BASE_URL) envVar.push({ key: 'base_url', value: process.env.BASE_URL });
if (process.env.KEYCLOAK_URL) envVar.push({ key: 'keycloak_url', value: process.env.KEYCLOAK_URL });

console.log(`QAcademy API tests: suite ${suite}${suite === 'smoke' ? ' (' + SMOKE_FOLDERS.join(', ') + ')' : ''}`);

newman.run({
  collection: require('./postman/qacademy-team2.postman_collection.json'),
  environment: require('./postman/qacademy-team2.postman_environment.json'),
  envVar,
  folder: suite === 'smoke' ? SMOKE_FOLDERS : undefined,
  reporters: ['cli', 'htmlextra', 'junit', 'json', 'allure'],
  reporter: {
    htmlextra: {
      export: 'reports/report.html',
      title: `QAcademy team 2 - API tests (${suite})`,
      // Bearer-tokens niet in het rapport (de CI-stap redact-secrets vangt de rest op)
      skipHeaders: ['Authorization']
    },
    junit: { export: 'reports/junit.xml' },
    json: { export: 'reports/newman.json' },
    allure: { resultsDir: 'reports/allure-results' }
  },
  timeoutRequest: 30000,
  color: 'on'
}, (err, summary) => {
  if (err) { console.error(err); process.exit(1); }
  process.exit(summary.run.failures.length ? 1 : 0);
});
