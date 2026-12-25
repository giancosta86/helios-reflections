package info.gianlucacosta.helios.services

import info.gianlucacosta.helios.files.JarDirectoryWatcher
import info.gianlucacosta.helios.reflections.ClassLoaderBuilder
import info.gianlucacosta.helios.reflections.ClassLoaderOps.ClassLoaderExtensions
import info.gianlucacosta.helios.services.ReflectionsOps.ReflectionsExtensions
import org.reflections.Reflections

import java.net.{URL, URLClassLoader}
import java.nio.file.Path
import java.time.Duration
import scala.reflect.{ClassTag, classTag}

class ServiceDirectory(
                                  directory: Path,
                                  pollInterval: Duration,
                                  internalRootPackage: Option[String] = None
                                ) {
  private var _classLoader: URLClassLoader =
    new URLClassLoader(Array[URL]())

  def classLoader: URLClassLoader =
    _classLoader

  private var reflections: Option[Reflections] =
    None

  private var servicesByBaseClass: Map[Class[_], Set[_ <: AnyRef]] =
    Map()

  def servicesOfType[TService <: AnyRef : ClassTag]: Set[TService] = {
    val serviceBaseClass: Class[_] =
      classTag[TService]
        .runtimeClass

    if (servicesByBaseClass.contains(serviceBaseClass)) {
      servicesByBaseClass(serviceBaseClass)
        .map(_.asInstanceOf[TService])
    } else {
      val services =
        reflections
          .map(
            _.instantiateServicesOfType[TService]
          )
          .getOrElse(Set())

      servicesByBaseClass +=
          serviceBaseClass -> services

      services
    }
  }

  private def refreshServices(jarFiles: List[Path]): Unit = {
    val classLoaderBuilder =
      new ClassLoaderBuilder()

    internalRootPackage
      .foreach(classLoaderBuilder.addPackage)

    jarFiles
      .foreach(classLoaderBuilder.addJarFile)

    _classLoader =
      classLoaderBuilder.build()

    reflections =
      Some(
        _classLoader
          .createReflections()
      )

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
