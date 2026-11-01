# Projet Big Data — NYC Yellow Taxi (CY Tech ING3)

Architecture : **collecte → Data Lake (RustFS) → Data Warehouse (PostgreSQL) → Dataviz → ML**.

| Exercice | Dossier | Statut |
|---|---|---|
| 1. Collecte vers RustFS | `spark_data_integration/` | ✅ |
| 2. Nettoyage + ingestion multi-branche (Spark/Scala) | `spark_data_integration_exercice2/` | ⏳ |
| 3. Modèle en flocon (SQL) | `spark_data_integration_exercice3/` | ⏳ |
| 4. Visualisation | `dataviz_exercice4/` | ⏳ |
| 5. Machine learning (prix) | `machine-learning_exercice5/` | ⏳ |

## Prérequis

- Docker Desktop
- Java **17** (Temurin, ex. `sdk install java 17.0.12-tem`) — pas Java 21 (incompatible Spark 3.x)
- sbt (`sdk install sbt`)
- Python ≥ 3.10

## 1. Lancer l'infrastructure

```bash
docker compose up -d
docker logs rustfs-init      # doit afficher le bucket "datalake"
```

- Console RustFS : http://localhost:9001 (login `rustfsadmin` / `rustfsadmin`)
- PostgreSQL : `localhost:5432`, base `nyc_dwh`, `postgres` / `postgres`

## 2. Exercice 1 — collecte

```bash
cd spark_data_integration
sbt test                          # tests unitaires
sbt "run download 2025-01"        # Q1 : télécharge dans data/raw
sbt "run upload 2025-01"          # Q2 : data/raw -> s3a://datalake/nyc_raw/
sbt "run direct 2025-02"          # Q3 : site NYC -> RustFS directement (sans disque)
```

Le programme vérifie à la fin que le fichier est lisible dans le lac et affiche son nombre de lignes.

Variables d'environnement optionnelles : `S3_ENDPOINT`, `S3_ACCESS_KEY`, `S3_SECRET_KEY`, `S3_BUCKET`, `RAW_DIR`, `SPARK_MASTER`.

### Sous IntelliJ

Ouvrir `spark_data_integration/` comme projet sbt, SDK = Java 17. Dans la Run Configuration de `Main` :
- *Modify options → Add VM options* : `--add-exports java.base/sun.nio.ch=ALL-UNNAMED`
- *Program arguments* : `direct 2025-01`
- *Working directory* : le dossier `spark_data_integration` (pour que `../data/raw` pointe au bon endroit)
