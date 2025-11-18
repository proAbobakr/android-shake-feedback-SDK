# Feedback API - Spring Boot Backend

A Spring Boot REST API for receiving and managing feedback from the Android Feedback SDK.

## Features

- ✅ **REST API** for receiving feedback from Android SDK
- ✅ **Admin Dashboard** for viewing and managing feedback
- ✅ **Statistics** tracking for feedback types and sources
- ✅ **H2 Database** for development (easily switch to PostgreSQL for production)
- ✅ **CORS Support** for mobile app integration
- ✅ **Validation** for incoming feedback data
- ✅ **Beautiful UI** built with Thymeleaf and modern CSS

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Quick Start

### 1. Build the Project

```bash
cd feedback-api
mvn clean install
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 3. Access the Admin Dashboard

Open your browser and navigate to:
- **Admin Dashboard**: http://localhost:8080/admin/feedback
- **Statistics**: http://localhost:8080/admin/stats
- **H2 Console** (dev only): http://localhost:8080/h2-console

## API Endpoints

### Submit Feedback
```
POST /api/v1/feedback
Content-Type: application/json

{
  "type": "Bug Report",
  "message": "Description of the issue",
  "email": "user@example.com",
  "triggerSource": "shake",
  "timestamp": 1234567890000,
  "deviceInfo": "Device info",
  "appVersion": "1.0.0"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Feedback received successfully",
  "feedbackId": 1
}
```

### Get All Feedback
```
GET /api/v1/feedback
GET /api/v1/feedback?type=Bug%20Report
GET /api/v1/feedback?triggerSource=shake
```

### Get Feedback by ID
```
GET /api/v1/feedback/{id}
```

### Get Statistics
```
GET /api/v1/feedback/stats
```

**Response:**
```json
{
  "total": 100,
  "byType": {
    "Bug Report": 45,
    "Feature Request": 30,
    "General Feedback": 25
  },
  "byTriggerSource": {
    "shake": 50,
    "screenshot": 30,
    "manual": 20
  }
}
```

### Health Check
```
GET /api/v1/feedback/health
```

## Admin Dashboard

### Feedback List
- View all feedback with filtering options
- Filter by type (Bug Report, Feature Request, etc.)
- Filter by trigger source (shake, screenshot, manual)
- See statistics overview
- Delete feedback

### Feedback Details
- View complete feedback information
- See device info and app version
- Delete individual feedback

### Statistics Page
- Overall statistics
- Charts showing feedback distribution
- Recent feedback (last 7 days)

## Configuration

### Database Configuration

#### Development (H2)
The default configuration uses H2 in-memory database:

```properties
spring.datasource.url=jdbc:h2:file:./data/feedbackdb
spring.h2.console.enabled=true
```

#### Production (PostgreSQL)
Uncomment and configure in `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/feedbackdb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

### CORS Configuration

By default, the API allows all origins. For production, update `WebConfig.java`:

```java
.allowedOrigins("https://your-domain.com")
```

### Server Port

Change the port in `application.properties`:

```properties
server.port=8080
```

## Android SDK Integration

### 1. Add Internet Permission

Add to your Android app's `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### 2. Use the FeedbackApiClient

```kotlin
import com.feedbacksdk.FeedbackApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), FeedbackListener {

    private lateinit var feedbackSDK: FeedbackSDK
    private lateinit var apiClient: FeedbackApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize API client
        apiClient = FeedbackApiClient("http://10.0.2.2:8080") // Emulator
        // For real device: apiClient = FeedbackApiClient("http://YOUR_IP:8080")

        // Initialize SDK
        feedbackSDK = FeedbackSDK.getInstance()
        feedbackSDK.initialize(this, this)
        feedbackSDK.start()
    }

    override fun onFeedbackSubmitted(feedback: FeedbackData) {
        // Send to backend API
        CoroutineScope(Dispatchers.Main).launch {
            val success = apiClient.sendFeedback(feedback, "1.0.0")
            if (success) {
                Toast.makeText(this@MainActivity, "Feedback sent!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@MainActivity, "Failed to send feedback", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onFeedbackCancelled() {
        // User cancelled
    }
}
```

### 3. Network Configuration

For Android 9.0+ (API 28+), add network security config to allow HTTP in development:

**res/xml/network_security_config.xml:**
```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">10.0.2.2</domain>
        <domain includeSubdomains="true">YOUR_IP_ADDRESS</domain>
    </domain-config>
</network-security-config>
```

**AndroidManifest.xml:**
```xml
<application
    android:networkSecurityConfig="@xml/network_security_config"
    ...>
```

## Development

### Project Structure

```
feedback-api/
├── src/main/java/com/feedbackapi/
│   ├── FeedbackApiApplication.java       # Main application
│   ├── controller/
│   │   ├── FeedbackApiController.java    # REST API endpoints
│   │   └── AdminController.java          # Admin dashboard
│   ├── model/
│   │   ├── Feedback.java                 # Entity
│   │   ├── FeedbackRequest.java          # DTO for requests
│   │   └── FeedbackResponse.java         # DTO for responses
│   ├── repository/
│   │   └── FeedbackRepository.java       # Data access
│   ├── service/
│   │   └── FeedbackService.java          # Business logic
│   └── config/
│       └── WebConfig.java                # CORS configuration
├── src/main/resources/
│   ├── application.properties            # Configuration
│   └── templates/                        # Thymeleaf templates
│       ├── feedback-list.html
│       ├── feedback-detail.html
│       └── stats.html
└── pom.xml                               # Maven dependencies
```

### Running Tests

```bash
mvn test
```

### Building for Production

```bash
mvn clean package
java -jar target/feedback-api-1.0.0.jar
```

## Troubleshooting

### Cannot connect from Android emulator
- Use `http://10.0.2.2:8080` instead of `http://localhost:8080`

### Cannot connect from real device
- Use your computer's IP address: `http://YOUR_IP:8080`
- Ensure both devices are on the same network
- Check firewall settings

### Database not persisting
- Check that the `data` directory is writable
- For H2, data is stored in `./data/feedbackdb.mv.db`

### CORS errors
- Verify CORS configuration in `WebConfig.java`
- Check browser console for specific errors

## Security Considerations

For production deployment:

1. **Use HTTPS** - Configure SSL/TLS
2. **Restrict CORS** - Only allow your app's domain
3. **Add Authentication** - Protect admin endpoints
4. **Use PostgreSQL** - Replace H2 with production database
5. **Environment Variables** - Store sensitive config externally
6. **Rate Limiting** - Prevent abuse
7. **Input Validation** - Already implemented with Jakarta Validation

## License

[Add your license here]

## Support

For issues or questions, please create an issue in the repository.
