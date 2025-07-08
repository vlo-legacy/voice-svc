# Incoming Call Web Interface

## Overview

The voice service now includes a comprehensive incoming call web interface with two options:

1. **Enhanced Incoming Call Modal** - Integrated into the main test interface
2. **Dedicated Incoming Call Page** - Standalone full-screen experience

## Features

### ✨ Enhanced Incoming Call Modal

- **Full-screen mobile-like interface**
- **Animated caller avatar with pulsing effect**
- **Real-time call timer**
- **Caller name resolution** (with fallback to UUID)
- **Call type badges** (Voice/Video calls)
- **Sound notifications** with ringtone
- **Vibration support** for mobile devices
- **Status overlays** for call actions
- **Improved accept/reject buttons** with touch-friendly design

### 🎨 Visual Improvements

- Modern gradient backgrounds
- Smooth animations and transitions
- Mobile-first responsive design
- Professional typography and spacing
- Intuitive iconography

### 🔧 Technical Features

- WebSocket integration for real-time notifications
- Error handling with user feedback
- Keyboard shortcuts (Enter to accept, Escape to reject)
- Audio management (auto-stop on action)
- Timer management with proper cleanup

## Usage

### Option 1: Enhanced Modal (Integrated)

1. Open `http://localhost:8099/index.html`
2. Connect WebSocket with your User ID
3. Test the interface:
   - Click **"Test Incoming Call UI"** for voice call demo
   - Click **"Test Video Call UI"** for video call demo
   - Click **"Test Status Overlay"** for status messages demo

### Option 2: Dedicated Page (Standalone)

1. Open `http://localhost:8099/incoming-call.html`
2. Enter your User ID and connect to WebSocket
3. Wait for incoming calls or test with the main interface

## Testing

### Quick Test Buttons

In the main interface (`index.html`), use these test buttons:

- **Test Incoming Call UI** - Simulates incoming voice call
- **Test Video Call UI** - Simulates incoming video call  
- **Test Status Overlay** - Shows status message sequence

### Real Call Testing

1. **Setup two browser windows/tabs:**
   - Window A: Main interface (`index.html`)
   - Window B: Incoming call page (`incoming-call.html`)

2. **Connect both with different User IDs**

3. **Initiate call from Window A to Window B's User ID**

4. **Window B will show the incoming call interface**

## API Integration

The interface integrates with these WebRTC API endpoints:

- `POST /v1/webrtc/call/initiate` - Start a call
- `POST /v1/webrtc/call/action` - Accept/Reject/End calls
- WebSocket `/ws` - Real-time notifications

## Customization

### Caller Display Names

Update the `getCallerDisplayName()` function to map User IDs to friendly names:

```javascript
const knownUsers = {
    'alice-uuid': 'Alice Johnson',
    'bob-uuid': 'Bob Smith',
    'your-uuid': 'Your Name'
};
```

### Caller Avatars

Modify `getCallerAvatar()` to customize avatar emojis or add profile pictures.

### Ringtone

Replace the base64 audio in the `<audio>` element with your custom ringtone URL.

## Mobile Experience

The interface is optimized for mobile devices:

- **Touch-friendly buttons** (80px+ touch targets)
- **Responsive layout** that adapts to screen size
- **Vibration feedback** on supported devices
- **Full-screen experience** without browser chrome distraction

## Browser Support

- **Modern browsers** with WebSocket and Web Audio support
- **Mobile browsers** (iOS Safari, Chrome Android)
- **Desktop browsers** (Chrome, Firefox, Safari, Edge)

## Troubleshooting

### No Sound
- Check browser audio permissions
- Ensure device volume is up
- Some browsers require user interaction before playing audio

### WebSocket Connection Issues
- Verify the base URL is correct
- Check if the voice service is running
- Ensure User ID is provided

### Interface Not Responsive
- Check browser console for JavaScript errors
- Verify WebSocket connection status
- Test with the built-in test buttons first

## Development

### File Structure
```
src/main/resources/static/
├── index.html              # Main test interface with enhanced modal
├── incoming-call.html      # Dedicated incoming call page
├── webrtc-test.js         # WebRTC testing utilities
├── demo-data.js           # Demo scenarios and data
└── INCOMING_CALL_README.md # This documentation
```

### Adding New Features

1. **CSS Animations**: Add to the `@keyframes` sections
2. **Call Actions**: Extend the `acceptCall()` and `rejectCall()` functions
3. **UI Elements**: Update both HTML files for consistency
4. **WebSocket Events**: Add handlers in the subscription callbacks

## Next Steps

Consider these enhancements:

- **Call history** in the incoming call interface
- **Multiple simultaneous calls** support
- **Contact integration** with profile pictures
- **Custom ringtones** per contact
- **Do Not Disturb** mode
- **Call recording** indicators
- **Screen sharing** for video calls 