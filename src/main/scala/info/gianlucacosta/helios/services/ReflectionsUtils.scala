package info.gianlucacosta.helios.services

import org.reflections.Reflections

import java.lang.reflect.Modifier

import scala.collection.JavaConversions._

object ReflectionsUtils {
  implicit class ReflectionsExtensions(self: Reflections) {
    /**
     * Returns instantiated services after discovering them.
     *
     * Non-abstract service classes will be instantiated using the default (no-args) constructor.
     *
     * @param serviceRootClass The root class (or interface) for the service
     * @tparam TService The generic service type
     * @return A list of instantiated services
     */
    def findServicesOfType[TService](
                                      serviceRootClass: Class[TService]
                                    ): List[TService] = {
      val noArgsCreator: Class[_ <: TService] => TService =
        serviceClass => serviceClass.newInstance()

      findServicesOfType(
        serviceRootClass,
        noArgsCreator
      )
    }

    /**
     * Returns instantiated services after discovering them.
     *
     * @param serviceRootClass The root class (or interface) for the service
     * @param serviceCreator   Function receiving a TService subclass and returning an instantiated TService.
     *                         It may also throw exceptions - other services won't be affected.
     * @tparam TService The generic service type
     * @return A list of instantiated services
     */
    def findServicesOfType[TService]( //TODO! Introduce class tag?
                                      serviceRootClass: Class[TService],
                                      serviceCreator: Class[_ <: TService] => TService
                                    ): List[TService] = {
      self
        .getSubTypesOf(serviceRootClass)
        .filter(potentialClass =>
          !Modifier.isAbstract(potentialClass.getModifiers) &&
            !potentialClass.isInterface
        )
        .map(serviceClass =>
          try {
            Some(serviceCreator(serviceClass))
          } catch {
            case ex: Exception =>
              ex.printStackTrace(System.err)
              None
          }
        )
        .filter(serviceOption =>
          serviceOption.isDefined
        )
        .map(_.get)
        .toList
    }
  }
}
