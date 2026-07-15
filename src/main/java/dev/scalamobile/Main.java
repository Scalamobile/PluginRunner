package dev.scalamobile;

import dev.scalamobile.download.ServerDownloader;
import dev.scalamobile.server.MinecraftServer;
import dev.scalamobile.server.ServerConsole;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

@Mojo(
        name = "run",
        defaultPhase = LifecyclePhase.PACKAGE,
        requiresOnline = true
)
public class Main extends AbstractMojo {

    @Parameter(defaultValue = "1.21.11")
    private String serverVersion;

    @Parameter(defaultValue = "paper")
    private String software;

    @Parameter(defaultValue = "2G")
    private String memory;

    @Parameter(defaultValue = "false")
    private boolean acceptEula;

    @Parameter(defaultValue = "false")
    private boolean forceDownload;

    @Parameter(defaultValue = "true")
    private boolean onlineMode;

    @Parameter(
            defaultValue = "${project}",
            readonly = true,
            required = true
    )
    private MavenProject project;


    @Override
    public void execute() throws MojoExecutionException {

        getLog().info("Preparing server...");

        // Download server jar
        new ServerDownloader()
                .downloadServer(
                        getLog(),
                        forceDownload,
                        software,
                        serverVersion
                );


        createEula();
        setOnlineMode(onlineMode);

        File pluginJar = project.getArtifact().getFile();

        if (pluginJar == null) {
            throw new MojoExecutionException(
                    "Plugin jar not found. Run package before starting server."
            );
        }
        Path pluginsFolder = Paths.get("server/plugins");
        try {
            Files.createDirectories(pluginsFolder);
            Files.copy(
                    pluginJar.toPath(),
                    pluginsFolder.resolve(pluginJar.getName()),
                    StandardCopyOption.REPLACE_EXISTING
            );
            getLog().info(
                    "Plugin copied: " + pluginJar.getName()
            );

            MinecraftServer minecraftServer = new MinecraftServer(memory);
            Process serverProcess =
                    minecraftServer.startServer();
            getLog().info(
                    "Minecraft server started. PID: "
                            + serverProcess.pid()
            );
            ServerConsole console = new ServerConsole(serverProcess);
            console.attachConsole();
            console.startInteractiveConsole();
            serverProcess.waitFor();
            getLog().info("Server stopped");
        } catch (IOException | InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new MojoExecutionException(
                    "Could not start Minecraft server",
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