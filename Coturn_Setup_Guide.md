# Coturn TURN Server Setup Guide

## 🐳 Your Docker Coturn Configuration

You have the perfect setup! Here's how to use your custom Coturn TURN server:

### Your Coturn Settings:
- **TURN Server**: `turn:103.216.117.75:3478`
- **STUN Server**: `stun:103.216.117.75:3478`
- **Username**: `admin`
- **Password**: `admin`
- **Port Range**: `49152-49200`

## 🚀 Step 1: Start Your Coturn Server

Run this command in your terminal:

```bash
docker run -d --name coturn --network host \
  instrumentisto/coturn \
  --user=admin:admin \
  --realm=103.216.117.75 \
  --lt-cred-mech \
  --fingerprint \
  --cli-password=Haha123 \
  --listening-ip=103.216.117.75 \
  --relay-ip=103.216.117.75 \
  --external-ip=103.216.117.75 \
  --min-port=49152 --max-port=49200 \
  --no-tls --no-dtls \
  --simple-log
```

## 🔍 Step 2: Verify Coturn is Running

Check if Docker container is running:
```bash
docker ps | grep coturn
```

Check if port 3478 is listening:
```bash
netstat -an | grep :3478
```

View Coturn logs:
```bash
docker logs coturn
```

## 🌐 Step 3: Configure WebRTC to Use Your Coturn

1. **Open your WebRTC interface**: `http://localhost:8080`
2. **Click "🐳 Use Your Coturn Server"** - This automatically configures:
   - STUN: `stun:103.216.117.75:3478`
   - TURN: `turn:103.216.117.75:3478`
   - Username: `admin`
   - Password: `admin`

## 🧪 Step 4: Test Your Coturn Server

1. **Click "🧪 Test Coturn Server"**
2. **Look for these messages in the logs**:
   ```
   ✅ STUN server working - got server reflexive candidate
   ✅ TURN server working - got relay candidate
   ✅ Coturn server is working perfectly!
   ```

## 🎯 Step 5: Test Voice Call

1. **Configure Coturn** (Step 3)
2. **Make a test call** between two users
3. **Click "🔍 Check Peer Connection"**
4. **Look for**:
   ```
   ICE State: connected
   Connection State: connected
   Inbound audio: >0 bytes received
   Outbound audio: >0 bytes sent
   ```

## 🔧 Troubleshooting

### If Coturn Test Fails:

**Problem**: No candidates found
**Solution**: 
```bash
# Stop existing container
docker stop coturn
docker rm coturn

# Restart with correct command
docker run -d --name coturn --network host instrumentisto/coturn [your parameters]
```

**Problem**: STUN works but no TURN relay
**Solution**: Check firewall - ports 49152-49200 must be open

**Problem**: Docker connection error
**Solution**: Start Docker Desktop first

### Firewall Configuration:

Make sure these ports are open:
- **3478** (TURN/STUN signaling)
- **49152-49200** (Media relay ports)

## ✅ Success Indicators

When everything works, you'll see:
1. **Docker container running**: `docker ps` shows coturn
2. **Port listening**: `netstat -an | grep :3478` shows LISTENING
3. **Coturn test passes**: Both STUN and TURN candidates found
4. **Voice call works**: ICE connected, audio bytes flowing

## 🎉 Advantages of Your Coturn Setup

- **Reliable**: Your own dedicated TURN server
- **Fast**: Local network, low latency
- **Secure**: Private server, not shared
- **Production Ready**: Can handle multiple calls
- **Configurable**: Full control over settings

Your Coturn server will solve the NAT traversal issues and establish proper peer connections for audio streaming! 