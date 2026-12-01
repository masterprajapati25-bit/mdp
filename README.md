# MasterSMP Paper 26.2 build template

This is a clean, non-weapon Paper plugin template. It includes a one-time `/smpstart` command whose state persists in `plugins/MasterSMP/config.yml`.

## Build locally
- Install JDK 25 and Maven.
- Run `mvn clean package` in this folder.
- The JAR will be in `target/`.

## Build on GitHub
Upload the folder contents to a GitHub repository. The workflow at `.github/workflows/build.yml` builds the project on pushes, pull requests, or manual dispatch. Download the JAR from the successful Actions run's Artifacts section.

Target: Paper API `26.2.build.129-stable`, Java 25.
