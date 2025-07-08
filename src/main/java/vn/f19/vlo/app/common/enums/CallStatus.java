package vn.f19.vlo.app.common.enums;

public enum CallStatus {
    INITIATED,    // Call has been initiated
    RINGING,      // Call is ringing on the callee side
    ACCEPTED,     // Call has been accepted by callee
    ACTIVE,       // Call is currently active/in progress
    ENDED,        // Call has ended normally
    REJECTED,     // Call was rejected by callee
    MISSED,       // Call was not answered
    BUSY,         // Callee was busy
    FAILED,       // Call failed due to technical issues
    CANCELLED     // Call was cancelled by caller before being answered
} 