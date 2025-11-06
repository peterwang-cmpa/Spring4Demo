# Java 25 & Spring Boot 4.0 Demo

## Introduction: Why Update?

- **Java 25 (LTS, Sep 2025)**: Focus on simplicity, performance, concurrency
- **Spring Boot 4.0 (RC1, Oct 2025)**: Modular, cloud-native, JDK 17+ baseline
- **Benefits**: Faster apps, easier code, better scalability

---

## Java 25 Overview

- **Release**: Sep 16, 2025 (LTS)
- **Key Themes**: Pattern matching, concurrency, AOT optimization
- **Min JDK**: Leverages Java 21+ features like virtual threads

---

## Java 25 Features Demonstrated

### Language Features

#### 1. Primitive Types in Patterns (Preview, JEP 507)
**Location**: `src/main/java/com/example/demo/controller/PatternController.java`

- Extends `instanceof` & `switch` to primitives (int, char, etc.)
- Example: `if (x instanceof int i && i > 0) { ... }`
- Benefit: Cleaner code, no boxing/unboxing
- **Code snippet**: Demonstrates switch expressions with pattern matching

**Try it**: 
```bash
curl "http://localhost:8080/patterns?input=42"
curl "http://localhost:8080/patterns?input=-10"
curl "http://localhost:8080/patterns?input=hello"
```

#### 2. Module Import Declarations (JEP 511)
**Location**: `MODULE_INFO_EXAMPLE.java`

- `import module com.example.foo.*;`
- Imports all exported packages from a module
- Benefit: Simpler modular library reuse
- **Note**: Module system is documented but not actively used (Spring Boot works with automatic modules)

**See**: `MODULE_INFO_EXAMPLE.java` for module structure concept

#### 3. Compact Source Files & Instance Main (JEP 512)
**Location**: `HelloWorld.java`

- Beginner-friendly: Single-file programs without `public static void main`
- Example: `void main() { System.out.println("Hello"); }`
- Evolves to full apps seamlessly

**Try it**: 
```bash
java --enable-preview HelloWorld.java
```

#### 4. Flexible Constructor Bodies (JEP 513)
**Location**: 
- `src/main/java/com/example/demo/model/Person.java`
- `src/main/java/com/example/demo/model/Employee.java`
- `src/main/java/com/example/demo/controller/ConstructorController.java`

- Statements before `super()`/`this()` if no `this` reference
- Example: Validate args before super call
- Benefit: Safer, more expressive constructors
- **Implementation**: Demonstrates argument validation before calling `super()`

**Try it**:
```bash
curl "http://localhost:8080/constructor?name=John&age=30&email=john@example.com"
curl "http://localhost:8080/constructor/employee?name=Jane&empId=EMP001&dept=Engineering"
```

### Core Libraries

#### 5. Structured Concurrency (Preview, JEP 505)
**Location**: 
- `src/main/java/com/example/demo/controller/ConcurrencyController.java`
- `src/main/java/com/example/demo/util/ShutdownOnFailureScope.java`

- Treat task groups as single units: `StructuredTaskScope`
- Auto-cancellation on failure
- Benefit: Reliable async, easier error handling
- **Implementation**: Custom `ShutdownOnFailureScope` using virtual threads (Java 21+) since `StructuredTaskScope` is sealed

**Try it**: 
```bash
curl http://localhost:8080/concurrency
```

**Code Pattern**:
```java
try (var scope = new ShutdownOnFailureScope()) {
    Future<Double> task1 = scope.fork(() -> computeArea(5.0));
    Future<Double> task2 = scope.fork(() -> computeArea(10.0));
    scope.join();
    scope.throwIfFailed(); // Auto-cancel on any failure
}
```

#### 6. Scoped Values (JEP 506)
**Location**: `src/main/java/com/example/demo/controller/ConcurrencyController.java`

- Immutable data sharing with threads (cheaper than ThreadLocal)
- Integrates with virtual threads
- Example: `ScopedValue.where(key, value).call(() -> { ... });`
- **Implementation**: Used to share user context across structured task scope

**Code Pattern**:
```java
final static ScopedValue<Long> USER_ID = ScopedValue.newInstance();

ScopedValue.where(USER_ID, 123L).call(() -> {
    // User ID is accessible here without ThreadLocal overhead
    return "User " + USER_ID.get();
});
```

#### 7. Stable Values (Preview, JEP 502)
**Location**: 
- `src/main/java/com/example/demo/service/StableValueService.java`
- `src/main/java/com/example/demo/controller/StableValueController.java`

- Immutable objects as JVM constants
- Flexible init timing
- Benefit: Perf like final fields without restrictions
- **Implementation**: Demonstrates constant inlining concepts (actual `@StableValue` annotation may require future Java versions)

**Try it**:
```bash
curl "http://localhost:8080/stable/gravity?time=5.0"
curl "http://localhost:8080/stable/circle?radius=10.0"
curl "http://localhost:8080/stable/api?endpoint=/users"
curl "http://localhost:8080/stable/retries"
```

#### 8. Vector API (Incubator, JEP 508)
**Location**: `src/main/java/com/example/demo/controller/VectorController.java`

- Vector ops for CPU SIMD (e.g., AVX, SSE)
- Example: `FloatVector.fromArray(...).mul(other).intoArray();`
- Benefit: 2-4x faster numerics
- **Note**: Requires `--add-modules jdk.incubator.vector` at runtime (configured in `pom.xml`)

**Try it**:
```bash
curl http://localhost:8080/vector
curl http://localhost:8080/vector/performance
```

**Code Pattern**:
```java
FloatVector va = FloatVector.fromArray(SPECIES, a, i, mask);
FloatVector vb = FloatVector.fromArray(SPECIES, b, i, mask);
FloatVector vc = va.mul(vb).add(va); // SIMD: (a * b) + a
vc.intoArray(result, i, mask);
```

### JVM Features

#### 9. Compact Object Headers (JEP 519)
- Reduces heap footprint (64-bit: 12→8 bytes/object)
- Disabled by default; enable with flag
- Benefit: Lower GC pressure

**Enable**: Add `-XX:+UseCompactObjectHeaders` to JVM arguments

#### 10. AOT Ergonomics (JEPs 514-515)
- Simplified AOT cache creation
- Method profiles for faster warmup
- Benefit: Quicker startup/JIT

**Use**: Native profile with GraalVM
```bash
mvn -Pnative native:compile
./target/java25-springboot40-demo
```

---

## Spring Boot 4.0 Overview

- **RC1**: Oct 23, 2025 (GA Nov 2025)
- **Built on**: Spring Framework 7.0
- **JDK**: 17 min (25 recommended)

### Features Demonstrated

#### 1. Full Jakarta EE 11 Alignment
- Servlet 6.1, JPA 3.2, Bean Validation 3.1
- Kotlin 2.2+ coroutines
- Benefit: Modern APIs, reactive ease
- **Implementation**: Reactive WebFlux endpoints throughout

#### 2. Modular Auto-Configuration
**Location**: `MODULE_INFO_EXAMPLE.java`, `pom.xml`

- Replaces monolithic JAR with per-tech modules (e.g., `spring-boot-webclient`)
- New test starters (e.g., `spring-boot-starter-webmvc-test`)
- Benefit: Smaller apps, no bloat
- **Note**: Project uses automatic modules (non-modular JARs) for simplicity

#### 3. @ConfigurationPropertiesSource
**Location**: 
- `src/main/java/com/example/demo/config/DemoProps.java`
- `src/main/java/com/example/demo/config/AppConfig.java`

- Annotate sources for better prop binding
- Scoped to modules
- Benefit: Cleaner config in modular setups
- **Implementation**: Enhanced property binding with `@ConfigurationPropertiesSource`

#### 4. Native Image Enhancements
**Profile**: `native` in `pom.xml`

- Deeper AOT + GraalVM support
- Leverages Java 25 virtual threads
- Benefit: Sub-second startups for cloud-native

**Try it**:
```bash
mvn -Pnative native:compile
./target/java25-springboot40-demo
```

#### 5. Enhanced Testing Support
**Location**: `src/test/java/com/example/demo/controller/UserControllerTest.java`

- Using `WebTestClient` for reactive REST API testing
- Auto-config for mocks/stubs
- Benefit: Faster unit/integration tests
- **Note**: `RestTestClient` not available in RC1; using `WebTestClient` which provides excellent testing capabilities

**Run**: 
```bash
mvn test
```

#### 6. Redis Observability
**Location**: 
- `src/main/java/com/example/demo/controller/RedisController.java`
- `src/main/resources/application.yml`

- Enhanced Micrometer metrics/tracing for Redis
- Redis metrics available through `/actuator/metrics` (not a separate endpoint)
- Benefit: Better monitoring in microservices

**Try it**:
```bash
# Start Redis first: docker run -d -p 6379:6379 redis
curl -X POST "http://localhost:8080/redis/mykey" -H "Content-Type: text/plain" -d "myvalue"
curl "http://localhost:8080/redis/mykey"
curl "http://localhost:8080/redis/info"

# Redis metrics are available through the general metrics endpoint:
curl "http://localhost:8080/actuator/metrics/spring.data.redis.connections.active"
curl "http://localhost:8080/actuator/metrics/spring.data.redis.command.execution.duration"
```

**Note**: In Spring Boot 4.0 RC1, Redis metrics are included in the general `/actuator/metrics` endpoint rather than a dedicated `/actuator/redis` endpoint. Look for metrics with the `spring.data.redis.*` prefix.

#### 7. Legacy Cleanup
- Dropped Java 11 support
- Removed deprecated APIs (e.g., old XML)
- Unlocks: Sealed classes, records, pattern matching
- **Implementation**: Uses modern Java features throughout (records, sealed classes, pattern matching)

#### 8. CLI & Actuator Updates
- CLI: Better dep mgmt, test scaffolding
- Actuator: Enhanced metrics and observability
- Benefit: Smoother dev workflow
- **Available**: `/actuator/health`, `/actuator/info`, `/actuator/metrics`, `/actuator/prometheus`
- **Redis Metrics**: Available via `/actuator/metrics/spring.data.redis.*` (not a separate endpoint)

---

## Setup & Requirements

### Prerequisites

1. **Java 25 (JDK 25.0.1+)**
   - Download: [Oracle JDK 25](https://www.oracle.com/java/) or OpenJDK 25
   - Set `JAVA_HOME`:
     ```powershell
     $env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
     ```

2. **Maven 3.9+**
   - Verify: `mvn -version`

3. **Redis (Optional, for observability demo)**
   ```bash
   docker run -d -p 6379:6379 redis
   ```

### Build & Run

```bash
# Build with preview features
mvn clean install -Ppreview

# Run application (automatically includes Vector API module)
mvn spring-boot:run

# Run tests
mvn test

# Build native image
mvn -Pnative native:compile
```

**Note**: The Vector API module (`jdk.incubator.vector`) is automatically added via `pom.xml` configuration. No manual JVM arguments needed when using `mvn spring-boot:run`.

---

## API Endpoints

### Java 25 Features

| Endpoint | Feature | Description |
|----------|---------|-------------|
| `GET /patterns?input=X` | JEP 507 | Primitive pattern matching with switch expressions |
| `GET /constructor?name=X&age=Y&email=Z` | JEP 513 | Flexible constructor bodies with validation |
| `GET /constructor/employee?name=X&empId=Y&dept=Z` | JEP 513 | Constructor validation in inheritance |
| `GET /concurrency` | JEP 505/506 | Structured concurrency + Scoped values demo |
| `GET /stable/gravity?time=X` | JEP 502 | Stable values - gravity calculation |
| `GET /stable/circle?radius=X` | JEP 502 | Stable values - circle area |
| `GET /stable/api?endpoint=X` | JEP 502 | Stable values - API URL construction |
| `GET /stable/retries` | JEP 502 | Stable values - max retries constant |
| `GET /vector` | JEP 508 | Vector API computation demo |
| `GET /vector/performance` | JEP 508 | Vector vs scalar performance comparison |

### Spring Boot 4.0 Features

| Endpoint | Feature | Description |
|----------|---------|-------------|
| `POST /redis/{key}` | Redis Obs | Set Redis value (body: value) |
| `GET /redis/{key}` | Redis Obs | Get Redis value |
| `GET /redis/info` | Redis Obs | Redis observability information |
| `GET /actuator/health` | Actuator | Application health status |
| `GET /actuator/info` | Actuator | Application information |
| `GET /actuator/metrics` | Actuator | Application metrics |
| `GET /actuator/metrics/spring.data.redis.*` | Redis Obs | Redis metrics (via general metrics endpoint) |

---

## JVM Flags for Full Features

The following flags are configured automatically in `pom.xml`:
- `--enable-preview` - Enable preview features
- `--add-modules jdk.incubator.vector` - Vector API module

Additional flags you can add to `.mvn/jvm.config` or `JAVA_OPTS`:
```bash
--enable-preview                          # Enable preview features (already configured)
--add-modules jdk.incubator.vector       # Vector API (already configured)
-XX:+UseCompactObjectHeaders              # Compact object headers (JEP 519)
-XX:+UnlockExperimentalVMOptions          # For experimental features
```

---

## Testing

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=UserControllerTest

# Test endpoints manually
curl "http://localhost:8080/patterns?input=42"
curl http://localhost:8080/concurrency
curl http://localhost:8080/vector
curl "http://localhost:8080/stable/gravity?time=5.0"
```

---

## Project Structure

```
src/
├── main/
│   ├── java/com/example/demo/
│   │   ├── controller/          # REST controllers
│   │   │   ├── ConcurrencyController.java    # JEP 505/506 (Structured Concurrency + Scoped Values)
│   │   │   ├── PatternController.java        # JEP 507 (Primitive Patterns)
│   │   │   ├── ConstructorController.java    # JEP 513 (Flexible Constructors)
│   │   │   ├── VectorController.java         # JEP 508 (Vector API)
│   │   │   ├── StableValueController.java    # JEP 502 (Stable Values)
│   │   │   └── RedisController.java          # Spring Boot 4.0 (Redis Observability)
│   │   ├── model/               # Domain models
│   │   │   ├── Person.java                   # JEP 513 demo
│   │   │   └── Employee.java                 # JEP 513 demo
│   │   ├── service/             # Business logic
│   │   │   ├── ComputeService.java           # Math computations
│   │   │   └── StableValueService.java       # JEP 502 (Stable Values)
│   │   ├── util/                # Utilities
│   │   │   └── ShutdownOnFailureScope.java    # Custom Structured Concurrency impl
│   │   ├── config/              # Configuration
│   │   │   ├── DemoProps.java                # Spring Boot 4.0 (@ConfigurationPropertiesSource)
│   │   │   └── AppConfig.java                # Spring Boot 4.0 config
│   │   └── DemoApplication.java              # Main application class
│   └── resources/
│       └── application.yml                   # Application configuration
└── test/
    └── java/com/example/demo/
        └── controller/
            └── UserControllerTest.java       # Spring Boot 4.0 testing (WebTestClient)

HelloWorld.java                               # JEP 512 (Instance Main) demo
MODULE_INFO_EXAMPLE.java                      # JEP 511 (Module Import) example
```

---

## Implementation Details

### Structured Concurrency (JEP 505)
Since `StructuredTaskScope` is a sealed class in Java 25, we've implemented a custom `ShutdownOnFailureScope` that:
- Uses virtual threads (`Executors.newVirtualThreadPerTaskExecutor()`)
- Tracks all forked tasks
- Automatically shuts down on first failure
- Provides the same API pattern as `StructuredTaskScope`

### Vector API (JEP 508)
The Vector API requires the incubator module at runtime. This is automatically configured in:
- `pom.xml`: Spring Boot plugin includes `--add-modules jdk.incubator.vector`
- `.mvn/jvm.config`: Maven compilation includes the module

### Scoped Values (JEP 506)
Demonstrated alongside Structured Concurrency in `ConcurrencyController`:
- Uses `ScopedValue.newInstance()` to create scoped values
- Shares immutable data across virtual threads
- Cheaper than `ThreadLocal` for virtual thread workloads

---

## Notes & Limitations

1. **Preview Features**: Some features require `--enable-preview` flag (configured automatically)
2. **Spring Boot 4.0 RC1**: Some features may change before GA (e.g., RestTestClient not yet available)
3. **StructuredTaskScope**: Sealed class - using custom implementation with virtual threads
4. **Vector API**: Incubator status - API may change, requires runtime module (`--add-modules jdk.incubator.vector`)
5. **Native Image**: Requires GraalVM installation for native compilation
6. **Modules**: Project uses automatic modules (non-modular JARs) for Spring Boot compatibility
7. **Redis**: Optional - endpoints gracefully handle missing Redis connection

---

## Troubleshooting

### Vector API ClassNotFoundException
If you see `ClassNotFoundException: jdk.incubator.vector.Vector`:
- Verify `pom.xml` includes `jvmArguments` with `--add-modules jdk.incubator.vector`
- Check that you're running with `mvn spring-boot:run` (automatic) or manually add the flag

### Module Compilation Issues
- The project intentionally doesn't use `module-info.java` to avoid test compilation issues
- Spring Boot works excellently with automatic modules (non-modular JARs)

### Redis Connection Issues
- Redis endpoints return helpful messages if Redis isn't configured
- Start Redis: `docker run -d -p 6379:6379 redis`
- Or update `application.yml` with your Redis host/port

---

## Resources

- [Java 25 JEPs](https://openjdk.org/jeps/)
- [Spring Boot 4.0 Docs](https://spring.io/projects/spring-boot)
- [Spring Boot 4.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)
- [Java Vector API Guide](https://openjdk.org/jeps/448)

---

## License

This is a demonstration project for educational purposes.
