package info.gianlucacosta.helios.services

import org.reflections.Reflections

import info.gianlucacosta.helios.reflection.ClassOps._
import scala.collection.JavaConversions._
import scala.reflect.{ClassTag, classTag}

object ReflectionsOps {
  implicit class ReflectionsExtensions(self: Reflections) {
    /**
     * Returns instantiated services after discovering them.
     *
     * Non-abstract service classes will be instantiated using the default (no-args) constructor.
     *
     * @tparam TService The service base type.
     * @return A list of instantiated services.
     */
    def instantiateServicesOfType[TService: ClassTag]: Set[TService] = {
      val noArgsCreator: Class[_ <: TService] => TService =
        serviceClass => serviceClass.newInstance()

      instantiateServicesOfType(noArgsCreator)
    }

    /**
     * Returns instantiated services after discovering them.
     *
     * @param serviceCreator   Function receiving a TService subclass and returning an instantiated TService.
     *                         It may also throw exceptions - other services won't be affected.
     * @tparam TService The service base type.
     * @return A set of instantiated services.
     */
    def instantiateServicesOfType[TService : ClassTag](
                                  serviceCreator: Class[_ <: TService] => TService
                                    ): Set[TService] = {
      self
        .getSubTypesOf(
          classTag[TService]
            .runtimeClass
        )
        .filter(_.isConcrete)
        .map(serviceClass =>
          try {
            Some(
              serviceCreator(
                serviceClass.asInstanceOf[Class[TService]]
              )
            )
          } catch {
            case ex: Exception =>
              ex.printStackTrace(System.err)
              None
          }
        )
        .collect {
          case Some(serviceOption) =>
            serviceOption
        }
        .toSet
    }
  }
}
