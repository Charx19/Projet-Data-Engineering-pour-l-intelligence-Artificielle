# Suivi du projet — NYC Yellow Taxi

**Rendu : lundi 21 décembre 2026 à 6h00** (−5 pts par heure de retard entamée)
Rendu = Pull Request vers `main` + rapport et code zippé sur Teams.

Légende : ✅ fait · 🟡 en cours · ⬜ à faire

Dernière mise à jour : 09/11/2026

## Branches

| Branche | Qui | Contenu | Statut |
|---|---|---|---|
| `main` | — | README seul | branche de rendu |
| `samuel-initialisation` | Samuel | template du prof, passation | ✅ poussée |
| `Charles` | Charles | template de Samuel fusionné | 🟡 |

## Exercice 1 — Collecte vers le Data Lake (RustFS)

| Tâche | Qui | Statut |
|---|---|---|
| Récupérer le template du prof | Samuel | ✅ |
| Démarrer RustFS + console accessible | Samuel | ✅ |
| Q1. Télécharger un parquet dans `data/raw/nyc_raw` (à la main, sept. 2026) | Samuel | ✅ |
| Q2. Uploader le parquet dans `taxi-datalake/nyc_raw/` (à la main, via la console) | Samuel | ✅ |
| Q1-Q2 automatisés en Scala (`exo1_data_retrieval`) | Charles| ✅|
| Q3. Téléchargement direct site NYC → RustFS en Scala | Charles| ✅|
| Étendre la collecte à la période demandée | Charles| ✅ |
| Tests unitaires | Charles| ✅ |
| Connexion Spark -> RustFS (test écriture/lecture) | Charles | ✅ |
## Exercice 2 — Nettoyage et ingestion multi-branche (Spark/Scala)

| Tâche | Qui | Statut |
|---|---|---|
| Ajouter PostgreSQL au `docker-compose.yml` | | ⬜ |
| Relire le Parquet brut de septembre 2026 depuis RustFS et examiner son contenu | Samuel | ✅ |
| Valider les données selon le dictionnaire NYC et documenter les règles retenues | Samuel | ✅ |
| Écrire le Parquet nettoyé dans RustFS et vérifier sa relecture | Samuel | ✅ |
| Branche 2 : transformations → ingestion PostgreSQL (après l'exo 3) | | ⬜ |
| Tests unitaires | | ⬜ |

## Exercice 3 — Data Warehouse, modèle multidimensionnel (SQL)

| Tâche | Qui | Statut |
|---|---|---|
| Choisir étoile / flocon / constellation (à justifier dans le rapport) | | ⬜ |
| Se mettre d'accord sur les tables avant l'ingestion Spark | équipe | ⬜ |
| `creation.sql` (tables + contraintes) | | ⬜ |
| `insertion.sql` (données de référence du dictionnaire NYC) | | ⬜ |

## Exercice 4 — Visualisation

| Tâche | Qui | Statut |
|---|---|---|
| EDA en notebook **Marimo** (pas Jupyter) | | ⬜ |
| Dashboard connecté à PostgreSQL (projet Python sous **UV**) | | ⬜ |
| Captures d'écran pour le rapport | | ⬜ |

## Exercice 5 — Machine learning (prédiction du prix)

| Tâche | Qui | Statut |
|---|---|---|
| Récupérer le parquet depuis RustFS | | ⬜ |
| Script Python d'entraînement + inférence (pas de notebook, projet **UV**) | | ⬜ |
| Objectif RMSE < 10 (ou autre métrique justifiée) | | ⬜ |
| Docstrings NumpyDoc (pyment) + flake8 (PEP 8) | | ⬜ |
| Tests unitaires sur les données d'entrée (entraînement et inférence) | | ⬜ |
| Option : front Streamlit | | ⬜ |

## Exercice 6 (optionnel) — Orchestration

| Tâche | Qui | Statut |
|---|---|---|
| Airflow ou Argo Workflow pour l'intégration de données | | ⬜ |

## Rendu final

| Tâche | Qui | Statut |
|---|---|---|
| Mini-rapport (actions des 5 exercices + captures du dashboard) dans `docs/` | | ⬜ |
| Remplir le template de PR (membres, tests, limites) | | ⬜ |
| PR finale vers `main` | | ⬜ |
| Dépôt du zip + rapport sur Teams | | ⬜ |

### Branche RustFS de septembre 2026

[Résultats des contrôles et chemin du Parquet](bilan_rustfs_2026-09.md)
