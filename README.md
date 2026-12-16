# Student Alerts (Publish–Subscribe)

Refactored `AlertsApp.java` using the **Publish–Subscribe** pattern:

- **Dynamic topics & subscriptions:** Students join/leave any topic at runtime via `/subscribe` and `/unsubscribe` (new topics are created automatically with no code changes).
- **Decoupled publisher:** `/alerts` publishes only to `AlertBroker` without knowing who receives the message.
- **Broadcast delivery:** Every student subscribed to a topic receives every alert published to that topic.

## Run

```bash
mvn spring-boot:run
```

## Example requests

```bash
# Subscribe students to topics (including new topics like library)
curl -X POST "http://localhost:8080/subscribe?topic=sports&student=Ali"
curl -X POST "http://localhost:8080/subscribe?topic=sports&student=Mona"
curl -X POST "http://localhost:8080/subscribe?topic=library&student=Omar"

# Send alerts
curl -X POST "http://localhost:8080/alerts?topic=sports&message=Match+at+5pm"
curl -X POST "http://localhost:8080/alerts?topic=library&message=Extended+hours+today"

# Unsubscribe a student
curl -X POST "http://localhost:8080/unsubscribe?topic=sports&student=Ali"
curl -X POST "http://localhost:8080/alerts?topic=sports&message=Practice+moved+to+6pm"
```
