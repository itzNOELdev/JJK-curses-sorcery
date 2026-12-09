### Development

Jujutsu Kaisen targets Minecraft 1.21.1 with NeoForge 21.1.268. Install a
Java 21 JDK and set `JAVA_HOME` to it. Use the checked-in Gradle 8.14.8
wrapper (`gradlew.bat` on Windows). Gradle resolves NeoForge, GeckoLib
4.9.6 and Curios 9.6.1 for the development runs.

- `./gradlew build` compiles the mod and writes the distributable JAR to
  `build/libs/`.
- `./gradlew runClient` starts a development client in `run/client/`.
- `./gradlew runServer` starts a dedicated development server in
  `run/server/`. Read the Minecraft EULA before accepting it there.
- `./gradlew runGameTestServer` runs JJK's in-world regression tests.
- `./gradlew runData` runs the NeoForge data launcher. JJK's datapack
  resources are maintained in `src/main/resources/data/`.

Install the built JAR with the matching 1.21.1 versions of GeckoLib and
Curios on both the client and server. Back up existing worlds before
opening them in Minecraft 1.21.1. Custom datapacks that reference JJK
should use Minecraft's 1.21 singular registry and tag directories.
Registry identifiers keep their existing names. The JJK menu now defaults
to **J** so **P** can open Minecraft's Social Interactions screen. If an
existing profile still binds both to **P**, change one in Controls.

### Contributing
1. Fork it
2. Create your branch (`git checkout -b my-change`)
3. Commit your changes (`git commit -m "changed something"`)
4. Push to the branch (`git push origin my-change`)
5. Create new pull request
