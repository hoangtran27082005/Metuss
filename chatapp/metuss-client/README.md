# Metuss Client

Client application for the Metuss chat system.

## Requirements

- Java 17+
- Maven 3.6+
- JavaFX 17.0.2 (included via Maven)

## Setup

1. **Configuration**
   - Edit `src/main/resources/config.properties`
   - Set `client.rmi.registry` to your server IP
   - Set `client.host` to your client IP (or `auto` for auto-detection)

2. **Build**
   ```bash
   mvn clean package
   ```

3. **Run**
   ```bash
   mvn javafx:run
   ```
   
   Or use Java directly:
   ```bash
   java --module-path <javafx-path> --add-modules javafx.controls,javafx.fxml -cp target/metuss-client-1.0-SNAPSHOT.jar:target/lib/* org.example.metuss.client.ClientMain
   ```

## Configuration

Edit `src/main/resources/config.properties`:

```properties
# Client
client.rmi.registry=192.168.1.100  # Server IP
client.rmi.port=1099
client.host=192.168.1.101  # Your client IP (or "auto")
```

## Features

- User login and registration
- Real-time chat (private and group)
- Friend management
- Group chat
- Modern JavaFX UI

