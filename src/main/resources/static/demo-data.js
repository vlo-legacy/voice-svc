// Demo Data and Sample Scenarios for WebRTC Testing

const DEMO_USERS = [
    {
        id: '550e8400-e29b-41d4-a716-446655440001',
        name: 'Alice Johnson',
        role: 'caller'
    },
    {
        id: '550e8400-e29b-41d4-a716-446655440002',
        name: 'Bob Smith',
        role: 'callee'
    },
    {
        id: '550e8400-e29b-41d4-a716-446655440003',
        name: 'Carol Davis',
        role: 'moderator'
    },
    {
        id: '550e8400-e29b-41d4-a716-446655440004',
        name: 'David Wilson',
        role: 'participant'
    }
];

const SAMPLE_SDP_OFFER = `v=0
o=- 4611731400430051336 2 IN IP4 127.0.0.1
s=-
t=0 0
a=group:BUNDLE 0
a=msid-semantic: WMS
m=audio 9 UDP/TLS/RTP/SAVPF 111 103 104 9 0 8 106 105 13 110 112 113 126
c=IN IP4 0.0.0.0
a=rtcp:9 IN IP4 0.0.0.0
a=ice-ufrag:4ZcD
a=ice-pwd:2/1muCWoOi3uodcLiO+SxVOV
a=ice-options:trickle
a=fingerprint:sha-256 75:74:5A:A6:A4:E5:52:F4:A7:67:4C:01:C7:EE:91:3F:21:3D:A2:E3:53:7B:6F:30:86:F2:30:FF:A6:22:D2:04
a=setup:actpass
a=mid:0
a=extmap:1 urn:ietf:params:rtp-hdrext:ssrc-audio-level
a=extmap:2 http://www.webrtc.org/experiments/rtp-hdrext/abs-send-time
a=extmap:3 http://www.ietf.org/id/draft-holmer-rmcat-transport-wide-cc-extensions-01
a=extmap:4 urn:ietf:params:rtp-hdrext:sdes:mid
a=extmap:5 urn:ietf:params:rtp-hdrext:sdes:rtp-stream-id
a=extmap:6 urn:ietf:params:rtp-hdrext:sdes:repaired-rtp-stream-id
a=sendrecv
a=msid:- {7ccd5c35-f7b8-4b5d-a4b5-5f0d6b7e8c9f}
a=rtcp-mux
a=rtpmap:111 opus/48000/2
a=rtcp-fb:111 transport-cc
a=fmtp:111 minptime=10;useinbandfec=1
a=rtpmap:103 ISAC/16000
a=rtpmap:104 ISAC/32000
a=rtpmap:9 G722/8000
a=rtpmap:0 PCMU/8000
a=rtpmap:8 PCMA/8000
a=rtpmap:106 CN/32000
a=rtpmap:105 CN/16000
a=rtpmap:13 CN/8000
a=rtpmap:110 telephone-event/48000
a=rtpmap:112 telephone-event/32000
a=rtpmap:113 telephone-event/16000
a=rtpmap:126 telephone-event/8000
a=ssrc:1001 cname:{7ccd5c35-f7b8-4b5d-a4b5-5f0d6b7e8c9f}
a=ssrc:1001 msid:- {7ccd5c35-f7b8-4b5d-a4b5-5f0d6b7e8c9f}
a=ssrc:1001 mslabel:-
a=ssrc:1001 label:{7ccd5c35-f7b8-4b5d-a4b5-5f0d6b7e8c9f}`;

const SAMPLE_SDP_ANSWER = `v=0
o=- 4611731400430051337 2 IN IP4 127.0.0.1
s=-
t=0 0
a=group:BUNDLE 0
a=msid-semantic: WMS
m=audio 9 UDP/TLS/RTP/SAVPF 111 103 104 9 0 8 106 105 13 110 112 113 126
c=IN IP4 0.0.0.0
a=rtcp:9 IN IP4 0.0.0.0
a=ice-ufrag:5AdF
a=ice-pwd:3/2muCWoOi3uodcLiO+SxVOW
a=ice-options:trickle
a=fingerprint:sha-256 76:75:5B:A7:A5:E6:53:F5:A8:68:4D:02:C8:EF:92:40:22:3E:A3:E4:54:7C:70:31:87:F3:31:00:A7:23:D3:05
a=setup:active
a=mid:0
a=extmap:1 urn:ietf:params:rtp-hdrext:ssrc-audio-level
a=extmap:2 http://www.webrtc.org/experiments/rtp-hdrext/abs-send-time
a=extmap:3 http://www.ietf.org/id/draft-holmer-rmcat-transport-wide-cc-extensions-01
a=extmap:4 urn:ietf:params:rtp-hdrext:sdes:mid
a=extmap:5 urn:ietf:params:rtp-hdrext:sdes:rtp-stream-id
a=extmap:6 urn:ietf:params:rtp-hdrext:sdes:repaired-rtp-stream-id
a=sendrecv
a=msid:- {8dce6d46-f8c9-4c6e-a5c6-6f1e7c8f9d0g}
a=rtcp-mux
a=rtpmap:111 opus/48000/2
a=rtcp-fb:111 transport-cc
a=fmtp:111 minptime=10;useinbandfec=1
a=ssrc:1002 cname:{8dce6d46-f8c9-4c6e-a5c6-6f1e7c8f9d0g}
a=ssrc:1002 msid:- {8dce6d46-f8c9-4c6e-a5c6-6f1e7c8f9d0g}
a=ssrc:1002 mslabel:-
a=ssrc:1002 label:{8dce6d46-f8c9-4c6e-a5c6-6f1e7c8f9d0g}`;

const SAMPLE_ICE_CANDIDATES = [
    'candidate:842163049 1 udp 1677729535 192.168.1.100 54400 typ srflx raddr 192.168.1.100 rport 54400',
    'candidate:842163049 2 udp 1677729534 192.168.1.100 54401 typ srflx raddr 192.168.1.100 rport 54401',
    'candidate:435653019 1 tcp 1845501695 192.168.1.100 9 typ host tcptype active',
    'candidate:435653019 2 tcp 1845501694 192.168.1.100 9 typ host tcptype active',
    'candidate:1853887674 1 udp 2113667327 172.20.10.2 54402 typ host',
    'candidate:1853887674 2 udp 2113667326 172.20.10.2 54403 typ host'
];

class DemoScenarios {
    constructor() {
        this.currentScenario = null;
        this.scenarioSteps = [];
        this.currentStep = 0;
    }

    // Predefined test scenarios
    getScenarios() {
        return [
            {
                name: 'Basic Voice Call',
                description: 'Simple two-party voice call',
                steps: [
                    { action: 'initiate', from: 0, to: 1, callType: 'VOICE' },
                    { action: 'signaling_offer', from: 0, to: 1 },
                    { action: 'accept', from: 1, callSessionId: 'current' },
                    { action: 'signaling_answer', from: 1, to: 0 },
                    { action: 'ice_exchange', from: 0, to: 1, count: 3 },
                    { action: 'ice_exchange', from: 1, to: 0, count: 3 },
                    { action: 'wait', duration: 5000 },
                    { action: 'end', from: 0, callSessionId: 'current' }
                ]
            },
            {
                name: 'Call Rejection',
                description: 'Incoming call gets rejected',
                steps: [
                    { action: 'initiate', from: 0, to: 1, callType: 'VOICE' },
                    { action: 'wait', duration: 2000 },
                    { action: 'reject', from: 1, callSessionId: 'current' }
                ]
            },
            {
                name: 'Busy Call',
                description: 'Call when user is already busy',
                steps: [
                    { action: 'initiate', from: 0, to: 1, callType: 'VOICE' },
                    { action: 'accept', from: 1, callSessionId: 'current' },
                    { action: 'initiate', from: 2, to: 1, callType: 'VOICE', expectError: true }
                ]
            },
            {
                name: 'Multiple ICE Candidates',
                description: 'Heavy signaling exchange',
                steps: [
                    { action: 'initiate', from: 0, to: 1, callType: 'VOICE' },
                    { action: 'signaling_offer', from: 0, to: 1 },
                    { action: 'accept', from: 1, callSessionId: 'current' },
                    { action: 'signaling_answer', from: 1, to: 0 },
                    { action: 'ice_exchange', from: 0, to: 1, count: 10 },
                    { action: 'ice_exchange', from: 1, to: 0, count: 10 },
                    { action: 'end', from: 0, callSessionId: 'current' }
                ]
            }
        ];
    }

    async runScenario(scenarioName) {
        const scenario = this.getScenarios().find(s => s.name === scenarioName);
        if (!scenario) {
            throw new Error(`Scenario "${scenarioName}" not found`);
        }

        console.log(`Running scenario: ${scenario.name}`);
        console.log(`Description: ${scenario.description}`);

        this.currentScenario = scenario;
        this.scenarioSteps = scenario.steps;
        this.currentStep = 0;

        let currentCallSessionId = null;

        for (const step of this.scenarioSteps) {
            console.log(`Step ${this.currentStep + 1}: ${step.action}`);
            
            try {
                switch (step.action) {
                    case 'initiate':
                        const response = await this.executeInitiate(step);
                        if (!step.expectError) {
                            currentCallSessionId = response.data.callSessionId;
                        }
                        break;
                    
                    case 'accept':
                        await this.executeAccept(step, currentCallSessionId);
                        break;
                    
                    case 'reject':
                        await this.executeReject(step, currentCallSessionId);
                        break;
                    
                    case 'end':
                        await this.executeEnd(step, currentCallSessionId);
                        currentCallSessionId = null;
                        break;
                    
                    case 'signaling_offer':
                        await this.executeSignaling(step, currentCallSessionId, 'OFFER', SAMPLE_SDP_OFFER);
                        break;
                    
                    case 'signaling_answer':
                        await this.executeSignaling(step, currentCallSessionId, 'ANSWER', SAMPLE_SDP_ANSWER);
                        break;
                    
                    case 'ice_exchange':
                        await this.executeIceExchange(step, currentCallSessionId);
                        break;
                    
                    case 'wait':
                        await this.sleep(step.duration);
                        break;
                    
                    default:
                        console.warn(`Unknown action: ${step.action}`);
                }
                
                this.currentStep++;
                
                // Add small delay between steps
                await this.sleep(500);
                
            } catch (error) {
                if (step.expectError) {
                    console.log(`Expected error occurred: ${error.message}`);
                } else {
                    console.error(`Step failed: ${error.message}`);
                    throw error;
                }
            }
        }

        console.log(`Scenario "${scenarioName}" completed successfully`);
        return { success: true, steps: this.currentStep };
    }

    async executeInitiate(step) {
        const caller = DEMO_USERS[step.from];
        const callee = DEMO_USERS[step.to];
        
        const baseUrl = document.getElementById('baseUrl').value;
        const response = await fetch(baseUrl + '/v1/webrtc/call/initiate', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Identity-Id': caller.id
            },
            body: JSON.stringify({
                calleeId: callee.id,
                callType: step.callType,
                sessionDescription: SAMPLE_SDP_OFFER
            })
        });

        const data = await response.json();
        console.log(`${caller.name} initiated call to ${callee.name}:`, data);
        return data;
    }

    async executeAccept(step, callSessionId) {
        const user = DEMO_USERS[step.from];
        const sessionId = step.callSessionId === 'current' ? callSessionId : step.callSessionId;
        
        const baseUrl = document.getElementById('baseUrl').value;
        const response = await fetch(baseUrl + '/v1/webrtc/call/action', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Identity-Id': user.id
            },
            body: JSON.stringify({
                callSessionId: sessionId,
                action: 'ACCEPTED',
                sessionDescription: SAMPLE_SDP_ANSWER
            })
        });

        const data = await response.json();
        console.log(`${user.name} accepted call:`, data);
        return data;
    }

    async executeReject(step, callSessionId) {
        const user = DEMO_USERS[step.from];
        const sessionId = step.callSessionId === 'current' ? callSessionId : step.callSessionId;
        
        const baseUrl = document.getElementById('baseUrl').value;
        const response = await fetch(baseUrl + '/v1/webrtc/call/action', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Identity-Id': user.id
            },
            body: JSON.stringify({
                callSessionId: sessionId,
                action: 'REJECTED'
            })
        });

        const data = await response.json();
        console.log(`${user.name} rejected call:`, data);
        return data;
    }

    async executeEnd(step, callSessionId) {
        const user = DEMO_USERS[step.from];
        const sessionId = step.callSessionId === 'current' ? callSessionId : step.callSessionId;
        
        const baseUrl = document.getElementById('baseUrl').value;
        const response = await fetch(baseUrl + '/v1/webrtc/call/action', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Identity-Id': user.id
            },
            body: JSON.stringify({
                callSessionId: sessionId,
                action: 'ENDED'
            })
        });

        const data = await response.json();
        console.log(`${user.name} ended call:`, data);
        return data;
    }

    async executeSignaling(step, callSessionId, type, payload) {
        const sender = DEMO_USERS[step.from];
        const receiver = DEMO_USERS[step.to];
        
        const baseUrl = document.getElementById('baseUrl').value;
        const response = await fetch(baseUrl + '/v1/webrtc/signaling/send', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'X-Identity-Id': sender.id
            },
            body: JSON.stringify({
                callSessionId: callSessionId,
                receiverId: receiver.id,
                type: type,
                payload: payload
            })
        });

        const data = await response.json();
        console.log(`${sender.name} sent ${type} to ${receiver.name}:`, data);
        return data;
    }

    async executeIceExchange(step, callSessionId) {
        const count = step.count || 1;
        for (let i = 0; i < count; i++) {
            const candidate = SAMPLE_ICE_CANDIDATES[i % SAMPLE_ICE_CANDIDATES.length];
            await this.executeSignaling(step, callSessionId, 'ICE_CANDIDATE', candidate);
            await this.sleep(100); // Small delay between candidates
        }
    }

    sleep(ms) {
        return new Promise(resolve => setTimeout(resolve, ms));
    }

    // Fill demo user data into form
    fillDemoUser(userIndex = 0) {
        const user = DEMO_USERS[userIndex];
        document.getElementById('userId').value = user.id;
        showNotification(`Set user to ${user.name} (${user.role})`, 'info');
    }

    fillDemoCallee(userIndex = 1) {
        const user = DEMO_USERS[userIndex];
        document.getElementById('calleeId').value = user.id;
        document.getElementById('receiverId').value = user.id;
        showNotification(`Set callee/receiver to ${user.name} (${user.role})`, 'info');
    }

    fillSampleSDP() {
        document.getElementById('signalingPayload').value = SAMPLE_SDP_OFFER;
        showNotification('Filled sample SDP offer', 'info');
    }
}

// Global instance
window.demoScenarios = new DemoScenarios();

// UI helper functions
function fillDemoUser(index) {
    window.demoScenarios.fillDemoUser(index);
}

function fillDemoCallee(index) {
    window.demoScenarios.fillDemoCallee(index);
}

function fillSampleSDP() {
    window.demoScenarios.fillSampleSDP();
}

function runDemoScenario(scenarioName) {
    window.demoScenarios.runScenario(scenarioName)
        .then(result => {
            showNotification(`Scenario "${scenarioName}" completed: ${result.steps} steps`, 'success');
        })
        .catch(error => {
            showNotification(`Scenario failed: ${error.message}`, 'error');
        });
}

// Export for use in main page
window.DEMO_USERS = DEMO_USERS;
window.SAMPLE_SDP_OFFER = SAMPLE_SDP_OFFER;
window.SAMPLE_SDP_ANSWER = SAMPLE_SDP_ANSWER;
window.SAMPLE_ICE_CANDIDATES = SAMPLE_ICE_CANDIDATES; 