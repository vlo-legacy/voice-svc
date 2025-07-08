# WebRTC Voice Call API Documentation

## Overview
This API provides comprehensive WebRTC voice calling functionality for mobile applications. It includes REST endpoints for call management and WebSocket connections for real-time signaling.

## Features
- **Voice Call Initiation**: Start voice calls between users
- **Call Management**: Accept, reject, and end calls
- **WebRTC Signaling**: Handle offer/answer and ICE candidate exchange
- **Real-time Notifications**: WebSocket and Kafka-based notifications
- **Call History**: Track and retrieve call history
- **Missed Calls**: Count and manage missed calls

## Architecture

### Components
1. **Entities**: `CallSession`, `CallParticipant`, `SignalingMessage`
2. **Controllers**: REST API endpoints and WebSocket handlers
3. **Services**: Business logic and notification management
4. **Repositories**: Data access layer

### Communication Flow
```
Mobile App → REST API → WebSocket → WebRTC Signaling → Voice Call
```

## API Endpoints

### Base URL
```
http://localhost:8099/v1/webrtc
```

### Authentication
All endpoints require the `X-Identity-Id` header with the user's UUID.

### Call Management

#### 1. Initiate Call
```http
POST /call/initiate
Content-Type: application/json
X-Identity-Id: {caller-uuid}

{
  "calleeId": "uuid-of-callee",
  "callType": "VOICE",
  "sessionDescription": "webrtc-sdp-offer"
}
```

**Response:**
```json
{
  "success": true,
  "code": 200,
  "message": "Success",
  "data": {
    "callSessionId": "uuid",
    "callerId": "uuid",
    "calleeId": "uuid",
    "callType": "VOICE",
    "status": "RINGING",
    "startTime": "2024-01-01T10:00:00",
    "sessionDescription": "webrtc-sdp-offer"
  }
}
```

#### 2. Handle Call Action
```http
POST /call/action
Content-Type: application/json
X-Identity-Id: {user-uuid}

{
  "callSessionId": "uuid",
  "action": "ACCEPTED",
  "sessionDescription": "webrtc-sdp-answer"
}
```

**Actions**: `ACCEPTED`, `REJECTED`, `ENDED`

#### 3. Get Active Calls
```http
GET /calls/active
X-Identity-Id: {user-uuid}
```

#### 4. Get Call History
```http
GET /calls/history?page=0&size=20
X-Identity-Id: {user-uuid}
```

#### 5. Get Missed Calls Count
```http
GET /calls/missed-count
X-Identity-Id: {user-uuid}
```

### WebRTC Signaling

#### 1. Send Signaling Message
```http
POST /signaling/send
Content-Type: application/json
X-Identity-Id: {sender-uuid}

{
  "callSessionId": "uuid",
  "receiverId": "uuid",
  "type": "OFFER",
  "payload": "webrtc-sdp-data"
}
```

**Signaling Types**: `OFFER`, `ANSWER`, `ICE_CANDIDATE`

#### 2. Get Unprocessed Messages
```http
GET /signaling/unprocessed
X-Identity-Id: {user-uuid}
```

#### 3. Mark Messages as Processed
```http
POST /signaling/mark-processed
Content-Type: application/json
X-Identity-Id: {user-uuid}

{
  "messageIds": ["uuid1", "uuid2"]
}
```

## WebSocket Connection

### Connection URL
```
ws://localhost:8099/ws
```

### STOMP Protocol
The WebSocket uses STOMP protocol for messaging.

### Subscribe to Topics
```javascript
// Call notifications
stompClient.subscribe('/user/queue/call-notifications', function(message) {
  const notification = JSON.parse(message.body);
  handleCallNotification(notification);
});

// Signaling messages
stompClient.subscribe('/user/queue/signaling', function(message) {
  const signalingMessage = JSON.parse(message.body);
  handleSignalingMessage(signalingMessage);
});

// Connection status
stompClient.subscribe('/user/queue/connection-status', function(message) {
  const status = JSON.parse(message.body);
  handleConnectionStatus(status);
});
```

### Send Messages
```javascript
// Send signaling message
stompClient.send('/app/webrtc/signaling', {}, JSON.stringify({
  callSessionId: 'uuid',
  receiverId: 'uuid',
  type: 'OFFER',
  payload: 'webrtc-sdp-data'
}));

// Join call session
stompClient.send('/app/webrtc/join', {}, 'call-session-uuid');

// Leave call session
stompClient.send('/app/webrtc/leave', {}, 'call-session-uuid');
```

## Call States

### CallStatus Enum
- `INITIATED`: Call has been started
- `RINGING`: Call is ringing at callee
- `ACCEPTED`: Call has been accepted
- `REJECTED`: Call was rejected
- `ENDED`: Call has ended
- `MISSED`: Call was missed
- `BUSY`: Callee is busy
- `FAILED`: Call failed

### CallType Enum
- `VOICE`: Voice-only call
- `VIDEO`: Video call (for future use)

## Error Handling

### Common Error Responses
```json
{
  "success": false,
  "code": 400,
  "message": "User is already in an active call",
  "data": null
}
```

### Error Codes
- `400`: Bad Request (validation errors, business logic violations)
- `401`: Unauthorized (missing or invalid authentication)
- `404`: Not Found (call session not found)
- `500`: Internal Server Error

## Database Schema

### Call Session Table
```sql
CREATE TABLE call_session (
    id UUID PRIMARY KEY,
    caller_id UUID NOT NULL,
    callee_id UUID NOT NULL,
    call_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    duration BIGINT,
    session_description TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

### Call Participant Table
```sql
CREATE TABLE call_participant (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    call_session_id UUID NOT NULL,
    joined_at TIMESTAMP,
    left_at TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    peer_connection_id VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

### Signaling Message Table
```sql
CREATE TABLE signaling_message (
    id UUID PRIMARY KEY,
    call_session_id UUID NOT NULL,
    sender_id UUID NOT NULL,
    receiver_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    payload TEXT,
    timestamp TIMESTAMP NOT NULL,
    processed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

## Integration Example

### JavaScript Client
```javascript
class WebRTCClient {
    constructor(userId, baseUrl) {
        this.userId = userId;
        this.baseUrl = baseUrl;
        this.stompClient = null;
        this.peerConnection = null;
    }

    // Initialize WebSocket connection
    connect() {
        const socket = new SockJS(this.baseUrl + '/ws');
        this.stompClient = Stomp.over(socket);
        
        this.stompClient.connect({}, () => {
            this.subscribeToTopics();
        });
    }

    // Subscribe to WebSocket topics
    subscribeToTopics() {
        this.stompClient.subscribe('/user/queue/call-notifications', (message) => {
            const notification = JSON.parse(message.body);
            this.handleCallNotification(notification);
        });

        this.stompClient.subscribe('/user/queue/signaling', (message) => {
            const signalingMessage = JSON.parse(message.body);
            this.handleSignalingMessage(signalingMessage);
        });
    }

    // Initiate a call
    async initiateCall(calleeId) {
        const response = await fetch(this.baseUrl + '/v1/webrtc/call/initiate', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Identity-Id': this.userId
            },
            body: JSON.stringify({
                calleeId: calleeId,
                callType: 'VOICE'
            })
        });

        return response.json();
    }

    // Accept a call
    async acceptCall(callSessionId, sessionDescription) {
        const response = await fetch(this.baseUrl + '/v1/webrtc/call/action', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Identity-Id': this.userId
            },
            body: JSON.stringify({
                callSessionId: callSessionId,
                action: 'ACCEPTED',
                sessionDescription: sessionDescription
            })
        });

        return response.json();
    }

    // Send signaling message
    sendSignalingMessage(callSessionId, receiverId, type, payload) {
        this.stompClient.send('/app/webrtc/signaling', {}, JSON.stringify({
            callSessionId: callSessionId,
            receiverId: receiverId,
            type: type,
            payload: payload
        }));
    }

    // Handle incoming call notification
    handleCallNotification(notification) {
        if (notification.type === 'CALL_INVITATION') {
            // Show incoming call UI
            this.showIncomingCallUI(notification);
        }
    }

    // Handle signaling message
    handleSignalingMessage(message) {
        switch (message.type) {
            case 'OFFER':
                this.handleOffer(message);
                break;
            case 'ANSWER':
                this.handleAnswer(message);
                break;
            case 'ICE_CANDIDATE':
                this.handleIceCandidate(message);
                break;
        }
    }
}
```

## Configuration

### Kafka Topics
Add these topics to your Kafka configuration:
- `voice-call-notifications`
- `voice-call-signaling`

### Application Properties
```yaml
kafka:
  topic:
    voice-call-notifications: voice-call-notifications
    voice-call-signaling: voice-call-signaling
```

## Security Considerations

1. **Authentication**: All endpoints require valid user authentication
2. **Authorization**: Users can only access their own call data
3. **CORS**: Configure CORS settings for your mobile app domains
4. **Rate Limiting**: Implement rate limiting for API endpoints
5. **Data Validation**: All input data is validated using Jakarta Validation

## Monitoring and Logging

### Health Check
```http
GET /v1/webrtc/health
```

### Metrics
- Call success rate
- Average call duration
- Active connections
- Failed calls

### Logging
All operations are logged with appropriate log levels for debugging and monitoring.

## Testing

### Unit Tests
Run unit tests for services and controllers:
```bash
mvn test
```

### Integration Tests
Test the complete API flow with real database connections.

### Load Testing
Use tools like JMeter or k6 to test concurrent call scenarios.

## Deployment

### Docker
```bash
docker build -t voice-svc .
docker run -p 8099:8099 voice-svc
```

### Kubernetes
Deploy with appropriate resource limits and health checks.

## Support

For issues and questions, please refer to the project documentation or contact the development team. 