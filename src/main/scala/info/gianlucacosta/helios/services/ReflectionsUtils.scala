package info.gianlucacosta.helios.services

import org.reflections.Reflections

import java.lang.reflect.Modifier
import scala.collection.JavaConversions._
import scala.reflect.{ClassTag, classTag}

object ReflectionsUtils {
  implicit class ReflectionsExtensions(self: Reflections) {
    /**
     * Returns instantiated services after discovering them.
     *
     * Non-abstract service classes will be instantiated using the default (no-args) constructor.
     *
     * @tparam TService The generic service type
     * @return A list of instantiated services
     */
    def servicesOfType[TService: ClassTag]: List[TService] = {
      val noArgsCreator: Class[_ <: TService] => TService =
        serviceClass => serviceClass.newInstance()

      servicesOfType(noArgsCreator)
    }

    /**
     * Returns instantiated services after discovering them.
     *
     * @param serviceCreator   Function receiving a TService subclass and returning an instantiated TService.
     *                         It may also throw exceptions - other services won't be affected.
     * @tparam TService The generic service type
     * @return A list of instantiated services
     */
    def servicesOfType[TService : ClassTag](
                                  serviceCreator: Class[_ <: TService] => TService
                                    ): List[TService] = {
      self
        .getSubTypesOf(
          classTag[TService]
            .runtimeClass
        )
        .filter(potentialClass =>
          !Modifier.isAbstract(potentialClass.getModifiers) &&
            !potentialClass.isInterface
        )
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
        .filter(serviceOption =>
          serviceOption.isDefined
        )
        .map(_.get)
        .toList
    }
  }
}
