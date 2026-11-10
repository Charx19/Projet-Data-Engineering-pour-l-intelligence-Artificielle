# Projet Big Data — NYC Yellow Taxi (CY Tech ING3)

## Exercices 2 et 3 — ingestion vers PostgreSQL

Le modèle en flocon et ses référentiels sont dans `exo3_sql_olap/creation.sql` et
`exo3_sql_olap/insertion.sql`. Docker Compose les applique au premier démarrage du
service `postgres`.

Avec le fichier brut du mois déjà dans RustFS :

```bash
docker compose up -d --wait rustfs postgres
cd exo2_data_ingestion
sbt "runMain NettoyerTaxisJaunes 2026-09 --postgres"
sbt "runMain VerifierTaxisPostgres 2026-09"
```

Cette commande exécute les deux branches du même job Spark : Parquet validé dans
RustFS et ingestion transactionnelle dans PostgreSQL. Une relance remplace le mois
traité en conservant les autres mois.

[Modèle, règles de transformation, configuration et tests](docs/EXERCICES_2_3.md).

Le vérificateur rapproche les 26 colonnes métier du Parquet nettoyé et des faits
PostgreSQL et produit un [rapport de contrôle](docs/controle_postgres_2026-09.md).

[Bilan réel : 3 876 044 courses et relance sans doublons](docs/bilan_postgres_2026-09.md).

[Passation de Wendpêgré KABORE — reprise et suite du projet](docs/PASSATION_WENDPEGRE.md).

## Exemple de connexion RustFS du cours

Le code minimal pour faire fonctionner un code avec RustFS :
```scala
import org.apache.spark.sql.{SparkSession, DataFrame}

object SparkApp extends App {
  val spark = SparkSession.builder()
    .appName("SparkApp")
    .master("local")
    .config("fs.s3a.access.key", "rustfsadmin")
    .config("fs.s3a.secret.key", "rustfsadmin")
    .config("fs.s3a.endpoint", "http://localhost:9000/") // A changer lors du déploiement
    .config("fs.s3a.path.style.access", "true")
    .config("fs.s3a.connection.ssl.enable", "false")
    .config("fs.s3a.attempts.maximum", "1")
    .config("fs.s3a.connection.establish.timeout", "6000")
    .config("fs.s3a.connection.timeout", "5000")
    .getOrCreate()
  spark.sparkContext.setLogLevel("WARN")

}
```

En cas de développement de composants en langage Python pour l'exercice 4 et ex exercice 5, l'utilisation de UV est obligatoire.

Si vous faites un notebook exploratoire de données, je vous demande de le faire via Marimo et non via Jupyter.

## Modalités de rendu

1. Pull Request vers la branch `main`
2. Dépot du rapport et du code source zippé dans Teams (ouverture prochaine des accès)

Date limite de rendu : Lundi 21 Décembre 2026 à 6h00m00s
