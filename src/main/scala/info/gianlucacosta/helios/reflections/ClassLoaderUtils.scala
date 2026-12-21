package info.gianlucacosta.helios.reflections

import org.reflections.Reflections
import org.reflections.util.ConfigurationBuilder

object ClassLoaderUtils {
  implicit class ClassLoaderExtensions(self: ClassLoader) {
    def createReflections(): Reflections = {
      val configuration =
        new ConfigurationBuilder()
          .addClassLoader(self)

      new Reflections(configuration)
    }
  }
}
