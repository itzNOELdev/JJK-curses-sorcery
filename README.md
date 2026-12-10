### Development

Jujutsu Kaisen targets Minecraft 26.3 with NeoForge 26.3.0.119. Install a
Java 25 JDK and set `JAVA_HOME` to it. Use the checked-in Gradle 9.2.1
wrapper (`gradlew.bat` on Windows). ModDevGradle configures the 26.3
development environment with GeckoLib 5.5.7 and Curios 17.0.2+26.3.

- `./gradlew build` compiles the mod and writes the distributable JAR to
  `build/libs/`.
- `./gradlew runClient` starts the development client in `run/26.3/client/`.
- `./gradlew runServer` starts the dedicated development server in
  `run/26.3/server/`.
- `./gradlew runGameTestServer` runs JJK's in-world regression tests.
- `./gradlew runData` runs NeoForge's data launcher. JJK's datapack
  resources are maintained in `src/main/resources/data/`.

Install the built JAR with the 26.3 versions of GeckoLib and Curios on both
the client and server. Back up existing worlds before opening them in
Minecraft 26.3. JJK keeps its registry IDs. Custom datapacks that reference
JJK must use the 26.3 schemas for Minecraft and NeoForge resources.

JJK still reads `config/jujutsu_kaisen-server.toml` for instance defaults. On
first load, JJK copies a world's override from `serverconfig/` to `syncedconfig/`
if the world has no override there yet.

The JJK menu defaults to **J**. JJK Dash and Minecraft's Quick Actions both
default to **G**. Rebind either action in Controls if you use both.

### Contributing
1. Fork it
2. Create your branch (`git checkout -b my-change`)
3. Commit your changes (`git commit -m "changed something"`)
4. Push to the branch (`git push origin my-change`)
5. Create new pull request
