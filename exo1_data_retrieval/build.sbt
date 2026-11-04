ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.17"

// Options JVM nécessaires pour lancer Spark depuis sbt/IntelliJ (cf. remarque IllegalAccessError du sujet)
val sparkJavaOptions = Seq(
  "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED",
  "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
  "--add-opens=java.base/java.nio=ALL-UNNAMED",
  "--add-opens=java.base/java.lang=ALL-UNNAMED",
  "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
  "--add-opens=java.base/java.util=ALL-UNNAMED"
)

lazy val root = (project in file("."))
  .settings(
    name := "ex01_data_retrieval",
    run / fork := true,
    run / javaOptions ++= sparkJavaOptions,
    Test / fork := true,
    Test / javaOptions ++= sparkJavaOptions
  )

// https://mvnrepository.com/artifact/org.apache.spark/spark-core
libraryDependencies += "org.apache.spark" %% "spark-core" % "4.2.0"
// https://mvnrepository.com/artifact/org.apache.spark/spark-sql
libraryDependencies += "org.apache.spark" %% "spark-sql" % "4.2.0"
// Source: https://mvnrepository.com/artifact/org.apache.spark/spark-hadoop-cloud
libraryDependencies += "org.apache.spark" %% "spark-hadoop-cloud" % "4.2.0"
// Tests unitaires
libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test
