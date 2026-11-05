import org.apache.spark.sql.SparkSession

import java.net.URI
import java.nio.file.{Files, Path, Paths, StandardCopyOption}

object Main {

  // Adresse de base des fichiers NYC TLC
  val BaseUrl = "https://d37ci6vzurychx.cloudfront.net/trip-data"
  // Dossier local : ".." car le programme tourne depuis exo1_data_retrieval/
  val RawDir = "../data/raw/nyc_raw"

  /** Nom du fichier pour un mois donné, ex. "2026-09" -> yellow_tripdata_2026-09.parquet */
  def nomFichier(mois: String): String = s"yellow_tripdata_$mois.parquet"

  /** URL complète du fichier sur le site NYC */
  def urlSource(mois: String): String = s"$BaseUrl/${nomFichier(mois)}"

  /** Q1 : télécharge le parquet du mois dans data/raw/nyc_raw et renvoie son chemin local */
  def telechargerLocal(mois: String): Path = {
    val cible = Paths.get(RawDir, nomFichier(mois)).toAbsolutePath.normalize()

    // Si le fichier est déjà là, on ne le retélécharge pas
    if (Files.exists(cible)) {
      println(s"[Q1] Déjà présent : $cible")
      return cible
    }

    Files.createDirectories(cible.getParent)      // crée data/raw/nyc_raw si besoin

    val url = urlSource(mois)
    println(s"[Q1] Téléchargement de $url ...")
    val in = URI.create(url).toURL.openStream()   // flux de lecture vers le fichier distant
    try {
      Files.copy(in, cible, StandardCopyOption.REPLACE_EXISTING)  // écrit le flux sur le disque
    } finally {
      in.close()                                  // on ferme le flux même en cas d'erreur
    }

    println(f"[Q1] OK : $cible (${Files.size(cible) / 1e6}%.1f Mo)")
    cible
  }

  /** Session Spark configurée pour RustFS (servira aux étapes suivantes) */
  def creerSpark(): SparkSession = {
    val spark = SparkSession.builder()
      .appName("Exo1-Collecte")
      .master("local[*]")
      .config("fs.s3a.access.key", "rustfsadmin")
      .config("fs.s3a.secret.key", "rustfsadmin")
      .config("fs.s3a.endpoint", "http://localhost:9000/")
      .config("fs.s3a.path.style.access", "true")
      .config("fs.s3a.connection.ssl.enabled", "false")
      .config("fs.s3a.attempts.maximum", "1")
      .config("fs.s3a.connection.establish.timeout", "6000")
      .config("fs.s3a.connection.timeout", "5000")
      .getOrCreate()
    spark.sparkContext.setLogLevel("WARN")
    spark
  }

  def main(args: Array[String]): Unit = {
    // Le mois peut être passé en argument, sinon septembre 2026 par défaut
    val mois = if (args.nonEmpty) args(0) else "2026-09"

    telechargerLocal(mois)
  }
}
