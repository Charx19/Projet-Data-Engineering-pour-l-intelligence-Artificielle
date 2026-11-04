import org.apache.spark.sql.SparkSession

object Main extends App {

  // 1. Création de la session Spark, configurée pour parler à RustFS (protocole S3)
  val spark = SparkSession.builder()
    .appName("Exo1-TestConnexion")
    .master("local[*]")                                    // Spark tourne sur ton Mac, avec tous les cœurs
    .config("fs.s3a.access.key", "rustfsadmin")            // identifiant RustFS
    .config("fs.s3a.secret.key", "rustfsadmin")            // mot de passe RustFS
    .config("fs.s3a.endpoint", "http://localhost:9000/")   // l'API S3 de RustFS (port 9000, pas 9001)
    .config("fs.s3a.path.style.access", "true")            // URL du type localhost:9000/bucket (obligatoire hors AWS)
    .config("fs.s3a.connection.ssl.enabled", "false")      // pas de HTTPS en local
    .config("fs.s3a.attempts.maximum", "1")
    .config("fs.s3a.connection.establish.timeout", "6000")
    .config("fs.s3a.connection.timeout", "5000")
    .getOrCreate()

  spark.sparkContext.setLogLevel("WARN")                   // moins de logs dans la console

  // 2. Test : on écrit 5 lignes (0 à 4) dans RustFS, puis on les relit
  spark.range(5).write.mode("overwrite").parquet("s3a://taxi-datalake/test/")
  val nb = spark.read.parquet("s3a://taxi-datalake/test/").count()
  println(s"Nombre de lignes relues depuis RustFS : $nb")

  import org.apache.spark.sql.functions.input_file_name
  spark.read.parquet("s3a://taxi-datalake/test/").groupBy(input_file_name()).count().show(false)
  spark.stop()
}
