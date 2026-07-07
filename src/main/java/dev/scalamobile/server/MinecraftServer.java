package dev.scalamobile.server;

import java.io.*;

public class MinecraftServer {
    private final String memory;
    public MinecraftServer(String memory) {
        this.memory = memory;
    }
    public Process startServer() throws IOException {

        ProcessBuilder builder = new ProcessBuilder(
                "java",
                "-Xmx" + memory,
                "-jar",
                "server.jar",
                "nogui"
        );
        builder.directory(
                new File("server")
        );
        builder.redirectErrorStream(true);
        return builder.start();
    }
}