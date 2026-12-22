package info.gianlucacosta.helios.reflections

import org.reflections.Reflections
import org.reflections.util.ConfigurationBuilder

import java.net.URLClassLoader

object ClassLoaderUtils {
  implicit class ClassLoaderExtensions(self: URLClassLoader) {
    def createReflections(): Reflections = {
      val configuration =
        new ConfigurationBuilder()
          .addUrls(self.getURLs:_*)
          .addClassLoader(self)

      new Reflections(configuration)
    }
  }
}
