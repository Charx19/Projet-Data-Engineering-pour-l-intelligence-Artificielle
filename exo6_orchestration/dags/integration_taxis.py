"""
Exercice 6 — Orchestration de l'intégration des données des taxis jaunes.
Vérification de l'infrastructure, collecte vers RustFS, nettoyage et
ingestion dans PostgreSQL, puis contrôle du chargement.
"""
from pathlib import Path

import pendulum
from airflow.providers.standard.operators.bash import BashOperator
from airflow.sdk import dag

# Racine du dépôt : dags/ -> exo6_orchestration/ -> racine
PROJET = Path(__file__).resolve().parents[2]


@dag(
    dag_id="integration_taxis_jaunes",
    schedule=None,                     # lancement manuel pour l'instant
    start_date=pendulum.datetime(2026, 9, 1, tz="Europe/Paris"),
    catchup=False,
    tags=["exo6", "taxis"],
    doc_md=__doc__,
)
def integration_taxis_jaunes():
    # PostgreSQL répond-il ?
    verifier_postgres = BashOperator(
        task_id="verifier_postgres",
        bash_command="docker compose exec -T postgres pg_isready -U taxi -d taxi_dw",
        cwd=str(PROJET),
    )

    # RustFS répond-il ? Sans identifiants, l'API S3 renvoie 403
    verifier_rustfs = BashOperator(
        task_id="verifier_rustfs",
        bash_command=(
            'code=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:9000/); '
            'echo "RustFS a répondu HTTP $code"; '
            '[ "$code" = "403" ] || [ "$code" = "200" ]'
        ),
    )

    [verifier_postgres, verifier_rustfs]


integration_taxis_jaunes()