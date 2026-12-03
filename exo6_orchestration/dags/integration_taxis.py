"""
Exercice 6 — Orchestration de l'intégration des données des taxis jaunes.
Vérification de l'infrastructure, collecte vers RustFS, nettoyage et
ingestion dans PostgreSQL, puis contrôle du chargement.
"""
from pathlib import Path
from datetime import timedelta

import pendulum
from airflow.providers.standard.operators.bash import BashOperator
from airflow.sdk import dag, Param

# Racine du dépôt : dags/ -> exo6_orchestration/ -> racine
PROJET = Path(__file__).resolve().parents[2]

OPTIONS_SPARK = 'set Compile / run / javaOptions ++= Seq("-Xmx3g", "-XX:ActiveProcessorCount=4")'

@dag(
    dag_id="integration_taxis_jaunes",
    schedule=None,                     # lancement manuel ; planification mensuelle à l'étape 4
    start_date=pendulum.datetime(2026, 9, 1, tz="Europe/Paris"),
    catchup=False,
    max_active_runs=1,                 # jamais deux intégrations en même temps
    params={
        "mois": Param(
            "2026-09",
            type="string",
            pattern=r"^\d{4}-(0[1-9]|1[0-2])$",
            description="Mois à intégrer, au format AAAA-MM",
        ),
    },
    default_args={"execution_timeout": timedelta(minutes=30)},
    tags=["exo6", "taxis"],
    doc_md=__doc__,
)
def integration_taxis_jaunes():
    # --- Vérification de l'infrastructure ---
    verifier_postgres = BashOperator(
        task_id="verifier_postgres",
        bash_command="docker compose exec -T postgres pg_isready -U taxi -d taxi_dw",
        cwd=str(PROJET),
    )

    verifier_rustfs = BashOperator(
        task_id="verifier_rustfs",
        bash_command=(
            'code=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:9000/); '
            'echo "RustFS a répondu HTTP $code"; '
            '[ "$code" = "403" ] || [ "$code" = "200" ]'
        ),
    )

    # téléchargement direct du site NYC vers RustFS (nyc_raw)
    collecter_vers_rustfs = BashOperator(
        task_id="collecter_vers_rustfs",
        bash_command='sbt "run direct {{ params.mois }}"',
        cwd=str(PROJET / "exo1_data_retrieval"),
    )

    #contrôles, parquet nettoyé (nyc_clean) et chargement PostgreSQL
    nettoyer_et_charger = BashOperator(
        task_id="nettoyer_et_charger",
        bash_command=f"sbt '{OPTIONS_SPARK}' \"runMain NettoyerTaxisJaunes {{{{ params.mois }}}} --postgres\"",
        cwd=str(PROJET / "exo2_data_ingestion"),
    )

    # contrôle de cohérence RustFS <-> PostgreSQL
    controler_postgres = BashOperator(
        task_id="controler_postgres",
        bash_command='sbt "runMain VerifierTaxisPostgres {{ params.mois }}"',
        cwd=str(PROJET / "exo2_data_ingestion"),
    )

    # Ordre d'exécution
    [verifier_postgres, verifier_rustfs] >> collecter_vers_rustfs >> nettoyer_et_charger >> controler_postgres


integration_taxis_jaunes()