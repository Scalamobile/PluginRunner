# PluginRunner

PluginRunner is a Maven plugin designed to simplify Minecraft plugin development by automatically creating and managing a test server environment.

No more manually copying your compiled plugin JAR into a local server every time you want to test a change. PluginRunner handles the setup for you.

## Features

* Automatically downloads a Minecraft server
* Supports different server software (Paper, etc.)
* Automatically copies your compiled plugin JAR into the `plugins` folder
* Creates and manages the server environment
* Accepts the Minecraft EULA automatically
* Provides an interactive server console
* Allows sending commands directly from Maven
* Designed for fast Minecraft plugin development workflows

## Installation

Add PluginRunner to your Maven project:

```xml
<plugin>
    <groupId>dev.scalamobile</groupId>
    <artifactId>PluginRunner</artifactId>
    <version>1.0</version>
</plugin>
```

## Usage

### Start a test server

First, build your plugin:

```bash
mvn package
```

Then start the server:

```bash
mvn pluginrunner:startwithoutpackage
```

PluginRunner will:

1. Download the configured Minecraft server
2. Create the server directory
3. Accept the EULA (if enabled)
4. Copy your plugin JAR
5. Start the server
6. Attach the console

## Configuration

You can configure PluginRunner in your `pom.xml`:

```xml
<plugin>
    <groupId>dev.scalamobile</groupId>
    <artifactId>PluginRunner</artifactId>
    <version>1.0</version>

    <configuration>
        <serverVersion>1.21.11</serverVersion>
        <software>paper</software>
        <memory>2G</memory>
        <acceptEula>true</acceptEula>
    </configuration>
</plugin>
```

## Example Workflow

Instead of:

```
Build plugin
↓
Find JAR
↓
Copy JAR to server/plugins
↓
Restart server
↓
Test changes
```

You can simply do:

```bash
mvn package
mvn pluginrunner:startwithoutpackage
```

## Supported Servers

Currently supported:

* Everything that [this website](https://mcjarfiles.com) supports.

## Requirements

* Java 21+
* Maven 3.9+
* A Minecraft plugin project

## Development

Clone the repository:

```bash
git clone https://github.com/USERNAME/PluginRunner.git
```

Build the project:

```bash
mvn clean package
```

Install locally:

```bash
mvn install
```

## License

This project is licensed under the MIT License.

## Author

Created by Scalamobile.

---

If you find a bug or have a feature request, feel free to open an issue.
