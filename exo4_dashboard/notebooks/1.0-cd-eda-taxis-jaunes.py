import marimo

app = marimo.App(width="medium")


@app.cell
def _():
    # Cellule 1 — les imports (comme les "import" en haut d'un fichier Scala)
    import os

    import marimo as mo
    import pandas as pd
    import plotly.express as px
    from sqlalchemy import create_engine, text
    return create_engine, mo, os, pd, px, text


@app.cell
def _(mo):
    # Cellule 2 — un titre en Markdown
    mo.md("# Exercice 4 — Analyse des taxis jaunes de New York (septembre 2026)")
    return


@app.cell
def _(create_engine, os):
    # Cellule 3 — la connexion à PostgreSQL (l'équivalent de la SparkSession du TP)
    # Les valeurs par défaut sont celles de .env.example
    utilisateur = os.getenv("POSTGRES_USER", "taxi")
    mot_de_passe = os.getenv("POSTGRES_PASSWORD", "taxi_local")
    hote = os.getenv("POSTGRES_HOST", "localhost")
    port = os.getenv("POSTGRES_PORT", "5432")
    base = os.getenv("POSTGRES_DB", "taxi_dw")

    engine = create_engine(
        f"postgresql+psycopg://{utilisateur}:{mot_de_passe}@{hote}:{port}/{base}"
    )
    return (engine,)


@app.cell
def _(engine, pd, text):
    # Cellule 4 — notre "spark.sql" : on envoie du SQL, on récupère un tableau
    def requete(sql: str) -> pd.DataFrame:
        """Exécute une requête SQL sur l'entrepôt et renvoie un DataFrame."""
        with engine.connect() as connexion:
            return pd.read_sql(text(sql), connexion)
    return (requete,)


@app.cell
def _(requete):
    # Cellule 5 — test de connexion (l'équivalent d'un premier .show())
    chargements = requete("""
                          SELECT mois_source, nombre_courses, charge_le
                          FROM taxi.chargement_mensuel
                          """)
    chargements
    return


if __name__ == "__main__":
    app.run()