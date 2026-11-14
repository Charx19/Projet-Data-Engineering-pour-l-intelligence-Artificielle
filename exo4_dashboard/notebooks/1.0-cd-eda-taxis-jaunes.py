import marimo

__generated_with = "0.25.2"
app = marimo.App(width="medium")


@app.cell
def _():
    # Cellule 1 — les imports
    import os
    import marimo as mo
    import pandas as pd
    import plotly.express as px
    from sqlalchemy import create_engine, text

    return create_engine, mo, os, pd, px, text


@app.cell
def _(mo):
    # Cellule 2 — un titre en Markdown
    mo.md("""
    # Exercice 4 — Analyse des taxis jaunes de New York (septembre 2026)
    """)
    return


@app.cell
def _(create_engine, os):
    # Cellule 3 — la connexion à PostgreSQL 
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


@app.cell
def _():
    MOIS = "2026-09-01"
    FILTRE = f"""
        f.mois_source = DATE '{MOIS}'
        AND f.date_depart >= DATE '{MOIS}'
        AND f.date_depart < DATE '{MOIS}' + INTERVAL '1 month'
    """
    return (FILTRE,)


@app.cell
def _(mo):
    mo.md("""
    ## 1. Vue d'ensemble — septembre 2026
    """)
    return


@app.cell
def _(FILTRE, mo, requete):
    _kpi = requete(f"""
        SELECT COUNT(*)                          AS nb_courses,
               SUM(f.montant_total)::float       AS chiffre_affaires,
               AVG(f.montant_total)::float       AS prix_moyen,
               AVG(f.duree_secondes)::float / 60 AS duree_moyenne_min,
               AVG(f.distance_miles)::float      AS distance_moyenne
        FROM taxi.fait_course f
        WHERE {FILTRE}
    """).iloc[0]

    mo.hstack([
        mo.stat(value=f"{_kpi.nb_courses:,}".replace(",", " "), label="Courses"),
        mo.stat(value=f"{_kpi.chiffre_affaires / 1e6:.1f} M$", label="Chiffre d'affaires"),
        mo.stat(value=f"{_kpi.prix_moyen:.2f} $", label="Prix moyen"),
        mo.stat(value=f"{_kpi.duree_moyenne_min:.1f} min", label="Durée moyenne"),
        mo.stat(value=f"{_kpi.distance_moyenne:.2f} miles", label="Distance moyenne"),
    ])
    return


@app.cell
def _(mo):
    mo.md("""
    ## 2. Activité dans le temps
    """)
    return


@app.cell
def _(FILTRE, px, requete):
    _df = requete(f"""
        SELECT f.date_depart AS jour, COUNT(*) AS nb_courses
        FROM taxi.fait_course f
        WHERE {FILTRE}
        GROUP BY f.date_depart
        ORDER BY jour
    """)
    px.line(_df, x="jour", y="nb_courses", markers=True,
            title="Nombre de courses par jour",
            labels={"jour": "Jour", "nb_courses": "Courses"})
    return


@app.cell
def _(FILTRE, px, requete):
    _df = requete(f"""
        SELECT f.heure_depart AS heure, COUNT(*) AS nb_courses
        FROM taxi.fait_course f
        WHERE {FILTRE}
        GROUP BY f.heure_depart
        ORDER BY heure
    """)
    px.bar(_df, x="heure", y="nb_courses",
           title="Courses par heure de départ",
           labels={"heure": "Heure", "nb_courses": "Courses"})
    return


@app.cell
def _(FILTRE, px, requete):
    _jours = {1: "Lundi", 2: "Mardi", 3: "Mercredi", 4: "Jeudi",
              5: "Vendredi", 6: "Samedi", 7: "Dimanche"}
    _df = requete(f"""
        SELECT j.jour_semaine, f.heure_depart AS heure, COUNT(*) AS nb_courses
        FROM taxi.fait_course f
        JOIN taxi.dim_jour j ON j.jour = f.date_depart
        WHERE {FILTRE}
        GROUP BY j.jour_semaine, f.heure_depart
    """)
    _tableau = (_df.pivot(index="jour_semaine", columns="heure", values="nb_courses")
                   .rename(index=_jours))
    px.imshow(_tableau, aspect="auto", color_continuous_scale="Blues",
              labels={"x": "Heure de départ", "y": "", "color": "Courses"},
              title="Intensité de l'activité : jour de la semaine × heure")
    return


if __name__ == "__main__":
    app.run()
