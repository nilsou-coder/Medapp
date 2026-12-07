# Assistant Clinique Mobile — v0.4 (bugs corrigés + édition de protocoles)

Android natif (Kotlin + Jetpack Compose), offline-first.

## Corrections apportées en v0.4 (revue de code sans compilation réelle — pas d'accès réseau SDK Android dans cet environnement)

1. **Room + enums** : ajout de `Converters.kt` (`@TypeConverters`) — sans ça, la compilation KSP aurait échoué sur `Sex`, `EventType`, `ProtocolSource` (Room ne convertit pas les enums nativement).
2. **Collision de nom** : l'enum `Comparator` du schéma de protocole entrait en conflit avec `kotlin.Comparator` (import implicite du langage) → renommé `ThresholdComparator`.
3. **`exportSchema = true` sans schemaLocation configuré** → passé à `false` (pas de migrations suivies en v1, cohérent avec `fallbackToDestructiveMigration`).
4. **`KeyProvider`** : `InputStream.read(ByteArray)` ne garantit pas un remplissage complet du buffer → boucle de lecture exacte ajoutée.
5. **`AppStateViewModel.createPatient`** (renommé `upsertPatient`) bloquait à tort la *modification* d'une fiche existante une fois la limite de 50 atteinte → la limite ne s'applique plus qu'à une vraie nouvelle fiche.

**Nouveau** : écran `ProtocolEditScreen` (import/édition de protocole via JSON validé) — comblait un vide signalé en v0.3.

**Limite non résolue, hors de mon contrôle** : je ne peux pas produire de vrai `.apk` compilé dans cet environnement — le réseau est bloqué vers les dépôts Google/Android (403, refus de politique). Build réel à faire via Android Studio ou CI (GitHub Actions) côté utilisateur.

## Ce qui est implémenté

- **Sécurité** : chiffrement SQLCipher via clé Android Keystore (AES-256-GCM), jamais en clair sur disque.
- **Multi-patients / MASCAL** : `AppStateViewModel` (StateFlow), bascule instantanée, limite 50 fiches, verrouillage anti-purge.
- **TTL** : `PurgeWorker` (WorkManager, 30 min).
- **Référentiel de codes** (`ClinicalCodeRegistry`) : constantes, actes, traitements, symptômes — base commune à la saisie manuelle, la dictée, la carte corporelle et les protocoles.
- **Protocoles** : schéma JSON + validateur + **évaluation en direct des seuils d'alerte** contre les dernières constantes (`AlertEvaluator`), UI liste/détail.
- **Scores cliniques** : Glasgow (`ClinicalScoreEngine`).
- **Complétude SAMPLE** : moteur + UI éditable (`PatientRecordScreen`) avec barre de progression recalculée en direct.
- **Dosage pédiatrique** : moteur de calcul seul (mg/kg, dose max, débit) — **aucune donnée réelle**, bloqué tant que non vérifié par un clinicien.
- **Saisie** : 3 voies — manuelle par référentiel (`AddEventScreen`), dictée vocale avec confirmation obligatoire (`VoiceDictationManager` + bouton micro intégré), carte corporelle tactile avec roue radiale de symptômes (`BodyMapScreen`, silhouette simplifiée v1).
- **Export** : texte brut structuré + PDF natif, partage via FileProvider (`ReportExporter`).
- **Navigation complète** : liste patients ↔ timeline ↔ fiche SAMPLE ↔ carte corporelle ↔ saisie manuelle ↔ protocoles ↔ détail protocole.

## v0.5 — 5 points traités + anticipation des blocages de build

1. **Posologie pédiatrique** : import fonctionnel (`DrugFormularyScreen`/`DrugImportScreen`/`DoseCalculatorScreen`, navigation câblée). Table réelle sourcée **uniquement sur recommandations françaises** (SFMU 2016, RCP ANSM, VIDAL Recos/ANSM-SFP-SFNP) : `docs/posologie_pediatrique_seed.json` + `.md` (provenance, limites, `isVerifiedByClinician: false` — jamais auto-importée, validation clinicien obligatoire avant calcul réel).
2. **Silhouette corporelle** : remplacée par un tracé Canvas (tête en cercle + zones arrondies cohérentes visuellement), zones de détection tactile définies par les mêmes coordonnées fractionnaires que le dessin.
3. **Dictée vocale** : `VoiceCodeMatcher` route par mots-clés locaux (sans réseau/ML) vers un code du référentiel (avec extraction de valeur numérique si pertinent) ; repli en texte libre (`DICTEE`) si rien ne correspond.
4. **Migrations Room** : `room.schemaLocation` configuré (ksp), `Migrations.kt` (squelette + doc), `addMigrations()` câblé ; `fallbackToDestructiveMigration()` reste en filet de sécurité.
5. **Tests unitaires** (JUnit, `app/src/test/...`) : `ProtocolValidator`, `AlertEvaluator`, `ClinicalScoreEngine`/`SampleCompletenessChecker`, `PediatricDoseCalculator`, `VoiceCodeMatcher`.

**Anticipation des blocages de build** : wrapper Gradle généré (`gradlew`/`gradlew.bat`/`gradle-wrapper.jar`, Gradle 8.7), `gradle.properties`, `proguard-rules.pro` (Room/kotlinx-serialization/SQLCipher keep-rules — son absence aurait fait échouer tout build release), exclusions `packaging` pour conflits META-INF probables (Room+SQLCipher+Compose+serialization), dépendances Compose basculées sur `compose-bom`, `.gitignore`, workflow GitHub Actions prêt (`assembleDebug` + tests, upload de l'APK en artefact CI) — reste à activer dès qu'un dépôt GitHub est disponible.

## Limites connues restantes

1. **Table de posologie** : seulement 3 médicaments sourcés (adrénaline IM anaphylaxie, paracétamol oral, midazolam buccal convulsion fébrile) — à compléter et à faire valider par un clinicien avant tout usage réel ; le remplissage vasculaire (mL/kg) n'est pas modélisable avec le schéma actuel (mg/kg).
2. **Paracétamol** : pas de plafond quotidien modélisé (dose unique seulement) — cumul sur 24h à vérifier manuellement.
3. **Pas d'écran de création/édition de protocole clinique par un non-développeur** au-delà du paste-JSON.
4. **Pas compilé dans cet environnement** (pas d'accès réseau SDK Android) — wrapper/CI prêts, build réel à faire via Android Studio ou GitHub Actions dès le dépôt créé.

## Prochaine étape

Créer le dépôt GitHub (vide), pousser ce code, le workflow `.github/workflows/android-build.yml` compile et publie l'APK debug automatiquement.
