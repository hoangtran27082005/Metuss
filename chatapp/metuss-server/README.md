# Metuss Server

Server application for the Metuss chat system.

## Requirements

- Java 17+
- Maven 3.6+
- MySQL 8.0+ (XAMPP recommended)

## Setup

1. **Database Setup**
   - Start MySQL server (XAMPP)
   - Create database: `chat_app`
   - Run `src/main/resources/db/schema.sql` to create tables

2. **Configuration**
   - Edit `src/main/resources/config.properties`
   - Set database connection details
   - Set `server.host` to your server IP (or `localhost` for local testing)

3. **Build**
   ```bash
   mvn clean package
   ```

4. **Run**
   ```bash
   java -cp target/metuss-server-1.0-SNAPSHOT.jar:target/lib/* org.example.metuss.server.ServerMain
   ```
   
   Or use Maven:
   ```bash
   mvn exec:java -Dexec.mainClass="org.example.metuss.server.ServerMain"
   ```

## Configuration

Edit `src/main/resources/config.properties`:

```properties
# Database
db.url=jdbc:mysql://localhost:3306/chat_app
db.username=root
db.password=

# Server
server.host=192.168.1.100  # Your server IP
server.rmi.port=1099
```

## Features

- User authentication and registration
- Real-time messaging (private and group)
- Friend management
- Group chat
- Video call support (RMI callbacks)

