# Bajaj Finserv Health Qualifier - Java

This is a Spring Boot application that implements the Bajaj Finserv Health qualifier requirements.

## Overview

The application automatically executes a 3-step process on startup:

1. **Webhook Generation**: Sends a POST request to generate a webhook and receive an access token
2. **SQL Problem Solving**: Determines which SQL question to solve based on registration number
3. **Solution Submission**: Submits the SQL solution using the received access token

## Requirements

- Java 21
- Maven 3.6+
- Spring Boot 4.0.0-SNAPSHOT

## Project Structure

```
src/main/java/com/example/demo/
├── DemoApplication.java              # Main Spring Boot application
├── config/
│   └── RestTemplateConfig.java      # RestTemplate configuration
├── dto/
│   ├── WebhookRequest.java          # Webhook generation request DTO
│   ├── WebhookResponse.java         # Webhook generation response DTO
│   └── SolutionRequest.java         # Solution submission request DTO
├── service/
│   └── QualifierService.java        # Main business logic service
└── listener/
    └── ApplicationStartupListener.java # Startup listener
```

## How It Works

### 1. Application Startup
- When the application starts, `ApplicationStartupListener` triggers the qualifier flow
- The flow runs in a separate thread to avoid blocking startup

### 2. Webhook Generation
- Sends POST request to: `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA`
- Request body contains:
  ```json
  {
    "name": "John Doe",
    "regNo": "REG12347",
    "email": "john@example.com"
  }
  ```

### 3. Question Determination
- Extracts last two digits from registration number (REG12347 → 47)
- **Odd number** (47 is odd) → Question 1
- **Even number** → Question 2

### 4. Solution Submission
- Sends POST request to: `https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA`
- Uses the received `accessToken` in Authorization header
- Request body contains:
  ```json
  {
    "finalQuery": "YOUR_SQL_QUERY_HERE"
  }
  ```

## Configuration

### Application Properties
- `spring.application.name`: Application name
- `logging.level`: Logging configuration
- `server.port`: Server port (default: 8080)

### Dependencies
- `spring-boot-starter-web`: Web starter
- `jjwt`: JWT handling
- `jackson-databind`: JSON processing

## Running the Application

### Prerequisites
1. Ensure Java 21 is installed
2. Ensure Maven is installed

### Steps
1. Clone/download the project
2. Navigate to project directory
3. Run: `mvn spring-boot:run`

### Alternative
1. Build the project: `mvn clean package`
2. Run the JAR: `java -jar target/demo-0.0.1-SNAPSHOT.jar`

## Expected Behavior

1. Application starts and logs startup messages
2. After 2 seconds, qualifier flow begins automatically
3. Webhook generation request is sent
4. SQL problem is solved based on registration number
5. Solution is submitted using the access token
6. All steps are logged with appropriate details

## Logging

The application provides detailed logging for:
- Application startup
- Webhook generation requests/responses
- SQL problem solving logic
- Solution submission attempts
- Any errors or exceptions

## Notes

- **No controllers/endpoints**: The application runs automatically on startup
- **JWT handling**: Uses the received access token directly in Authorization header
- **Error handling**: Comprehensive error handling with logging
- **Async execution**: Qualifier flow runs in separate thread to avoid blocking startup

## Customization

To modify the application:
- **Registration details**: Update `QualifierService.generateWebhook()` method
- **SQL solutions**: Update `solveQuestion1()` and `solveQuestion2()` methods
- **URLs**: Update constants in `QualifierService` class
- **Timing**: Adjust delay in `ApplicationStartupListener`

## Troubleshooting

### Common Issues
1. **Network errors**: Check internet connectivity and API endpoints
2. **JWT errors**: Verify access token format and usage
3. **Timeout issues**: Check RestTemplate configuration

### Debug Mode
Enable debug logging by setting `logging.level.com.example.demo=DEBUG` in `application.properties`
