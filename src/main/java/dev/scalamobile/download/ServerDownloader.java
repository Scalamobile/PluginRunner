package dev.scalamobile.download;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.logging.Log;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ServerDownloader {
    public void downloadServer(Log log, boolean forceDownload, String software, String serverVersion) throws MojoExecutionException {

        Path folder = Paths.get("server");
        Path jar = folder.resolve("server.jar");

        try {
            Files.createDirectories(folder);

            if (Files.exists(jar) && !forceDownload) {
                log.info("Server jar already exists.");
                return;
            }

            String url = "https://mcjarfiles.com/api/get-jar/servers/"
                    + software + "/" + serverVersion;

            log.info("Downloading from " + url);

            try (InputStream in = URI.create(url).toURL().openStream()) {
                Files.copy(in, jar, StandardCopyOption.REPLACE_EXISTING);
            }

            log.info("Server downloaded!");

        } catch (IOException e) {
            throw new MojoExecutionException(
                    "Could not download Minecraft server",
                    e
            );
        }
    }
}
