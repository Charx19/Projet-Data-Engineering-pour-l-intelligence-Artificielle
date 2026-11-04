package fr.cytech.integration

import org.apache.hadoop.fs.{FileSystem, Path}
import org.apache.hadoop.io.IOUtils
import org.apache.spark.sql.SparkSession

import java.io.InputStream
import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.nio.file.{Files, Paths, StandardCopyOption, Path => JPath}
import java.time.Duration

/**
 * Exercice 1 : collecte des données des taxis jaunes de New York vers le Data Lake (RustFS).
 *
 * Trois modes, correspondant aux trois questions du sujet :
 *   - `download` : (Q1) télécharge le parquet du mois dans data/raw
 *   - `upload`   : (Q2) envoie le fichier local de data/raw/nyc_raw vers s3a://taxi-datalake/nyc_raw/
 *   - `direct`   : (Q3) télécharge directement depuis le site NYC vers RustFS, sans passer par le disque
 *
 * Usage : sbt "run <download|upload|direct> [AAAA-MM]"     (défaut : direct 2026-09)
 */
object Main {

  val BaseUrl   = "https://d37ci6vzurychx.cloudfront.net/trip-data"
  val TaxiType  = "yellow"
  val RawPrefix = "nyc_raw"

  private val MonthPattern = """^\d{4}-(0[1-9]|1[0-2])$""".r
  private val Modes        = Set("download", "upload", "direct")

  // Configuration (surchargeable par variables d'environnement)
  val endpoint: String  = sys.env.getOrElse("S3_ENDPOINT", "http://localhost:9000")
  val accessKey: String = sys.env.getOrElse("S3_ACCESS_KEY", "rustfsadmin")
  val secretKey: String = sys.env.getOrElse("S3_SECRET_KEY", "rustfsadmin")
  val bucket: String    = sys.env.getOrElse("S3_BUCKET", "taxi-datalake")
  val rawDir: String    = sys.env.getOrElse("RAW_DIR", "../data/raw/nyc_raw")

  // ---------- Fonctions pures (testées dans MainSpec) ----------

  def validateMonth(month: String): String = month match {
    case MonthPattern(_) => month
    case _ => throw new IllegalArgumentException(s"Mois invalide '$month' : format attendu AAAA-MM (ex. 2025-01)")
  }

  def fileName(month: String): String = s"${TaxiType}_tripdata_${validateMonth(month)}.parquet"

  def sourceUrl(month: String): String = s"$BaseUrl/${fileName(month)}"

  def lakePath(bucket: String, month: String): String = s"s3a://$bucket/$RawPrefix/${fileName(month)}"

  def parseArgs(args: Array[String]): (String, String) = {
    val mode  = args.headOption.getOrElse("direct")
    val month = if (args.length > 1) args(1) else "2026-09"
    require(Modes.contains(mode), s"Mode inconnu '$mode' : choisir parmi ${Modes.mkString(", ")}")
    (mode, validateMonth(month))
  }

  // ---------- Entrées / sorties ----------

  /** Ouvre un flux HTTP sur l'URL ; échoue si le statut n'est pas 200 (ex. mois pas encore publié). */
  def openHttp(url: String): InputStream = {
    val client = HttpClient.newBuilder()
      .followRedirects(HttpClient.Redirect.NORMAL)
      .connectTimeout(Duration.ofSeconds(30))
      .build()
    val request = HttpRequest.newBuilder(URI.create(url))
      .header("User-Agent", "Mozilla/5.0 (CY Tech Big Data project)")
      .GET()
      .build()
    val response = client.send(request, HttpResponse.BodyHandlers.ofInputStream())
    if (response.statusCode() != 200) {
      response.body().close()
      throw new RuntimeException(s"HTTP ${response.statusCode()} en téléchargeant $url")
    }
    response.body()
  }

  /** Q1 : télécharge le parquet dans data/raw/nyc_raw (écriture dans un .part puis renommage, pour ne jamais laisser de fichier tronqué). */
  def downloadToLocal(month: String): JPath = {
    val target = Paths.get(rawDir, fileName(month)).toAbsolutePath.normalize()
    if (Files.exists(target) && Files.size(target) > 0) {
      println(s"[download] Déjà présent : $target")
      return target
    }
    Files.createDirectories(target.getParent)
    val tmp = target.resolveSibling(target.getFileName.toString + ".part")
    val url = sourceUrl(month)
    println(s"[download] $url -> $target")
    val in = openHttp(url)
    try Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING)
    finally in.close()
    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING)
    println(f"[download] OK (${Files.size(target) / 1e6}%.1f Mo)")
    target
  }

  /** Q2 : upload du fichier local vers RustFS. */
  def uploadLocal(fs: FileSystem, month: String): Path = {
    val local = Paths.get(rawDir, fileName(month)).toAbsolutePath.normalize()
    require(Files.exists(local), s"Fichier local introuvable : $local (lancer d'abord le mode 'download')")
    val dest = new Path(lakePath(bucket, month))
    println(s"[upload] $local -> $dest")
    fs.copyFromLocalFile(false, true, new Path(local.toUri), dest)
    dest
  }

  /** Q3 : streaming direct site NYC -> RustFS, sans fichier intermédiaire. */
  def streamToLake(fs: FileSystem, month: String): Path = {
    val url  = sourceUrl(month)
    val dest = new Path(lakePath(bucket, month))
    println(s"[direct] $url -> $dest")
    val in  = openHttp(url)
    val out = fs.create(dest, true)
    IOUtils.copyBytes(in, out, 8 * 1024 * 1024, true) // ferme in et out
    dest
  }

  def buildSpark(): SparkSession =
    SparkSession.builder()
      .appName("NYC Taxi - Ex1 Collecte")
      .master(sys.env.getOrElse("SPARK_MASTER", "local[*]"))
      .config("spark.hadoop.fs.s3a.endpoint", endpoint)
      .config("spark.hadoop.fs.s3a.access.key", accessKey)
      .config("spark.hadoop.fs.s3a.secret.key", secretKey)
      .config("spark.hadoop.fs.s3a.path.style.access", "true")
      .config("spark.hadoop.fs.s3a.connection.ssl.enabled", "false")
      .config("spark.hadoop.fs.s3a.impl", "org.apache.hadoop.fs.s3a.S3AFileSystem")
      .config("spark.hadoop.fs.s3a.aws.credentials.provider",
        "org.apache.hadoop.fs.s3a.SimpleAWSCredentialsProvider")
      .getOrCreate()

  def main(args: Array[String]): Unit = {
    val (mode, month) = parseArgs(args)

    if (mode == "download") {
      downloadToLocal(month)
      return
    }

    val spark = buildSpark()
    spark.sparkContext.setLogLevel("WARN")
    try {
      val fs = FileSystem.get(new URI(s"s3a://$bucket"), spark.sparkContext.hadoopConfiguration)
      val dest = mode match {
        case "upload" => uploadLocal(fs, month)
        case "direct" => streamToLake(fs, month)
      }
      // Vérification : le fichier est bien dans le lac et lisible en tant que parquet
      val size = fs.getFileStatus(dest).getLen
      val rows = spark.read.parquet(dest.toString).count()
      println(f"[ok] $dest : ${size / 1e6}%.1f Mo, $rows lignes")
    } finally {
      spark.stop()
    }
  }
}
