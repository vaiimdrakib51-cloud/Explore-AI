package com.cyberaccount.ai.data

import android.content.Context
import android.net.Uri
import com.cyberaccount.ai.model.ActivityLogEntry
import com.cyberaccount.ai.model.ApprovedIntegration
import com.cyberaccount.ai.model.LiveWorkflowState
import com.cyberaccount.ai.model.LogLevel
import com.cyberaccount.ai.model.NotificationEntry
import com.cyberaccount.ai.model.OtpChallenge
import com.cyberaccount.ai.model.WorkflowItem
import com.cyberaccount.ai.model.WorkflowStatus
import com.cyberaccount.ai.model.WorkflowType
import com.cyberaccount.ai.notifications.CyberNotificationManager
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

interface CyberRepository {
    val isFirebaseConnected: StateFlow<Boolean>
    val firebaseStatusLabel: StateFlow<String>
    val isDemoMode: StateFlow<Boolean>
    val workflows: StateFlow<List<WorkflowItem>>
    val activityLogs: StateFlow<List<ActivityLogEntry>>
    val notifications: StateFlow<List<NotificationEntry>>
    val approvedIntegrations: StateFlow<List<ApprovedIntegration>>
    val liveWorkflowState: StateFlow<LiveWorkflowState>
    val otpChallenge: StateFlow<OtpChallenge>
    val footerTerminalLines: StateFlow<List<String>>

    fun appendLog(message: String, level: LogLevel = LogLevel.INFO, isDemoSample: Boolean = false)
    fun validateWebsiteUrl(rawUrl: String): Pair<Boolean, String>
    fun startWorkflow(type: WorkflowType, targetLabel: String? = null)
    fun cancelActiveWorkflow()
    fun submitManualOtp(otpCode: String): Boolean
    fun cancelManualOtp()
    fun setDemoMode(enabled: Boolean)
    fun clearAuditLogs()
}

class FirebaseCyberRepository(
    context: Context,
    private val notificationManager: CyberNotificationManager
) : CyberRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val timeLock = Any()
    private val clockFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _isFirebaseConnected = MutableStateFlow(false)
    override val isFirebaseConnected: StateFlow<Boolean> = _isFirebaseConnected.asStateFlow()

    private val _firebaseStatusLabel = MutableStateFlow("INITIALIZING")
    override val firebaseStatusLabel: StateFlow<String> = _firebaseStatusLabel.asStateFlow()

    private val _isDemoMode = MutableStateFlow(false)
    override val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    private val _workflows = MutableStateFlow(initialWorkflows())
    override val workflows: StateFlow<List<WorkflowItem>> = _workflows.asStateFlow()

    private val _activityLogs = MutableStateFlow<List<ActivityLogEntry>>(emptyList())
    override val activityLogs: StateFlow<List<ActivityLogEntry>> = _activityLogs.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationEntry>>(emptyList())
    override val notifications: StateFlow<List<NotificationEntry>> = _notifications.asStateFlow()

    private val _approvedIntegrations = MutableStateFlow(defaultAllowlist())
    override val approvedIntegrations: StateFlow<List<ApprovedIntegration>> = _approvedIntegrations.asStateFlow()

    private val _liveWorkflowState = MutableStateFlow(LiveWorkflowState())
    override val liveWorkflowState: StateFlow<LiveWorkflowState> = _liveWorkflowState.asStateFlow()

    private val _otpChallenge = MutableStateFlow(OtpChallenge())
    override val otpChallenge: StateFlow<OtpChallenge> = _otpChallenge.asStateFlow()

    private val _footerTerminalLines = MutableStateFlow(
        listOf(
            "CYBER ACCOUNT AI SYSTEM READY",
            "Initializing Security Context...",
            "Waiting For Next Workflow...",
            "User Authorization Required"
        )
    )
    override val footerTerminalLines: StateFlow<List<String>> = _footerTerminalLines.asStateFlow()

    private var activeJob: Job? = null
    private var activeWorkflowType: WorkflowType? = null
    private var firestoreDb: FirebaseFirestore? = null

    init {
        appendLog("System Initialized", LogLevel.INFO)
        observeFirebaseState(context.applicationContext)
    }

    private fun observeFirebaseState(appContext: Context) {
        val apps = FirebaseApp.getApps(appContext)
        if (apps.isEmpty()) {
            _isFirebaseConnected.value = false
            _firebaseStatusLabel.value = "DEMO [NO CONFIG]"
            _isDemoMode.value = true
            _footerTerminalLines.value = listOf(
                "CYBER ACCOUNT AI SYSTEM READY",
                "Local Sandbox Active [Demo Mode]",
                "Waiting For Next Workflow...",
                "User Authorization Required"
            )
            appendLog("Demo Mode active (sample workflow telemetry)", LogLevel.DEMO, isDemoSample = true)
            recordNotification(
                title = "LOCAL DEMO MODE",
                detail = "Sample workflow events are tagged [DEMO]. Add google-services.json for live Firebase sync.",
                level = LogLevel.DEMO
            )
            return
        }

        try {
            firestoreDb = FirebaseFirestore.getInstance()
            val connRef = FirebaseDatabase.getInstance().getReference(".info/connected")
            connRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val online = snapshot.getValue(Boolean::class.java) == true
                    _isFirebaseConnected.value = online
                    _firebaseStatusLabel.value = if (online) "CONNECTED" else "STANDBY"
                    _footerTerminalLines.value = listOf(
                        "CYBER ACCOUNT AI SYSTEM READY",
                        if (online) "Firebase Connection Established" else "Firebase Link Reconnecting...",
                        "Waiting For Next Workflow...",
                        "User Authorization Required"
                    )
                    if (online) {
                        appendLog("Firebase Connected", LogLevel.SUCCESS)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    _isFirebaseConnected.value = false
                    _firebaseStatusLabel.value = "LINK ERROR"
                    appendLog("Firebase observer error: ${error.message}", LogLevel.ERROR)
                }
            })
        } catch (ex: Exception) {
            _isFirebaseConnected.value = false
            _firebaseStatusLabel.value = "OFFLINE"
            appendLog("Firebase init fallback: ${ex.localizedMessage ?: "Unknown"}", LogLevel.WARNING)
        }
    }

    override fun appendLog(message: String, level: LogLevel, isDemoSample: Boolean) {
        val entry = ActivityLogEntry(
            id = UUID.randomUUID().toString(),
            timestamp = currentTimeStamp(),
            message = message,
            level = level,
            isDemoSample = isDemoSample
        )
        _activityLogs.update { current -> (current + entry).takeLast(120) }

        if (_isFirebaseConnected.value && !isDemoSample) {
            try {
                firestoreDb?.collection("cyber_audit_logs")?.add(
                    mapOf(
                        "timestamp" to entry.timestamp,
                        "message" to entry.message,
                        "level" to entry.level.name
                    )
                )
            } catch (_: Exception) {
                // Non-blocking audit sync
            }
        }
    }

    override fun validateWebsiteUrl(rawUrl: String): Pair<Boolean, String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            appendLog("URL validation failed: empty input", LogLevel.WARNING)
            return false to "ERROR: URL INPUT REQUIRED"
        }

        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val uri = try {
            Uri.parse(normalized)
        } catch (_: Exception) {
            null
        }

        val host = uri?.host?.lowercase(Locale.US).orEmpty()
        if (host.isBlank() || uri?.scheme != "https") {
            appendLog("Rejected non-HTTPS URL: $trimmed", LogLevel.ERROR)
            return false to "DENIED: HTTPS PROTOCOL REQUIRED"
        }

        val matched = _approvedIntegrations.value.firstOrNull {
            it.isAuthorized && (host == it.host || host.endsWith(".${it.host}"))
        }

        return if (matched != null) {
            appendLog("Authorized integration verified: ${matched.host}", LogLevel.SUCCESS)
            true to "APPROVED: ${matched.displayName.uppercase(Locale.US)} [${matched.host}]"
        } else {
            appendLog("Unauthorized host blocked: $host", LogLevel.ERROR)
            false to "BLOCKED: HOST NOT IN APPROVED ALLOWLIST"
        }
    }

    override fun startWorkflow(type: WorkflowType, targetLabel: String?) {
        activeJob?.cancel()
        activeWorkflowType = type
        val demoTag = _isDemoMode.value
        val target = targetLabel?.takeIf { it.isNotBlank() } ?: type.title

        updateWorkflowStatus(type, WorkflowStatus.RUNNING)
        appendLog("${type.title} Selected ($target)", LogLevel.INFO, isDemoSample = demoTag)
        appendLog("Workflow Started: ${type.title}", LogLevel.INFO, isDemoSample = demoTag)

        notificationManager.notifyWorkflowEvent(
            title = "WORKFLOW ACTIVE // ${type.title.uppercase(Locale.US)}",
            message = "Executing authorization pipeline for $target"
        )
        recordNotification(
            title = "WORKFLOW STARTED",
            detail = "${type.title} running on $target",
            level = LogLevel.INFO
        )

        activeJob = scope.launch {
            _liveWorkflowState.value = LiveWorkflowState(
                workflowName = type.title.uppercase(Locale.US),
                status = WorkflowStatus.RUNNING,
                currentStep = "INITIALIZING SECURE SESSION",
                progress = 0.22f,
                isRunning = true,
                canCancel = true,
                requiresManualOtp = false
            )
            delay(900)

            _liveWorkflowState.update {
                it.copy(
                    currentStep = "VALIDATING INTEGRATION POLICY",
                    progress = 0.50f
                )
            }
            delay(900)

            if (type == WorkflowType.WEBSITE_REGISTRATION ||
                type == WorkflowType.EMAIL_VERIFICATION ||
                type == WorkflowType.PHONE_VERIFICATION
            ) {
                _otpChallenge.value = OtpChallenge(
                    serviceName = target,
                    userEmail = "operator@cyberaccount.ai",
                    maskedPhone = "+880 •••• ••••84",
                    statusText = "WAITING FOR USER"
                )
                _liveWorkflowState.update {
                    it.copy(
                        currentStep = "WAITING FOR USER VERIFICATION",
                        progress = 0.72f,
                        requiresManualOtp = true
                    )
                }
                appendLog("Waiting For User Verification", LogLevel.WARNING, isDemoSample = demoTag)
                notificationManager.notifyManualOtpRequired(target)
                recordNotification(
                    title = "USER AUTHORIZATION REQUIRED",
                    detail = "Manual OTP input awaited for $target",
                    level = LogLevel.WARNING
                )
            } else {
                delay(800)
                finalizeWorkflowSuccess(type, demoTag)
            }
        }
    }

    override fun cancelActiveWorkflow() {
        activeJob?.cancel()
        val type = activeWorkflowType
        if (type != null) {
            updateWorkflowStatus(type, WorkflowStatus.FAILED)
        }
        _liveWorkflowState.value = LiveWorkflowState(
            workflowName = type?.title?.uppercase(Locale.US) ?: "WORKFLOW",
            status = WorkflowStatus.FAILED,
            currentStep = "CANCELLED BY OPERATOR",
            progress = 0f,
            isRunning = false,
            canCancel = false,
            requiresManualOtp = false
        )
        appendLog("Workflow Cancelled By Operator", LogLevel.WARNING, isDemoSample = _isDemoMode.value)
        recordNotification(
            title = "WORKFLOW ABORTED",
            detail = "Execution halted by operator command.",
            level = LogLevel.WARNING
        )
    }

    override fun submitManualOtp(otpCode: String): Boolean {
        val cleaned = otpCode.trim()
        if (cleaned.length !in 4..8 || !cleaned.all { it.isDigit() }) {
            _otpChallenge.update { it.copy(statusText = "INVALID OTP FORMAT [4-8 DIGITS]") }
            return false
        }

        // Security rule: OTP value is NEVER logged, stored in history, or persisted to Firebase.
        val demoTag = _isDemoMode.value
        appendLog("Manual OTP Submitted", LogLevel.INFO, isDemoSample = demoTag)
        _otpChallenge.update { it.copy(statusText = "VERIFICATION COMPLETED") }

        val type = activeWorkflowType ?: WorkflowType.PHONE_VERIFICATION
        scope.launch {
            _liveWorkflowState.update {
                it.copy(
                    currentStep = "VERIFYING AUTHORIZATION TOKEN",
                    progress = 0.90f,
                    requiresManualOtp = false
                )
            }
            delay(500)
            finalizeWorkflowSuccess(type, demoTag)
        }
        return true
    }

    override fun cancelManualOtp() {
        _otpChallenge.update { it.copy(statusText = "VERIFICATION CANCELLED") }
        cancelActiveWorkflow()
    }

    override fun setDemoMode(enabled: Boolean) {
        _isDemoMode.value = enabled
        appendLog(
            message = if (enabled) "Demo Mode Enabled" else "Demo Mode Disabled",
            level = if (enabled) LogLevel.DEMO else LogLevel.INFO,
            isDemoSample = enabled
        )
    }

    override fun clearAuditLogs() {
        _activityLogs.value = emptyList()
        _notifications.value = emptyList()
        appendLog("Local terminal log buffer cleared", LogLevel.INFO)
    }

    private fun finalizeWorkflowSuccess(type: WorkflowType, demoTag: Boolean) {
        updateWorkflowStatus(type, WorkflowStatus.COMPLETED)
        _liveWorkflowState.value = LiveWorkflowState(
            workflowName = type.title.uppercase(Locale.US),
            status = WorkflowStatus.COMPLETED,
            currentStep = "VERIFICATION COMPLETED",
            progress = 1.0f,
            isRunning = false,
            canCancel = false,
            requiresManualOtp = false
        )
        appendLog("Verification Completed", LogLevel.SUCCESS, isDemoSample = demoTag)
        notificationManager.notifyWorkflowEvent(
            title = "WORKFLOW COMPLETED",
            message = "${type.title} finished successfully."
        )
        recordNotification(
            title = "VERIFICATION COMPLETED",
            detail = "${type.title} authorized and completed.",
            level = LogLevel.SUCCESS
        )
    }

    private fun updateWorkflowStatus(type: WorkflowType, newStatus: WorkflowStatus) {
        _workflows.update { items ->
            items.map { item ->
                if (item.type == type) item.copy(status = newStatus) else item
            }
        }
    }

    private fun recordNotification(title: String, detail: String, level: LogLevel) {
        val item = NotificationEntry(
            id = UUID.randomUUID().toString(),
            timestamp = currentTimeStamp(),
            title = title,
            detail = detail,
            level = level
        )
        _notifications.update { current -> (listOf(item) + current).take(20) }
    }

    private fun currentTimeStamp(): String = synchronized(timeLock) {
        clockFormatter.format(Date())
    }

    private fun initialWorkflows(): List<WorkflowItem> = listOf(
        WorkflowItem(
            id = "wf_web",
            type = WorkflowType.WEBSITE_REGISTRATION,
            name = "Website Registration",
            description = "Authorized portal onboarding & HTTPS policy validation",
            status = WorkflowStatus.PENDING
        ),
        WorkflowItem(
            id = "wf_android",
            type = WorkflowType.ANDROID_APP_INTEGRATION,
            name = "Android App Integration",
            description = "Package signature & local node telemetry verification",
            status = WorkflowStatus.PENDING
        ),
        WorkflowItem(
            id = "wf_email",
            type = WorkflowType.EMAIL_VERIFICATION,
            name = "Email Verification",
            description = "Manual user-authorized email token confirmation",
            status = WorkflowStatus.PENDING
        ),
        WorkflowItem(
            id = "wf_phone",
            type = WorkflowType.PHONE_VERIFICATION,
            name = "Phone Verification",
            description = "Manual operator OTP input without SMS auto-access",
            status = WorkflowStatus.PENDING
        ),
        WorkflowItem(
            id = "wf_setup",
            type = WorkflowType.ACCOUNT_SETUP,
            name = "Account Setup",
            description = "Finalize security profile & Firebase session link",
            status = WorkflowStatus.PENDING
        )
    )

    private fun defaultAllowlist(): List<ApprovedIntegration> = listOf(
        ApprovedIntegration("portal.cyberaccount.ai", "Cyber Account Portal"),
        ApprovedIntegration("auth.cyberaccount.ai", "Cyber Auth Gateway"),
        ApprovedIntegration("accounts.google.com", "Google Identity Services"),
        ApprovedIntegration("github.com", "GitHub Developer OAuth")
    )
}
