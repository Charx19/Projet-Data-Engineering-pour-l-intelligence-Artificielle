# Exercice 1 — Collecte des données NYC Taxi vers RustFS

Prérequis : Java 17 ou 21, sbt, et l'infra lancée depuis la racine :

```bash
docker compose up -d rustfs rustfs-init   # crée aussi le bucket taxi-datalake
```

Depuis `exo1_data_retrieval/` :

```bash
sbt test                         # tests unitaires
sbt "run download 2026-09"       # Q1 : site NYC -> data/raw/nyc_raw/
sbt "run upload 2026-09"         # Q2 : data/raw/nyc_raw/ -> s3a://taxi-datalake/nyc_raw/
sbt "run direct 2026-08"         # Q3 : site NYC -> RustFS directement, sans passer par le disque
```

En fin d'exécution, le programme relit le parquet dans RustFS et affiche sa taille et son nombre de lignes.
Vérification visuelle : console http://localhost:9001 (`rustfsadmin` / `rustfsadmin`), bucket `taxi-datalake`, dossier `nyc_raw/`.

Variables d'environnement optionnelles : `S3_ENDPOINT` (défaut `http://localhost:9000`), `S3_ACCESS_KEY`, `S3_SECRET_KEY`,
`S3_BUCKET` (défaut `taxi-datalake`), `RAW_DIR` (défaut `../data/raw/nyc_raw`), `SPARK_MASTER` (défaut `local[*]`).

Sous IntelliJ : Run Configuration de `fr.cytech.integration.Main`, *Program arguments* `direct 2026-09`,
*Working directory* = `exo1_data_retrieval`, et *Add VM options* : `--add-exports java.base/sun.nio.ch=ALL-UNNAMED`.
