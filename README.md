# Workshop Registration – EX3 Spring Evolution

The workshop registration system, built by the **Spring core container**.
No `new` for our beans: the facade, the managers and the repository are created and
connected by Spring (constructor injection).

## Structure (logic-impl)

```
WorkshopSystemImpl (facade)          only delegates to the managers
        |
managers: InstructorManager, WorkshopManager, StudentManager, TeamManager,
          ExportManager (+ JsonExporter), ImportManager       the rules
        |
RepositoryManager (interface)        the only one that stores and finds data
  └─ InMemoryRepositoryManager       maps in memory; hands out the workshop and team ids
```

- `config/WorkshopSystemConfig` – `@Configuration`, `@ComponentScan`, `@PropertySource`.
- `WorkshopSystemFactory` – the bridge: `create()` starts a new container and returns a new, independent `WorkshopSystem`.
- `application.properties` (in `core/logic-impl/src/main/resources`) – the team limits,
  read by `TeamManager` with `@Value`. A `@PostConstruct` method stops the container when they make no sense.

## One-time setup: install the API jars and the tester into the local Maven repository

The API jars and the tester are not on Maven Central, so they must be installed
into the local repository (`~/.m2`) once on every computer.
The jars are in the `lib` folder. Run these commands from the root folder of the project.

- `-N` = run only on the root pom, not on every module.
- `-DgeneratePom=true` is needed because the jars contain an embedded pom whose parent
  (`workshops-aggregator`) is not available, so Maven must generate a simple pom instead.

```
mvn -N install:install-file -Dfile=lib/model-2.0.jar -DgroupId=patmal.workshops -DartifactId=model -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn -N install:install-file -Dfile=lib/logic-2.0.jar -DgroupId=patmal.workshops -DartifactId=logic -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn -N install:install-file -Dfile=lib/workshop-tester-3.0.jar -DgroupId=patmal.workshops -DartifactId=workshop-tester -Dversion=3.0 -Dpackaging=jar -DgeneratePom=true
```

## Build

```
mvn clean install
```

The runnable uber jar is created at `app/target/workshop-cli.jar`.

The build also runs the tester (3.0) automatically in the `verify` phase
(`exec-maven-plugin` in `app/pom.xml`). If the tester fails, the build fails.

## Run

```
java -jar app/target/workshop-cli.jar
```
With your own CSV file (header line `id,name,email`):
```
java -jar app/target/workshop-cli.jar my-students.csv
```
The application starts the container, creates the demo data, imports the students from the CSV file,
writes `instructors.json`, `students.json` and `teams.json` to the current folder, and closes the container.
The log shows the beans being created, the settings being read, and (on close) how much data the repository held.

## Run the tester

Windows:
```
java -cp "lib/workshop-tester-3.0.jar;app/target/workshop-cli.jar" patmal.workshops.main.Main
```
Linux / macOS:
```
java -cp "lib/workshop-tester-3.0.jar:app/target/workshop-cli.jar" patmal.workshops.main.Main
```

## Bonus 8.1: override a setting from the command line

```
java -Dteam.max-students=2 -jar app/target/workshop-cli.jar
```
The demo team "Alpha" has 3 students, and now it is rejected (see the log), without changing any file.

**Why it works:** `@Value("${team.max-students:3}")` does not read `application.properties` directly.
It asks the Spring `Environment`, which is a list of property sources that is searched in order.
The JVM system properties (`-D...`, `System.getProperties()`) are in that list before the operating-system
environment variables, and `@PropertySource` adds `application.properties` at the end of the list.
The first source that has the key wins, so `-Dteam.max-students=2` hides the value 3 of the file.

(In Windows PowerShell put the option in quotes: `java "-Dteam.max-students=2" -jar app/target/workshop-cli.jar`)

## Bonus 8.2: know when the container closes

`InMemoryRepositoryManager` has a `@PreDestroy` method. When `Main` closes the container
(try-with-resources), it logs how many students, teams and workshops the system held.