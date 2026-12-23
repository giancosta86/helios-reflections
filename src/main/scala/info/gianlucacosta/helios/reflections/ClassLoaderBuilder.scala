package info.gianlucacosta.helios.reflections

import org.reflections.util.ClasspathHelper

import java.net.{URL, URLClassLoader}
import java.nio.file.Path
import scala.collection.JavaConversions._

class ClassLoaderBuilder {
  private var packages: List[String] =
    Nil

  private var jarFiles: List[Path] =
    Nil

  def addPackage(packageName: String): Unit = {
    packages :+=
      packageName
  }

  def addJarFile(jarFile: Path): Unit = {
    jarFiles :+=
      jarFile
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
