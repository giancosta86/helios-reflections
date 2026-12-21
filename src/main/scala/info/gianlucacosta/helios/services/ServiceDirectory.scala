package info.gianlucacosta.helios.services

import info.gianlucacosta.helios.files.JarDirectoryWatcher
import info.gianlucacosta.helios.reflections.PluginsReflections
import info.gianlucacosta.helios.services.ReflectionsUtils.ReflectionsExtensions

import java.nio.file.Path
import java.time.Duration

class ServiceDirectory[TService](
                                  serviceRootClass: Class[TService],
                                  directory: Path,
                                  pollInterval: Duration,
                                  internalRootPackage: Option[String] = None
                                ) {
  private var _services: List[TService] =
    Nil

  def services: List[TService] =
    _services

  private def refreshServices(jarFiles: List[Path]): Unit = {
    _services =
      PluginsReflections(
        internalRootPackage,
        jarFiles
      )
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
