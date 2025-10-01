package com.oracle.javafx.scenebuilder.kit.library.plugins;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class PluginFinder {
  private final String pluginPath;

  private PluginFinder(String pluginPath) {
    this.pluginPath = pluginPath;
    checkIfNeedToCreatePluginFolder();
    load();
  }

  public static void start(String pluginPath) {
    new PluginFinder(pluginPath);
  }

  private void checkIfNeedToCreatePluginFolder() {
    Path path = Paths.get(pluginPath);
    if (!Files.exists(path)) {
      try {
        Files.createDirectories(path);
      } catch (Exception e) {

      }
    }
  }

  private void load() {
    Path path = Path.of(pluginPath);
    try (DirectoryStream<Path> stream = Files.newDirectoryStream(path, "*.jar")) {
      List<URL> jarUrls = new ArrayList<>();

      stream.forEach(jarPath -> {
        try {
          jarUrls.add(jarPath.toUri().toURL());
        } catch (MalformedURLException e) {
          throw new RuntimeException(e);
        }
      });
      URLClassLoader classLoader = new URLClassLoader(jarUrls.toArray(new URL[0]),
          this.getClass().getClassLoader());
      Thread.currentThread().setContextClassLoader(classLoader);

    } catch (Exception e) {

    }
  }
}
