package info.gianlucacosta.helios.services

import info.gianlucacosta.helios.files.JarDirectoryWatcher
import info.gianlucacosta.helios.reflections.ClassLoaderBuilder
import info.gianlucacosta.helios.reflections.ClassLoaderOps.ClassLoaderExtensions
import info.gianlucacosta.helios.services.ReflectionsOps.ReflectionsExtensions
import org.reflections.Reflections

import java.net.URLClassLoader
import java.nio.file.Path
import java.time.Duration
import scala.reflect.{ClassTag, classTag}

class ServiceDirectory(
                                  directory: Path,
                                  pollInterval: Duration,
                                  internalRootPackage: Option[String] = None
                                ) {
  private val lock =
    new Object

  private var _classLoader: URLClassLoader =
    new ClassLoaderBuilder()
      .addOptionalPackage(internalRootPackage)
      .build()

  def classLoader: URLClassLoader =
    lock.synchronized {
      _classLoader
    }

  private var reflections: Reflections =
    _classLoader.createReflections()

  private var servicesByBaseClass: Map[Class[_], Set[_ <: AnyRef]] =
    Map()

  def servicesOfType[TService <: AnyRef : ClassTag]: Set[TService] =
    lock.synchronized {
      val serviceBaseClass: Class[_] =
        classTag[TService]
          .runtimeClass

      if (servicesByBaseClass.contains(serviceBaseClass)) {
        servicesByBaseClass(serviceBaseClass)
          .map(_.asInstanceOf[TService])
      } else {
        val services =
          reflections
            .instantiateServicesOfType[TService]

        servicesByBaseClass +=
          serviceBaseClass -> services

        services
      }
    }

  private def refreshServices(jarFiles: List[Path]): Unit =
    lock.synchronized {
      _classLoader =
        new ClassLoaderBuilder()
          .addOptionalPackage(internalRootPackage)
          .addJarFiles(jarFiles:_*)
          .build()

      reflections =
        _classLoader
          .createReflections()

      servicesByBaseClass =
        Map()
    }

  new JarDirectoryWatcher(
    directory,
    pollInterval
  ) {
    start()

    override protected def onListChanged(updatedJarFiles: List[Path]): Unit =
      refreshServices(updatedJarFiles)
  }
}
