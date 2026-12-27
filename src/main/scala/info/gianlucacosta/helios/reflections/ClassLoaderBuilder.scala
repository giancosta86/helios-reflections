package info.gianlucacosta.helios.reflections

import org.reflections.util.ClasspathHelper
import collection.JavaConversions._
import java.net.{URL, URLClassLoader}
import java.nio.file.Path

class ClassLoaderBuilder {
  private var packages: List[String] =
    Nil

  private var jarFiles: List[Path] =
    Nil

  def addPackages(packages: String*): this.type = {
    this.packages ++=
      packages

    this
  }

  def addOptionalPackage(packageOption: Option[String]): this.type =
    addPackages(packageOption.toSeq:_*)

  def addJarFiles(jarFiles: Path*): this.type = {
    this.jarFiles ++=
      jarFiles

    this
  }

  def build(): URLClassLoader = {
    val packageUrls: List[URL] =
      packages
        .flatMap(
          ClasspathHelper.forPackage(_)
        )

    val jarUrls =
      jarFiles.map(_.toUri.toURL)

    new URLClassLoader(
      (packageUrls ++ jarUrls)
        .toArray
    )
  }
}
