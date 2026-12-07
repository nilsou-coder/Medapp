# Table de posologie pédiatrique — données sourcées (à valider avant usage)

Ce fichier accompagne `posologie_pediatrique_seed.json`, à importer manuellement
dans l'app via l'écran "Importer des médicaments" (Posologie pédiatrique →
bouton +). **Il n'est jamais chargé automatiquement au démarrage.**

## Ce que c'est

3 entrées extraites et citées à partir de recommandations officielles
françaises (recherche web effectuée le 2026-12-07), sélectionnées pour leur
pertinence en contexte d'urgence/MASCAL :

1. **Adrénaline IM (anaphylaxie)** — SFMU/SFA/GFRUP/SP2A, RFE 2016
2. **Paracétamol oral** — RCP ANSM (Efferalgan pédiatrique)
3. **Midazolam buccal (convulsion fébrile)** — VIDAL Recos + ANSM/SFP/SFNP

Chaque entrée porte sa source exacte (document, organisme, date, URL) dans le
champ `sourceReference`.

## Ce que ce n'est PAS

- Ce ne sont **pas des valeurs validées cliniquement par l'app** :
  `isVerifiedByClinician` est `false` sur les 3 entrées. Le moteur de calcul
  (`PediatricDoseCalculator.computeDose`) refuse de calculer tant que ce flag
  n'est pas passé à `true` — et seul un clinicien qualifié doit faire ce
  changement, après avoir vérifié chaque valeur contre la source officielle
  **à jour** (les RCP et recommandations évoluent).
- Les recommandations peuvent avoir changé depuis l'extraction. Revérifier sur
  le RCP ANSM (base-donnees-publique.medicaments.gouv.fr), le site de la SFMU,
  ou VIDAL avant toute validation.
- Le paracétamol n'a **pas de plafond par prise** dans ce modèle : le moteur
  calcule une dose unique, pas le cumul sur 24h (max 60 mg/kg/jour à vérifier
  manuellement).
- Le remplissage vasculaire (NaCl 0,9 %, 10-20 ml/kg sur 20-30 min, cf. SFMU
  "Prise en charge de victimes pédiatriques en situation d'exception") n'a
  **pas été intégré** : le modèle `DrugDoseReference` raisonne en mg/kg, pas
  en mL/kg — un modèle séparé serait nécessaire pour les solutés de
  remplissage, non construit dans cette version.

## Comment l'utiliser

1. Faire relire les 3 entrées par un pharmacien ou un médecin, contre les
   sources citées, à la date de la revue.
2. Si correct, éditer le JSON pour passer `isVerifiedByClinician` à `true`
   (ou le faire plus tard directement dans l'app si un écran d'édition par
   médicament est ajouté — non fait en v1, seul l'import existe).
3. Importer via l'écran "Importer des médicaments".
