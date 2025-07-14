# WebRTC Integrated UI Guide

## Overview

The `webrtc-ui.html` is an integrated WebRTC voice calling interface that follows the design pattern of `rtc.html` but provides seamless integration with your Spring Boot WebRTC API. This eliminates the manual copy/paste process for offer/answer exchange and provides a more realistic calling experience.

## Features

### Visual Design
- **Same styling as rtc.html**: Maintains the familiar two-peer layout with clean, modern styling
- **Real-time status updates**: Connection states, call progress, and error messages
- **Audio controls**: Local and remote audio elements for both users
- **Call information**: Display caller/callee information and call progress

### Technical Integration
- **WebSocket connectivity**: Real-time signaling through your WebSocket endpoint
- **API integration**: Uses your REST API for call initiation and control
- **TURN server configuration**: Same Coturn setup as original
- **Comprehensive logging**: Real-time connection logs for debugging

## How to Use

### Setup
1. Ensure your Spring Boot application is running
2. Open `http://localhost:8080/webrtc-ui.html` in your browser
3. Allow microphone access when prompted

### Making a Call
1. **User A (Caller)**:
   - Enter your phone number (e.g., `+84123456789`)
   - Enter the target phone number to call (e.g., `+84987654321`)
   - Click "Start Call"

2. **User B (Callee)**:
   - Enter your phone number (matching the target from User A)
   - Wait for incoming call notification
   - Click "Answer Call" to accept or "Reject Call" to decline

3. **During Call**:
   - Audio streams automatically when connection is established
   - Either user can click "Hang Up" to end the call
   - Real-time status updates show connection progress

### Status Indicators
- **Ready/Connected (Green)**: Ready to make/receive calls
- **Connecting (Yellow)**: Call in progress, establishing connection
- **Incoming (Blue)**: Receiving an incoming call
- **Disconnected (Red)**: Error state or call ended

## Key Differences from rtc.html

| Feature | rtc.html | webrtc-ui.html |
|---------|----------|----------------|
| Signaling | Manual copy/paste | Automated via WebSocket |
| Call Flow | Manual steps | Realistic phone call experience |
| Integration | Standalone | Integrated with Spring Boot API |
| User Input | Generic peer labels | Phone number based |
| Call Control | Basic connect/disconnect | Full call lifecycle (initiate, answer, reject, end) |

## Technical Architecture

### WebSocket Communication
- Real-time messaging for:
  - Incoming call notifications
  - Call acceptance/rejection
  - WebRTC signaling (offer/answer/ICE candidates)
  - Call termination

### API Integration
- **POST /api/v1/webrtc/initiate**: Start new call
- **POST /api/v1/webrtc/call-action**: Accept/reject/end calls
- WebSocket endpoint: `/ws`

### WebRTC Configuration
```javascript
const turnConfig = {
    iceServers: [
        {
            urls: ['turn:103.216.117.75:3478'],
            username: 'admin',
            credential: 'admin'
        },
        {
            urls: ['stun:103.216.117.75:3478']
        }
    ]
};
```

## Debugging

### Connection Logs
- Real-time logs show all WebSocket messages and WebRTC events
- Color-coded by severity (info, success, error)
- Includes timestamps for troubleshooting

### Common Issues
1. **WebSocket Connection Failed**: Check if Spring Boot app is running
2. **Audio Access Denied**: Refresh page and allow microphone access
3. **Call Connection Failed**: Verify TURN server is accessible
4. **No Incoming Call**: Check phone numbers match exactly

## Testing Scenarios

### Single Browser Testing
1. Open two tabs with the interface
2. Use different phone numbers for each tab
3. Simulate caller and callee interactions

### Multiple Browser Testing
1. Open interface in different browsers
2. Test cross-browser compatibility
3. Verify audio streams work correctly

### Network Testing
1. Test with different network conditions
2. Verify TURN server relay functionality
3. Check ICE candidate gathering

## Performance Monitoring

The interface provides real-time monitoring of:
- WebSocket connection status
- WebRTC connection states
- ICE connection progress
- Audio stream status
- API response times

## Next Steps

1. **Mobile Testing**: Test on mobile devices for responsive design
2. **Error Handling**: Add more robust error recovery mechanisms
3. **Call History**: Integrate with call history API endpoints
4. **Audio Controls**: Add volume controls and mute functionality
5. **Video Support**: Extend for video calling capabilities

## File Location

The UI is located at: `src/main/resources/static/index.html`

Access via: `http://localhost:8099/index.html`

## Configuration

The UI is configured to connect to `localhost:8099` by default (matching your backend server port). To change the server host, modify the `DEFAULT_HOST` variable in the JavaScript section of `index.html`:

```javascript
// Default to localhost for development, change as needed
const DEFAULT_HOST = 'localhost:8099';
```

For production deployment, you can change this to your server's hostname or IP address.

## Protocol Update

The UI now uses **STOMP over WebSocket** instead of raw WebSocket connections, which matches your backend configuration:

- **STOMP Client Libraries**: Uses SockJS and STOMP.js for reliable messaging
- **Message Topics**: Subscribes to `/user/queue/call-notifications` and `/user/queue/signaling`
- **Sending Messages**: Publishes to `/app/webrtc/signaling` destination 