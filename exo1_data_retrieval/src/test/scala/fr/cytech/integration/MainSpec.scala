package fr.cytech.integration

import org.scalatest.funsuite.AnyFunSuite

class MainSpec extends AnyFunSuite {

  test("validateMonth accepte AAAA-MM") {
    assert(Main.validateMonth("2025-01") == "2025-01")
    assert(Main.validateMonth("2024-12") == "2024-12")
  }

  test("validateMonth rejette les formats invalides") {
    Seq("2025-13", "2025-00", "2025-1", "25-01", "janvier", "").foreach { m =>
      intercept[IllegalArgumentException](Main.validateMonth(m))
    }
  }

  test("fileName et sourceUrl suivent la convention NYC TLC") {
    assert(Main.fileName("2025-01") == "yellow_tripdata_2025-01.parquet")
    assert(Main.sourceUrl("2025-01") ==
      "https://d37ci6vzurychx.cloudfront.net/trip-data/yellow_tripdata_2025-01.parquet")
  }

  test("lakePath place le fichier dans nyc_raw") {
    assert(Main.lakePath("taxi-datalake", "2025-01") == "s3a://taxi-datalake/nyc_raw/yellow_tripdata_2025-01.parquet")
  }

  test("parseArgs : valeurs par défaut et erreurs") {
    assert(Main.parseArgs(Array.empty) == ("direct", "2026-09"))
    assert(Main.parseArgs(Array("upload", "2024-06")) == ("upload", "2024-06"))
    intercept[IllegalArgumentException](Main.parseArgs(Array("foo")))
  }
}
