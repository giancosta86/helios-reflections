package info.gianlucacosta.helios.services

import info.gianlucacosta.helios.files.JarDirectoryWatcher
import info.gianlucacosta.helios.reflections.ClassLoaderBuilder
import info.gianlucacosta.helios.reflections.ClassLoaderUtils.ClassLoaderExtensions
import info.gianlucacosta.helios.services.ReflectionsUtils.ReflectionsExtensions

import java.net.{URL, URLClassLoader}
import java.nio.file.Path
import java.time.Duration

class ServiceDirectory[TService](
                                  serviceRootClass: Class[TService],
                                  directory: Path,
                                  pollInterval: Duration,
                                  internalRootPackage: Option[String] = None
                                ) {
  private var _classLoader: URLClassLoader =
    new URLClassLoader(Array[URL]())

  def classLoader: URLClassLoader =
    _classLoader

  private var _services: List[TService] =
    Nil

  def services: List[TService] =
    _services

  private def refreshServices(jarFiles: List[Path]): Unit = {

    val classLoaderBuilder =
      new ClassLoaderBuilder()

    internalRootPackage
      .foreach(classLoaderBuilder.addPackage)

    jarFiles
      .foreach(classLoaderBuilder.addJarFile)

    _classLoader =
      classLoaderBuilder.build()

    _services =
      _classLoader
        .createReflections()
        .findServicesOfType[TService](serviceRootClass)
  }

  refreshServices(Nil)

  new JarDirectoryWatcher(
    directory,
    pollInterval
  ) {
    start()

    override protected def onListChanged(updatedJarFiles: List[Path]): Unit =
      refreshServices(updatedJarFiles)
  }
}
