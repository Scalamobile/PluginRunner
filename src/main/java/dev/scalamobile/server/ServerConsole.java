package dev.scalamobile.server;

import java.io.*;

public class ServerConsole {

    private final Process process;
    private BufferedWriter writer;


    public ServerConsole(Process process) {
        this.process = process;

        this.writer = new BufferedWriter(
                new OutputStreamWriter(
                        process.getOutputStream()
                )
        );
    }
    public void attachConsole() {

        Thread outputThread = new Thread(() -> {

            try (
                    BufferedReader reader =
                            new BufferedReader(
                                    new InputStreamReader(
                                            process.getInputStream()
                                    )
                            )
            ) {

                String line;

                while ((line = reader.readLine()) != null) {
                    System.out.println("[SERVER] " + line);
                }

            } catch (IOException e) {
                e.printStackTrace();
            }

        });
        outputThread.setDaemon(false);
        outputThread.start();
    }
    public void sendCommand(String command) {

        try {

            writer.write(command);
            writer.newLine();
            writer.flush();

        } catch (IOException e) {

            throw new RuntimeException(
                    "Could not send command to server",
                    e
            );
        }
    }
    public void stopServer() {
        sendCommand("stop");
    }

    public void startInteractiveConsole() {
        Thread inputThread = new Thread(() -> {
            try (
                    BufferedReader reader =
                            new BufferedReader(
                                    new InputStreamReader(
                                            System.in
                                    )
                            )
            ) {
                String command;
                while ((command = reader.readLine()) != null) {

                    sendCommand(command);

                }
            } catch (IOException e) {

                e.printStackTrace();

            }
        });
        inputThread.setDaemon(false);
        inputThread.start();
    }
}