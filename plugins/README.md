# Plugin policy

The custom VELTRIX plugin is the root Gradle project, with Java sources in `src/main/java` and resources in `src/main/resources`. Its current name is `VeltrixCore`.

Third-party plugin configuration templates belong in `configs/`.

For every dependency, record:
- official project/source URL;
- exact tested version;
- supported Minecraft version;
- license;
- required dependencies;
- configuration and migration notes.

Never download plugin JAR files from unofficial mirrors or commit paid plugin files without permission. Do not assume compatibility until tested against Paper 26.3.
