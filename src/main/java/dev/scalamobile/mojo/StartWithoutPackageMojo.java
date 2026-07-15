package dev.scalamobile.mojo;

import dev.scalamobile.download.ServerDownloader;
import dev.scalamobile.server.MinecraftServer;
import dev.scalamobile.server.ServerConsole;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

@Mojo(name = "startwithoutpackage")
public class StartWithoutPackageMojo extends AbstractMojo {
    @Parameter(defaultValue = "paper")
    private String software;
    @Parameter(defaultValue = "1.21.11")
    private String serverVersion;
    @Parameter(defaultValue = "2G")
    private String memory;
    @Parameter(defaultValue = "${project}", readonly = true)
    private MavenProject project;
    @Parameter(defaultValue = "false")
    private boolean acceptEula;
    @Parameter(defaultValue = "true")
    private boolean onlineMode;




    @Override
    public void execute() throws MojoExecutionException {
        try {
            getLog().info("Starting Serveruneer...");
            new ServerDownloader()
                    .downloadServer(
                            getLog(),
                            false,
                            software,
                            serverVersion
                    );
            createEula();
            setOnlineMode(onlineMode);
            File pluginJar = findPluginJar();
            Path plugins =
                    Paths.get("server/plugins");

            Files.createDirectories(plugins);

            Files.copy(
                    pluginJar.toPath(),
                    plugins.resolve(pluginJar.getName()),
                    StandardCopyOption.REPLACE_EXISTING
            );

            getLog().info(
                    "Loaded plugin: "
                            + pluginJar.getName()
            );


            Process process =
                    new MinecraftServer(memory)
                            .startServer();

            ServerConsole console =
                    new ServerConsole(process);

            console.attachConsole();
            console.startInteractiveConsole();

            process.waitFor();

        } catch (Exception e) {

            throw new MojoExecutionException(
                    "Could not start server",
                    e
            );

        }
    }

    private void createEula() throws MojoExecutionException {
        if (!acceptEula) {
            throw new MojoExecutionException(
                    "You MUST accept the EULA to continue"
            );
        }
        Path eula = Paths.get("server/eula.txt");
        try {
            Files.createDirectories(eula.getParent());
            try (PrintWriter writer =
                         new PrintWriter(
                                 Files.newBufferedWriter(
                                         eula,
                                         StandardCharsets.UTF_8
                                 )
                         )) {
                writer.println("eula=true");
            }
            getLog().info(
                    "EULA accepted"
            );
        } catch (IOException e) {
            throw new MojoExecutionException(
                    "Could not create eula.txt",
                    e
            );
        }
    }

    private File findPluginJar()
            throws MojoExecutionException {

        File target =
                new File(
                        project.getBuild().getDirectory()
                );

        File[] jars =
                target.listFiles(
                        file ->
                                file.getName().endsWith(".jar")
                );

        if (jars == null || jars.length == 0) {
            throw new MojoExecutionException(
                    "No plugin jar found in target/. Run mvn package first."
            );
        }
        return jars[0];
    }
    private void setOnlineMode(boolean onlineMode) throws MojoExecutionException {
        Path serverProperties = Paths.get("server/server.properties");
        try {
            Files.createDirectories(serverProperties.getParent());
            try (PrintWriter writer =
                         new PrintWriter(
                                 Files.newBufferedWriter(
                                         serverProperties,
                                         StandardCharsets.UTF_8
                                 )
                         )) {
                writer.println("online-mode=" +  onlineMode);

            }
            getLog().info(
                    "EULA accepted"
            );
        } catch (IOException e) {
            throw new MojoExecutionException(
                    "Could not create server.properties",
                    e
            );
        }
    }
}
