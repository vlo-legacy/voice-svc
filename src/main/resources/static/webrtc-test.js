// Advanced WebRTC Testing Functions
class WebRTCTester {
    constructor() {
        this.testSessions = new Map();
        this.testResults = [];
    }

    // Generate test data
    generateTestCall() {
        return {
            callerId: this.generateUUID(),
            calleeId: this.generateUUID(),
            callType: Math.random() > 0.5 ? 'VOICE' : 'VIDEO',
            sessionDescription: this.generateMockSDP()
        };
    }

    generateUUID() {
        return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(  /[xy]/g, function(c) {
            var r = Math.random() * 16 | 0, v = c == 'x' ? r : (r & 0x3 | 0x8);
            return v.toString(16);
        });
    }

    generateMockSDP() {
        return `v=0
o=- ${Date.now()} ${Date.now()} IN IP4 127.0.0.1
s=-
t=0 0
a=group:BUNDLE 0
a=msid-semantic: WMS
m=audio 9 UDP/TLS/RTP/SAVPF 111
c=IN IP4 0.0.0.0
a=rtcp:9 IN IP4 0.0.0.0
a=ice-ufrag:test
a=ice-pwd:testpassword
a=fingerprint:sha-256 00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00:00
a=setup:actpass
a=mid:0
a=sendrecv
a=rtcp-mux
a=rtpmap:111 opus/48000/2`;
    }

    generateMockICE() {
        return `candidate:1 1 UDP 2130706431 192.168.1.100 54400 typ host`;
    }

    // Performance testing
    async runPerformanceTest(callCount = 10) {
        console.log(`Starting performance test with ${callCount} calls...`);
        const startTime = Date.now();
        const promises = [];

        for (let i = 0; i < callCount; i++) {
            const testCall = this.generateTestCall();
            promises.push(this.simulateCallFlow(testCall, i));
        }

        try {
            const results = await Promise.allSettled(promises);
            const endTime = Date.now();
            const duration = endTime - startTime;

            const successful = results.filter(r => r.status === 'fulfilled').length;
            const failed = results.filter(r => r.status === 'rejected').length;

            console.log(`Performance Test Results:
                Total Calls: ${callCount}
                Successful: ${successful}
                Failed: ${failed}
                Duration: ${duration}ms
                Average: ${duration/callCount}ms per call`);

            return {
                totalCalls: callCount,
                successful,
                failed,
                duration,
                averagePerCall: duration / callCount
            };
        } catch (error) {
            console.error('Performance test failed:', error);
            throw error;
        }
    }

    async simulateCallFlow(testCall, index) {
        const sessionId = `test-session-${index}-${Date.now()}`;
        
        try {
            // 1. Initiate call
            const initiateResponse = await this.makeTestApiCall('/v1/webrtc/call/initiate', 'POST', {
                calleeId: testCall.calleeId,
                callType: testCall.callType,
                sessionDescription: testCall.sessionDescription
            }, testCall.callerId);

            if (!initiateResponse.success) {
                throw new Error('Failed to initiate call');
            }

            const callSessionId = initiateResponse.data.callSessionId;
            this.testSessions.set(sessionId, { callSessionId, ...testCall });

            // 2. Simulate signaling exchange
            await this.simulateSignalingExchange(callSessionId, testCall.callerId, testCall.calleeId);

            // 3. Accept call
            await this.makeTestApiCall('/v1/webrtc/call/action', 'POST', {
                callSessionId: callSessionId,
                action: 'ACCEPTED',
                sessionDescription: this.generateMockSDP()
            }, testCall.calleeId);

            // 4. Simulate call duration (1-5 seconds)
            await this.sleep(Math.random() * 4000 + 1000);

            // 5. End call
            await this.makeTestApiCall('/v1/webrtc/call/action', 'POST', {
                callSessionId: callSessionId,
                action: 'ENDED'
            }, Math.random() > 0.5 ? testCall.callerId : testCall.calleeId);

            return { sessionId, status: 'completed' };

        } catch (error) {
            console.error(`Test session ${sessionId} failed:`, error);
            throw error;
        }
    }

    async simulateSignalingExchange(callSessionId, callerId, calleeId) {
        // Send offer
        await this.makeTestApiCall('/v1/webrtc/signaling/send', 'POST', {
            callSessionId: callSessionId,
            receiverId: calleeId,
            type: 'OFFER',
            payload: this.generateMockSDP()
        }, callerId);

        // Send answer
        await this.makeTestApiCall('/v1/webrtc/signaling/send', 'POST', {
            callSessionId: callSessionId,
            receiverId: callerId,
            type: 'ANSWER',
            payload: this.generateMockSDP()
        }, calleeId);

        // Exchange ICE candidates
        for (let i = 0; i < 3; i++) {
            await this.makeTestApiCall('/v1/webrtc/signaling/send', 'POST', {
                callSessionId: callSessionId,
                receiverId: calleeId,
                type: 'ICE_CANDIDATE',
                payload: this.generateMockICE()
            }, callerId);

            await this.makeTestApiCall('/v1/webrtc/signaling/send', 'POST', {
                callSessionId: callSessionId,
                receiverId: callerId,
                type: 'ICE_CANDIDATE',
                payload: this.generateMockICE()
            }, calleeId);
        }
    }

    async makeTestApiCall(endpoint, method, body, userId) {
        const baseUrl = document.getElementById('baseUrl').value;
        
        const options = {
            method: method,
            headers: {
                'Content-Type': 'application/json',
                'X-Identity-Id': userId
            }
        };

        if (body) {
            options.body = JSON.stringify(body);
        }

        const response = await fetch(baseUrl + endpoint, options);
        return await response.json();
    }

    sleep(ms) {
        return new Promise(resolve => setTimeout(resolve, ms));
    }

    // Stress testing
    async runStressTest(concurrentCalls = 5, duration = 30000) {
        console.log(`Starting stress test with ${concurrentCalls} concurrent calls for ${duration}ms...`);
        const startTime = Date.now();
        const activeCalls = new Set();
        let totalCalls = 0;
        let successfulCalls = 0;
        let failedCalls = 0;

        const interval = setInterval(async () => {
            if (activeCalls.size < concurrentCalls) {
                const testCall = this.generateTestCall();
                const callPromise = this.simulateCallFlow(testCall, totalCalls++)
                    .then(() => {
                        successfulCalls++;
                        activeCalls.delete(callPromise);
                    })
                    .catch(() => {
                        failedCalls++;
                        activeCalls.delete(callPromise);
                    });
                
                activeCalls.add(callPromise);
            }
        }, 1000);

        await this.sleep(duration);
        clearInterval(interval);

        // Wait for remaining calls to complete
        await Promise.allSettled(Array.from(activeCalls));

        const endTime = Date.now();
        const actualDuration = endTime - startTime;

        console.log(`Stress Test Results:
            Duration: ${actualDuration}ms
            Total Calls: ${totalCalls}
            Successful: ${successfulCalls}
            Failed: ${failedCalls}
            Success Rate: ${(successfulCalls / totalCalls * 100).toFixed(2)}%
            Calls per second: ${(totalCalls / (actualDuration / 1000)).toFixed(2)}`);

        return {
            duration: actualDuration,
            totalCalls,
            successfulCalls,
            failedCalls,
            successRate: successfulCalls / totalCalls * 100,
            callsPerSecond: totalCalls / (actualDuration / 1000)
        };
    }

    // WebSocket stress test
    async testWebSocketConnections(connections = 10) {
        console.log(`Testing ${connections} WebSocket connections...`);
        const baseUrl = document.getElementById('baseUrl').value;
        const sockets = [];
        const connectedCount = { value: 0 };

        for (let i = 0; i < connections; i++) {
            const userId = this.generateUUID();
            const socket = new SockJS(baseUrl + '/ws');
            const client = Stomp.over(socket);

            const promise = new Promise((resolve, reject) => {
                client.connect({
                    'userId': userId
                }, () => {
                    connectedCount.value++;
                    console.log(`WebSocket ${i + 1} connected`);
                    
                    // Subscribe to topics
                    client.subscribe('/user/queue/call-notifications', () => {});
                    client.subscribe('/user/queue/signaling', () => {});
                    
                    resolve(client);
                }, (error) => {
                    console.error(`WebSocket ${i + 1} failed:`, error);
                    reject(error);
                });
            });

            sockets.push(promise);
        }

        try {
            const clients = await Promise.allSettled(sockets);
            const successful = clients.filter(c => c.status === 'fulfilled').length;
            
            console.log(`WebSocket Test Results:
                Attempted: ${connections}
                Connected: ${successful}
                Failed: ${connections - successful}
                Success Rate: ${(successful / connections * 100).toFixed(2)}%`);

            // Disconnect all clients
            clients.forEach(result => {
                if (result.status === 'fulfilled') {
                    result.value.disconnect();
                }
            });

            return {
                attempted: connections,
                connected: successful,
                failed: connections - successful,
                successRate: successful / connections * 100
            };

        } catch (error) {
            console.error('WebSocket stress test failed:', error);
            throw error;
        }
    }

    // Generate test report
    generateTestReport() {
        const report = {
            timestamp: new Date().toISOString(),
            testResults: this.testResults,
            summary: {
                totalTests: this.testResults.length,
                averageCallDuration: this.testResults.reduce((sum, test) => sum + (test.averagePerCall || 0), 0) / this.testResults.length
            }
        };

        console.log('Test Report:', JSON.stringify(report, null, 2));
        return report;
    }
}

// Global instance
window.webrtcTester = new WebRTCTester();

// Helper functions for the UI
function runQuickPerformanceTest() {
    webrtcTester.runPerformanceTest(5)
        .then(result => {
            showNotification(`Performance test completed: ${result.successful}/${result.totalCalls} successful`, 'success');
            webrtcTester.testResults.push({ type: 'performance', ...result });
        })
        .catch(error => {
            showNotification('Performance test failed: ' + error.message, 'error');
        });
}

function runStressTest() {
    webrtcTester.runStressTest(3, 10000)
        .then(result => {
            showNotification(`Stress test completed: ${result.successRate.toFixed(1)}% success rate`, 'success');
            webrtcTester.testResults.push({ type: 'stress', ...result });
        })
        .catch(error => {
            showNotification('Stress test failed: ' + error.message, 'error');
        });
}

function testWebSocketConnections() {
    webrtcTester.testWebSocketConnections(5)
        .then(result => {
            showNotification(`WebSocket test: ${result.connected}/${result.attempted} connected`, 'success');
            webrtcTester.testResults.push({ type: 'websocket', ...result });
        })
        .catch(error => {
            showNotification('WebSocket test failed: ' + error.message, 'error');
        });
}

function downloadTestReport() {
    const report = webrtcTester.generateTestReport();
    const blob = new Blob([JSON.stringify(report, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `webrtc-test-report-${Date.now()}.json`;
    a.click();
    URL.revokeObjectURL(url);
} 