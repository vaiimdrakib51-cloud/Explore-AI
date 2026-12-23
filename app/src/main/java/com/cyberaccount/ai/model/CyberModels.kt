package com.cyberaccount.ai.model

enum class WorkflowStatus(val label: String) {
    PENDING("PENDING"),
    RUNNING("RUNNING"),
    COMPLETED("COMPLETED"),
    FAILED("FAILED")
}

enum class WorkflowType(val routeKey: String, val title: String) {
    WEBSITE_REGISTRATION("website", "Website Registration"),
    ANDROID_APP_INTEGRATION("android_app", "Android App Integration"),
    EMAIL_VERIFICATION("email_verify", "Email Verification"),
    PHONE_VERIFICATION("phone_verify", "Phone Verification"),
    ACCOUNT_SETUP("account_setup", "Account Setup")
}

data class WorkflowItem(
    val id: String,
    val type: WorkflowType,
    val name: String,
    val description: String,
    val status: WorkflowStatus
)

enum class MetricSeverity { NORMAL, WARNING, ERROR, MUTED }

data class SystemMetric(
    val label: String,
    val value: String,
    val detail: String,
    val severity: MetricSeverity = MetricSeverity.NORMAL
)

data class DeviceTelemetry(
    val cpuUsageLabel: String,
    val cpuDetail: String,
    val cpuSeverity: MetricSeverity,
    val memoryUsageLabel: String,
    val memoryDetail: String,
    val memoryRatio: Float,
    val memorySeverity: MetricSeverity,
    val networkStatus: String,
    val networkDetail: String,
    val networkSeverity: MetricSeverity,
    val systemHealthRatio: Float
)

enum class LogLevel { INFO, SUCCESS, WARNING, ERROR, DEMO }

data class ActivityLogEntry(
    val id: String,
    val timestamp: String,
    val message: String,
    val level: LogLevel = LogLevel.INFO,
    val isDemoSample: Boolean = false
)

data class NotificationEntry(
    val id: String,
    val timestamp: String,
    val title: String,
    val detail: String,
    val level: LogLevel
)

data class ApprovedIntegration(
    val host: String,
    val displayName: String,
    val protocol: String = "HTTPS",
    val isAuthorized: Boolean = true
)

data class LiveWorkflowState(
    val workflowName: String = "IDLE",
    val status: WorkflowStatus = WorkflowStatus.PENDING,
    val currentStep: String = "AWAITING EXECUTION COMMAND",
    val progress: Float = 0f,
    val isRunning: Boolean = false,
    val canCancel: Boolean = false,
    val requiresManualOtp: Boolean = false
)

data class OtpChallenge(
    val serviceName: String = "portal.cyberaccount.ai",
    val userEmail: String = "operator@cyberaccount.ai",
    val maskedPhone: String = "+880 •••• ••••84",
    val statusText: String = "WAITING FOR USER"
)
