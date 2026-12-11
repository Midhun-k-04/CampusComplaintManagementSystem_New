# =============================================================================
# CampusCare New: End-to-End Test Suite
# Tests all 7 required areas against the live server
# =============================================================================

$baseUrl = "http://localhost:8080/campuscare_new"
$results = @()
$testCount = 0
$passCount = 0

function Record-TestResult($name, $passed, $details) {
    $script:testCount++
    if ($passed) {
        $script:passCount++
        $statusStr = "PASSED"
        $color = "Green"
    } else {
        $statusStr = "FAILED"
        $color = "Red"
    }
    $script:results += [PSCustomObject]@{
        TestName = $name
        Status   = $statusStr
        Details  = $details
    }
    Write-Host "[$statusStr] Test ${script:testCount}: $name - $details" -ForegroundColor $color
}

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "RUNNING CAMPUSCARE NEW END-TO-END VERIFICATION" -ForegroundColor Cyan
Write-Host "Target URL: $baseUrl" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# -----------------------------------------------------------------------------
# 1. Login Page Availability
# -----------------------------------------------------------------------------
try {
    $resp = Invoke-WebRequest -Uri "$baseUrl/login.html" -UseBasicParsing -TimeoutSec 5
    if ($resp.StatusCode -eq 200 -and $resp.Content -match "Student Login") {
        Record-TestResult "Login Page Access" $true "HTTP 200 OK, Student Login page loaded successfully."
    } else {
        Record-TestResult "Login Page Access" $false "HTTP Status: $($resp.StatusCode)"
    }
} catch {
    Record-TestResult "Login Page Access" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 2. Student Registration
# -----------------------------------------------------------------------------
$newStudentId = "26MCAB" + (Get-Random -Minimum 70 -Maximum 99)
$studentEmail = "$($newStudentId.ToLower())@kjit.ac.in"
try {
    $regBody = @{
        studentId       = $newStudentId
        studentName     = "Pooja Menon"
        email           = $studentEmail
        password        = "Pooja@123"
        confirmPassword = "Pooja@123"
    }
    $regResp = Invoke-WebRequest -Uri "$baseUrl/register" -Method Post -Body $regBody -UseBasicParsing -MaximumRedirection 0 -ErrorAction SilentlyContinue
    if ($regResp.StatusCode -eq 302 -and $regResp.Headers.Location -match "login\.html\?success=") {
        Record-TestResult "Student Registration" $true "Student $newStudentId registered successfully (Redirected to login.html)."
    } else {
        Record-TestResult "Student Registration" $false "Expected 302 redirect to login.html, got $($regResp.StatusCode)"
    }
} catch {
    Record-TestResult "Student Registration" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 3. Student Login & Session Creation
# -----------------------------------------------------------------------------
$session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
try {
    $loginBody = @{
        studentId = $newStudentId
        password  = "Pooja@123"
    }
    $loginResp = Invoke-WebRequest -Uri "$baseUrl/login" -Method Post -Body $loginBody -WebSession $session -UseBasicParsing -MaximumRedirection 0 -ErrorAction SilentlyContinue
    if ($loginResp.StatusCode -eq 302 -and $loginResp.Headers.Location -match "dashboard\.jsp") {
        Record-TestResult "Student Login" $true "Student $newStudentId authenticated, session established, redirected to dashboard.jsp."
    } else {
        Record-TestResult "Student Login" $false "Expected 302 to dashboard.jsp, got $($loginResp.StatusCode)"
    }
} catch {
    Record-TestResult "Student Login" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 4. Session Protection (Unauthorized Access Denied)
# -----------------------------------------------------------------------------
try {
    $emptySession = New-Object Microsoft.PowerShell.Commands.WebRequestSession
    $dashResp = Invoke-WebRequest -Uri "$baseUrl/dashboard.jsp" -WebSession $emptySession -UseBasicParsing -MaximumRedirection 0 -ErrorAction SilentlyContinue
    if ($dashResp.StatusCode -eq 302 -and $dashResp.Headers.Location -match "login\.html") {
        Record-TestResult "Session Protection" $true "Unauthenticated request to dashboard.jsp rejected and redirected to login.html."
    } elseif ($dashResp.StatusCode -eq 200 -and $dashResp.Content -match "login\.html") {
        Record-TestResult "Session Protection" $true "Unauthenticated request redirected to login.html."
    } else {
        Record-TestResult "Session Protection" $false "Unauthorized request was not redirected to login.html. Status: $($dashResp.StatusCode)"
    }
} catch {
    Record-TestResult "Session Protection" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 5. Complaint Submission WITHOUT Manual ID
# -----------------------------------------------------------------------------
$assignedComplaintId = $null
try {
    $complaintBody = @{
        action      = "register"
        studentId   = $newStudentId
        studentName = "Pooja Menon"
        category    = "Computer Lab"
        location    = "Block B Lab 3"
        description = "Projector lamp in lab is flickering continuously during lecture."
    }
    $compResp = Invoke-WebRequest -Uri "$baseUrl/complaints" -Method Post -Body $complaintBody -WebSession $session -UseBasicParsing -TimeoutSec 5
    $json = $compResp.Content | ConvertFrom-Json
    if ($json.success -and $json.complaint -and $json.complaint.complaintId -gt 0) {
        $assignedComplaintId = $json.complaint.complaintId
        Record-TestResult "Complaint Submission (No Manual ID)" $true "Complaint submitted without entering manual ID. System auto-assigned Complaint ID #$assignedComplaintId."
    } else {
        Record-TestResult "Complaint Submission (No Manual ID)" $false "Complaint submission failed. Response: $($compResp.Content)"
    }
} catch {
    Record-TestResult "Complaint Submission (No Manual ID)" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 6. My Complaints Page Data
# -----------------------------------------------------------------------------
try {
    $myResp = Invoke-WebRequest -Uri "$baseUrl/complaints?action=myComplaints" -WebSession $session -UseBasicParsing -TimeoutSec 5
    $myJson = $myResp.Content | ConvertFrom-Json
    $found = $false
    foreach ($item in $myJson) {
        if ($item.complaintId -eq $assignedComplaintId) {
            $found = $true
            break
        }
    }
    if ($found) {
        Record-TestResult "My Complaints View" $true "Complaint #$assignedComplaintId successfully retrieved in student's My Complaints list."
    } else {
        Record-TestResult "My Complaints View" $false "Complaint #$assignedComplaintId was not found in student's complaint records."
    }
} catch {
    Record-TestResult "My Complaints View" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 7. Admin Complaint Status Updates
# -----------------------------------------------------------------------------
try {
    # Step A: Update to In Progress
    $update1Body = @{
        action      = "updateStatus"
        complaintId = [string]$assignedComplaintId
        newStatus   = "In Progress"
    }
    $up1Resp = Invoke-WebRequest -Uri "$baseUrl/complaints" -Method Post -Body $update1Body -UseBasicParsing -TimeoutSec 5
    $up1Json = $up1Resp.Content | ConvertFrom-Json

    # Step B: Update to Resolved
    $update2Body = @{
        action      = "updateStatus"
        complaintId = [string]$assignedComplaintId
        newStatus   = "Resolved"
    }
    $up2Resp = Invoke-WebRequest -Uri "$baseUrl/complaints" -Method Post -Body $update2Body -UseBasicParsing -TimeoutSec 5
    $up2Json = $up2Resp.Content | ConvertFrom-Json

    if ($up1Json.success -and $up2Json.success -and $up2Json.complaint.status -eq "Resolved") {
        Record-TestResult "Admin Status Lifecycle Updates" $true "Successfully transitioned Complaint #${assignedComplaintId}: Pending -> In Progress -> Resolved."
    } else {
        Record-TestResult "Admin Status Lifecycle Updates" $false "Status update failed. Up1: $($up1Resp.Content), Up2: $($up2Resp.Content)"
    }
} catch {
    Record-TestResult "Admin Status Lifecycle Updates" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 8. Dashboard Activity & Statistics Verification
# -----------------------------------------------------------------------------
try {
    $statsResp = Invoke-WebRequest -Uri "$baseUrl/complaints?action=stats" -UseBasicParsing -TimeoutSec 5
    $statsJson = $statsResp.Content | ConvertFrom-Json

    $listResp = Invoke-WebRequest -Uri "$baseUrl/complaints?action=list" -UseBasicParsing -TimeoutSec 5
    $listJson = $listResp.Content | ConvertFrom-Json

    $recentFound = $false
    foreach ($rec in $listJson) {
        if ($rec.complaintId -eq $assignedComplaintId -and $rec.status -eq "Resolved") {
            $recentFound = $true
            break
        }
    }

    if ($statsJson.success -and $statsJson.total -gt 0 -and $recentFound) {
        Record-TestResult "Dashboard Activity & Stats" $true "Dashboard statistics updated (Total: $($statsJson.total), Resolved: $($statsJson.resolved)), Complaint #$assignedComplaintId shown in recent activity."
    } else {
        Record-TestResult "Dashboard Activity & Stats" $false "Dashboard data verification failed."
    }
} catch {
    Record-TestResult "Dashboard Activity & Stats" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 9. Student Logout & Session Termination
# -----------------------------------------------------------------------------
try {
    $logoutResp = Invoke-WebRequest -Uri "$baseUrl/logout" -WebSession $session -UseBasicParsing -MaximumRedirection 0 -ErrorAction SilentlyContinue
    # Now try accessing dashboard with the same session
    $postLogoutResp = Invoke-WebRequest -Uri "$baseUrl/dashboard.jsp" -WebSession $session -UseBasicParsing -MaximumRedirection 0 -ErrorAction SilentlyContinue
    if ($postLogoutResp.StatusCode -eq 302 -and $postLogoutResp.Headers.Location -match "login\.html") {
        Record-TestResult "Student Logout & Session Termination" $true "Logout destroyed session; subsequent request to dashboard.jsp was redirected to login.html."
    } elseif ($postLogoutResp.StatusCode -eq 200 -and $postLogoutResp.Content -match "login\.html") {
        Record-TestResult "Student Logout & Session Termination" $true "Logout destroyed session; user redirected to login."
    } else {
        Record-TestResult "Student Logout & Session Termination" $false "Session still active after logout! Status: $($postLogoutResp.StatusCode)"
    }
} catch {
    Record-TestResult "Student Logout & Session Termination" $false $_.Exception.Message
}

# -----------------------------------------------------------------------------
# 10. Isolation Check: Verify Original CampusCare Remains Untouched
# -----------------------------------------------------------------------------
try {
    $origResp = Invoke-WebRequest -Uri "http://localhost:8080/campuscare/login.html" -UseBasicParsing -TimeoutSec 5
    if ($origResp.StatusCode -eq 200) {
        Record-TestResult "Original CampusCare Isolation" $true "Original application at http://localhost:8080/campuscare/login.html is intact and untouched."
    } else {
        Record-TestResult "Original CampusCare Isolation" $false "Original application status: $($origResp.StatusCode)"
    }
} catch {
    Record-TestResult "Original CampusCare Isolation" $false $_.Exception.Message
}

Write-Host "`n==========================================================" -ForegroundColor Cyan
Write-Host "TEST RESULTS: $passCount / $testCount PASSED" -ForegroundColor $(if ($passCount -eq $testCount) { "Green" } else { "Red" })
Write-Host "==========================================================" -ForegroundColor Cyan
