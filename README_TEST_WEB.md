# WebRTC Test Web Interface

## Overview
A comprehensive web-based testing interface for the WebRTC Voice Call API. This tool provides an intuitive UI to test all API endpoints, WebSocket connections, and advanced testing scenarios.

## Features

### 🔌 Connection Management
- **WebSocket Connection**: Real-time connection to the WebRTC signaling server
- **Health Checks**: Monitor API service status
- **Connection Status**: Visual feedback on connection state

### 📞 Call Management Testing
- **Initiate Calls**: Start voice/video calls between users
- **Call Actions**: Accept, reject, and end calls
- **Active Calls**: View and manage ongoing calls
- **Call History**: Browse past call records
- **Missed Calls**: Check missed call counts

### 🔄 WebRTC Signaling Testing
- **Send Signaling**: Send offers, answers, and ICE candidates
- **Real-time Messages**: Receive signaling messages via WebSocket
- **Message Processing**: Mark messages as processed
- **Signaling Flow**: Complete WebRTC handshake simulation

### 🧪 Advanced Testing
- **Performance Tests**: Automated call performance testing
- **Stress Tests**: High-load testing with concurrent calls
- **WebSocket Stress**: Multiple connection testing
- **Demo Scenarios**: Predefined test scenarios

### 📊 Monitoring & Reporting
- **Real-time Logs**: WebSocket message logging
- **API Responses**: Detailed response display
- **Test Reports**: Downloadable test results
- **Progress Tracking**: Visual test progress indicators

## Getting Started

### 1. Start the Application
```bash
mvn spring-boot:run
```
The application will start on `http://localhost:8099`

### 2. Access the Test Interface
Open your browser and navigate to:
```
http://localhost:8099/index.html
```

### 3. Configure Connection
1. **Base URL**: Usually `http://localhost:8099` (auto-filled)
2. **User ID**: Enter your UUID or use "Fill Sample UUIDs" button
3. Click "Connect WebSocket" to establish real-time connection

## Using the Interface

### Basic Call Testing

#### 1. Simple Call Flow
1. **Fill Demo Data**: Click "Use Alice" to set your user ID
2. **Set Callee**: Click "Set Bob as Callee" 
3. **Initiate Call**: Click "Start Call"
4. **Switch User**: Change User ID to Bob's ID
5. **Accept Call**: Click "Execute Action" with "Accept" selected
6. **End Call**: Click "Execute Action" with "End" selected

#### 2. WebRTC Signaling
1. **Send Offer**: Fill call session ID and click "Fill Sample SDP"
2. **Send Message**: Click "Send Message" 
3. **Check Messages**: Click "Get Unprocessed Messages"
4. **Mark Processed**: Click "Mark All as Processed"

### Advanced Testing

#### 1. Performance Testing
```javascript
// Quick test with 5 calls
runQuickPerformanceTest()

// Stress test for 10 seconds
runStressTest()

// Test 5 WebSocket connections
testWebSocketConnections()
```

#### 2. Demo Scenarios
- **Basic Voice Call**: Complete call flow from initiation to end
- **Call Rejection**: Test call rejection functionality
- **Busy Call**: Test calling a busy user
- **Heavy Signaling**: Test with multiple ICE candidates

### Demo Users

The interface includes predefined demo users:

```javascript
const DEMO_USERS = [
    { id: '550e8400-e29b-41d4-a716-446655440001', name: 'Alice Johnson', role: 'caller' },
    { id: '550e8400-e29b-41d4-a716-446655440002', name: 'Bob Smith', role: 'callee' },
    { id: '550e8400-e29b-41d4-a716-446655440003', name: 'Carol Davis', role: 'moderator' },
    { id: '550e8400-e29b-41d4-a716-446655440004', name: 'David Wilson', role: 'participant' }
];
```

## API Testing Examples

### 1. Initiate Call
```http
POST /v1/webrtc/call/initiate
X-Identity-Id: 550e8400-e29b-41d4-a716-446655440001

{
  "calleeId": "550e8400-e29b-41d4-a716-446655440002",
  "callType": "VOICE",
  "sessionDescription": "sample-sdp-offer"
}
```

### 2. Send Signaling Message
```http
POST /v1/webrtc/signaling/send
X-Identity-Id: 550e8400-e29b-41d4-a716-446655440001

{
  "callSessionId": "uuid-of-call-session",
  "receiverId": "550e8400-e29b-41d4-a716-446655440002",
  "type": "OFFER",
  "payload": "webrtc-sdp-data"
}
```

## WebSocket Testing

### Subscribe to Topics
The interface automatically subscribes to:
- `/user/queue/call-notifications` - Call invitations and status updates
- `/user/queue/signaling` - WebRTC signaling messages
- `/user/queue/connection-status` - Connection status updates
- `/user/queue/call-events` - Call-related events

### Send Messages
```javascript
// Send signaling message via WebSocket
stompClient.send('/app/webrtc/signaling', {}, JSON.stringify({
    callSessionId: 'uuid',
    receiverId: 'uuid',
    type: 'OFFER',
    payload: 'sdp-data'
}));
```

## Test Scenarios

### Scenario 1: Basic Voice Call
1. Alice initiates call to Bob
2. WebRTC offer sent
3. Bob accepts call
4. WebRTC answer sent  
5. ICE candidates exchanged
6. Call established for 5 seconds
7. Alice ends call

### Scenario 2: Call Rejection
1. Alice initiates call to Bob
2. Wait 2 seconds
3. Bob rejects call

### Scenario 3: Busy Call
1. Alice calls Bob
2. Bob accepts call
3. Carol tries to call Bob (should fail - busy)

## Performance Testing

### Quick Performance Test
- **Calls**: 5 concurrent calls
- **Metrics**: Success rate, average duration, failed calls
- **Duration**: ~30 seconds

### Stress Test  
- **Duration**: 10 seconds
- **Concurrent Calls**: 3
- **Metrics**: Calls per second, success rate

### WebSocket Stress Test
- **Connections**: 5 simultaneous WebSocket connections
- **Test**: Connection success rate
- **Cleanup**: Automatic disconnection

## Monitoring Features

### Real-time Log
- WebSocket connection events
- Message received/sent logs
- Error messages
- Timestamp for all events

### API Response Display
- JSON formatted responses
- Success/error status
- Response time tracking

### Test Progress
- Visual progress bars
- Step-by-step scenario tracking
- Success/failure notifications

## File Structure

```
src/main/resources/static/
├── index.html          # Main test interface
├── webrtc-test.js      # Advanced testing functions
└── demo-data.js        # Demo data and scenarios
```

## Troubleshooting

### Common Issues

#### 1. WebSocket Connection Failed
- Check if the application is running on port 8099
- Verify the base URL is correct
- Check browser console for detailed errors

#### 2. API Calls Failing
- Ensure User ID is set correctly
- Check if the API endpoint exists
- Verify request format matches API documentation

#### 3. No Incoming Call Notifications
- Confirm WebSocket is connected
- Check if you're subscribed to the correct topics
- Verify the callee User ID matches

### Debug Mode
Open browser developer tools (F12) to see:
- Console logs for all operations
- Network tab for API calls
- WebSocket frame inspection

## Security Notes

- This is a **testing interface only** - not for production use
- Use demo UUIDs for testing purposes
- Real authentication should be implemented for production

## Browser Compatibility

- **Chrome**: ✅ Fully supported
- **Firefox**: ✅ Fully supported  
- **Safari**: ✅ Supported
- **Edge**: ✅ Supported

Requires modern browser with WebSocket and ES6 support.

## API Documentation

For complete API documentation, see `WebRTC_API_Documentation.md`.

## Support

For issues with the test interface:
1. Check browser console for errors
2. Verify API server is running
3. Review network requests in developer tools
4. Check WebSocket connection status 