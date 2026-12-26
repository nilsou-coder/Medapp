# Medapp

Application Android hors ligne pour médecins : blessé de guerre et préhospitalier civil, un ou plusieurs patients.

**Aide-mémoire en cours de validation. Ne remplace ni la formation, ni les protocoles, ni le jugement médical.**

- `app/src/main/assets/regles.js` : triage, scores, calculs de doses
- `app/src/main/assets/fiches.js` : aides cognitives, avec leur source
- `app/src/main/assets/diag.js` : signes et diagnostics à évoquer (non validés)
- `app/src/main/assets/app.js` : interface
- `app/src/main/java` : stockage chiffré, impression PDF, dictée
- `tests/` : `node tests/regles.test.js && node tests/fiches.test.js`

APK : onglet Actions, artefact `medapp-apk`. Ancien code : branche `archive`.
