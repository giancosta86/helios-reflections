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
  def apply(internalRootPackage: String, pluginsDirectoryOption: Option[Path]): Reflections = {
    val externalJarFiles: Array[Path] =
      pluginsDirectoryOption
        .map(externalDirectory => {
          if (Files.isDirectory(externalDirectory)) {
            Files
              .list(externalDirectory)
              .iterator()
              .toArray
              .filter(_.endsWith(".jar"))
          } else
            Array[Path]()
        })
        .getOrElse(
          Array[Path]()
        )

    val reflectionsClassLoader = new URLClassLoader(
      externalJarFiles.map(_.toUri.toURL),
      getClass.getClassLoader
    )

    val configuration =
      new ConfigurationBuilder()
        .addClassLoader(reflectionsClassLoader)
        .addUrls(ClasspathHelper.forPackage(internalRootPackage))
        .addUrls(externalJarFiles.map(_.toUri.toURL): _*)

    new Reflections(configuration)
  }
}
