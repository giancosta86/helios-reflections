package info.gianlucacosta.helios.reflections

import org.reflections.Reflections
import org.reflections.util.{ClasspathHelper, ConfigurationBuilder}

import java.net.URLClassLoader
import java.nio.file.{Files, Path}
import scala.collection.JavaConversions._


object PluginsReflections {
  /**
    * Creates a Reflections object for:
    *
    * @param internalRootPackage    The given root package, which is considered <i>internal</i> - that is,
    *                               available even when the plugins directory is missing or with no files
    * @param jarFiles an optional list of plugin JAR files
    *
    */
  def apply(internalRootPackage: Option[String] = None, jarFiles: List[Path] = Nil): Reflections = {
    val reflectionsClassLoader = new URLClassLoader(
      jarFiles.map(_.toUri.toURL).toArray,
      getClass.getClassLoader
    )

    var configuration =
      new ConfigurationBuilder()
        .addClassLoader(reflectionsClassLoader)

    internalRootPackage.foreach(internalRootPackage => {
        configuration =
          configuration.addUrls(ClasspathHelper.forPackage(internalRootPackage))
      }
    )

    configuration =
      configuration.addUrls(jarFiles.map(_.toUri.toURL): _*)

    new Reflections(configuration)
  }
}
