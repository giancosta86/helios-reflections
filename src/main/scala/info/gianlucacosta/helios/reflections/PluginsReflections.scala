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
    * @param pluginsDirectoryOption an optional (flat) directory containing plugin JAR files
    *
    */
  def apply(internalRootPackage: Option[String] = None, pluginsDirectoryOption: Option[Path] = None): Reflections = {
    val externalJarFiles: List[Path] =
      pluginsDirectoryOption
        .map(externalDirectory => {
          if (Files.isDirectory(externalDirectory)) {
            Files
              .list(externalDirectory)
              .iterator()
              .toList
              .filter(_.endsWith(".jar"))
          } else
            Nil
        })
        .getOrElse(
          Nil
        )

    val reflectionsClassLoader = new URLClassLoader(
      externalJarFiles.map(_.toUri.toURL).toArray,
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
      configuration.addUrls(externalJarFiles.map(_.toUri.toURL): _*)

    new Reflections(configuration)
  }
}
