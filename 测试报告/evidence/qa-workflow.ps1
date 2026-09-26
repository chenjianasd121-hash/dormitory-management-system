$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$qaPath = Join-Path $root '.runtime\qa-credentials.json'
$qa = Get-Content $qaPath -Raw | ConvertFrom-Json
$events = Join-Path $PSScriptRoot 'qa-api-events.jsonl'
$checks = Join-Path $PSScriptRoot 'qa-api-checks.jsonl'
$dbLog = Join-Path $PSScriptRoot 'qa-db-snapshots.jsonl'
Remove-Item $events, $checks, $dbLog -ErrorAction SilentlyContinue
$base = 'http://127.0.0.1:8080/api/v1'

function New-Secret {
  $bytes = New-Object byte[] 24
  [System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
  return [Convert]::ToBase64String($bytes) + 'Aa1!'
}
foreach ($name in @('adminNew','studentNew','studentReset','studentFinal','secondNew','managerNew')) {
  if (-not $qa.PSObject.Properties[$name]) { $qa | Add-Member -NotePropertyName $name -NotePropertyValue (New-Secret) }
}
$qa | ConvertTo-Json -Compress | Set-Content $qaPath -Encoding utf8

function Event($file, $item) { $item | ConvertTo-Json -Compress -Depth 8 | Add-Content $file -Encoding utf8 }
function Check($name, $condition, $expected, $actual) {
  $outcome = if ($condition) { 'PASS' } else { 'FAIL' }
  Event $checks @{name=$name;outcome=$outcome;expected=$expected;actual=$actual}
  Write-Output "$outcome $name ($actual)"
}
function Call($label, $method, $path, $body=$null, $token=$null, $session=$null) {
  $params = @{Uri="$base$path";Method=$method;SkipHttpErrorCheck=$true;TimeoutSec=20;Headers=@{}}
  if ($token) { $params.Headers.Authorization="Bearer $token" }
  if ($session) { $params.WebSession=$session }
  if ($null -ne $body) { $params.ContentType='application/json'; $params.Body=($body | ConvertTo-Json -Depth 8 -Compress) }
  try {
    $r=Invoke-WebRequest @params
    $j=if ($r.Content) { $r.Content | ConvertFrom-Json } else { $null }
    $result=[pscustomobject]@{http=[int]$r.StatusCode;code=$j.code;data=$j.data;traceId=$j.traceId}
  } catch {
    $result=[pscustomobject]@{http=0;code='TRANSPORT_ERROR';data=$null;traceId=$null}
  }
  $summary=@{label=$label;method=$method;path=$path;http=$result.http;code=$result.code;traceId=$result.traceId}
  if ($result.data -and $result.data.PSObject.Properties['id']) { $summary.id=$result.data.id }
  if ($result.data -and $result.data.PSObject.Properties['total']) { $summary.total=$result.data.total; $summary.statuses=@($result.data.records | ForEach-Object { $_.status }) }
  Event $events $summary
  return $result
}
function Db($label,$sql) {
  $env:MYSQL_PWD=$qa.db
  try { $out= & mysql.exe --no-defaults --protocol=TCP --host=127.0.0.1 --port=3308 --user=dms_qa --database=dormitory_workflow_qa_20260926 --batch --skip-column-names -e $sql 2>&1; $code=$LASTEXITCODE }
  finally { Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue }
  $value=($out -join '|')
  Event $dbLog @{label=$label;sql=$sql;exit=$code;result=$value}
  return $value
}
function Login($label,$username,$password,$session) { return Call $label 'POST' '/auth/login' @{username=$username;password=$password} $null $session }
function Id($result) { return [string]$result.data.id }

$tag=Get-Date -Format 'yyMMddHHmmss'
$today=Get-Date -Format 'yyyy-MM-dd'
$future=(Get-Date).AddDays(3).ToString('yyyy-MM-dd')
$visit=(Get-Date).AddDays(4).ToString("yyyy-MM-ddTHH:mm:sszzz")
$adminSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$studentSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$managerSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession

Db 'baseline-counts' 'SELECT (SELECT COUNT(*) FROM sys_user),(SELECT COUNT(*) FROM dorm_building),(SELECT COUNT(*) FROM dorm_room),(SELECT COUNT(*) FROM dorm_bed),(SELECT COUNT(*) FROM accommodation_record),(SELECT COUNT(*) FROM utility_alert)' | Out-Null
$a=Login 'admin-initial-login' 'admin' $qa.demo $adminSession
Check 'admin initial login' ($a.http -eq 200 -and $a.data.currentUser.mustChangePassword) '200; mustChangePassword=true' "$($a.http);$($a.data.currentUser.mustChangePassword)"
$oldAdminToken=$a.data.accessToken
$r=Call 'admin-before-password-change' 'GET' '/students' $null $oldAdminToken $adminSession
Check 'first-login gate' ($r.http -eq 403) '403' $r.http
$r=Call 'admin-change-password' 'POST' '/auth/change-password' @{currentPassword=$qa.demo;newPassword=$qa.adminNew} $oldAdminToken $adminSession
Check 'admin password change' ($r.http -eq 200) '200' $r.http
$r=Call 'admin-old-token-after-change' 'GET' '/auth/me' $null $oldAdminToken $adminSession
Check 'old token after change' ($r.http -eq 401) '401' $r.http
$a=Login 'admin-login-after-change' 'admin' $qa.adminNew $adminSession
$adminToken=$a.data.accessToken
Check 'admin login after change' ($a.http -eq 200 -and -not $a.data.currentUser.mustChangePassword) '200; false' "$($a.http);$($a.data.currentUser.mustChangePassword)"

$r=Call 'create-building-A' 'POST' '/buildings' @{code="QA-A-$tag";name="QA测试楼A-$tag";campus='QA校区';floorCount=3;managerPhone='13800000001'} $adminToken
$b1=Id $r; Check 'create building A' ($r.http -eq 201) '201' $r.http
$r=Call 'create-building-B' 'POST' '/buildings' @{code="QA-B-$tag";name="QA测试楼B-$tag";campus='QA校区';floorCount=3;managerPhone='13800000002'} $adminToken
$b2=Id $r; Check 'create building B' ($r.http -eq 201) '201' $r.http
$r=Call 'create-room-A' 'POST' '/rooms' @{buildingId=$b1;roomNo='101';floorNo=1;roomType='FOUR';capacity=2;facilities='QA'} $adminToken
$room1=Id $r; Check 'create room A' ($r.http -eq 201) '201' $r.http
$r=Call 'create-room-B' 'POST' '/rooms' @{buildingId=$b2;roomNo='101';floorNo=1;roomType='FOUR';capacity=2;facilities='QA'} $adminToken
$room2=Id $r; Check 'create room B' ($r.http -eq 201) '201' $r.http
$bedsA=Call 'list-beds-A' 'GET' "/beds?roomId=$room1&page=1&size=10" $null $adminToken
$bedsB=Call 'list-beds-B' 'GET' "/beds?roomId=$room2&page=1&size=10" $null $adminToken
Check 'room A auto beds' ($bedsA.http -eq 200 -and $bedsA.data.total -eq 2) '2 beds' $bedsA.data.total
$bed1=[string]$bedsA.data.records[0].id; $bed2=[string]$bedsA.data.records[1].id; $bed3=[string]$bedsB.data.records[0].id
$r=Call 'over-capacity-bed' 'POST' '/beds' @{roomId=$room1;bedNo='99'} $adminToken
Check 'room capacity limit' ($r.http -eq 409) '409' $r.http
$r=Call 'invalid-room-floor' 'POST' '/rooms' @{buildingId=$b1;roomNo='999';floorNo=4;roomType='FOUR';capacity=2} $adminToken
Check 'floor exceeds building' ($r.http -eq 400) '400' $r.http
Db 'resources-created' "SELECT (SELECT COUNT(*) FROM dorm_bed WHERE room_id=$room1),(SELECT COUNT(*) FROM dorm_bed WHERE room_id=$room2)" | Out-Null

$r=Call 'create-manager' 'POST' '/dorm-managers' @{jobNo="QAJ$tag";username="qam$tag";displayName='QA宿管';shiftName='白班';phone='13800000003';initialPassword=$qa.demo} $adminToken
$managerId=Id $r; Check 'create manager' ($r.http -eq 201) '201' $r.http
$r=Call 'assign-manager-A' 'PUT' "/dorm-managers/$managerId/building-assignments" @{buildingIds=@($b1)} $adminToken
Check 'manager assignment' ($r.http -eq 200) '200' $r.http
$m=Login 'manager-initial-login' "qam$tag" $qa.demo $managerSession
$r=Call 'manager-change-password' 'POST' '/auth/change-password' @{currentPassword=$qa.demo;newPassword=$qa.managerNew} $m.data.accessToken $managerSession
$m=Login 'manager-login' "qam$tag" $qa.managerNew $managerSession
$managerToken=$m.data.accessToken
$r=Call 'manager-buildings-all' 'GET' '/buildings?page=1&size=10' $null $managerToken
Check 'manager only assigned building' ($r.http -eq 200 -and @($r.data.records | Where-Object { $_.id -eq $b1 }).Count -eq 1 -and @($r.data.records | Where-Object { $_.id -eq $b2 }).Count -eq 0) 'A present; B absent' "A=$(@($r.data.records | Where-Object { $_.id -eq $b1 }).Count),B=$(@($r.data.records | Where-Object { $_.id -eq $b2 }).Count)"
$r=Call 'manager-cross-building-filter' 'GET' "/rooms?buildingId=$b2&page=1&size=10" $null $managerToken
Check 'manager cross-building list' ($r.http -eq 200 -and $r.data.total -eq 0) '200 empty' "$($r.http);$($r.data.total)"

$r=Call 'create-student-A' 'POST' '/students' @{studentNo="QAS$tag";displayName='QA学生甲';college='测试学院';majorClass='测试一班';phone='13800000004';initialPassword=$qa.demo} $adminToken
$studentId=Id $r; Check 'create student A' ($r.http -eq 201) '201' $r.http
$r=Call 'create-student-B' 'POST' '/students' @{studentNo="QAT$tag";displayName='QA学生乙';college='测试学院';majorClass='测试一班';phone='13800000005';initialPassword=$qa.demo} $adminToken
$studentBId=Id $r; Check 'create student B' ($r.http -eq 201) '201' $r.http
$s=Login 'student-A-initial-login' "QAS$tag" $qa.demo $studentSession
Check 'student first login flag' ($s.http -eq 200 -and $s.data.currentUser.mustChangePassword) '200; true' "$($s.http);$($s.data.currentUser.mustChangePassword)"
$oldStudentToken=$s.data.accessToken
$r=Call 'student-create-student-forbidden' 'POST' '/students' @{studentNo="BAD$tag";displayName='越权';college='测试';majorClass='测试';initialPassword=$qa.demo} $oldStudentToken
Check 'student cannot create account' ($r.http -eq 403) '403' $r.http
$r=Call 'student-A-change-password' 'POST' '/auth/change-password' @{currentPassword=$qa.demo;newPassword=$qa.studentNew} $oldStudentToken $studentSession
$s=Login 'student-A-login' "QAS$tag" $qa.studentNew $studentSession
$oldStudentToken=$s.data.accessToken
$r=Call 'student-A-reset-forbidden' 'POST' "/students/$studentId/reset-password" @{initialPassword=$qa.studentReset} $oldStudentToken
Check 'student cannot reset password' ($r.http -eq 403) '403' $r.http
$r=Call 'admin-reset-student-A' 'POST' "/students/$studentId/reset-password" @{initialPassword=$qa.studentReset} $adminToken
Check 'admin reset student' ($r.http -eq 200) '200' $r.http
$r=Call 'student-old-token-after-reset' 'GET' '/auth/me' $null $oldStudentToken
Check 'old token invalid after reset' ($r.http -eq 401) '401' $r.http
$r=Login 'student-old-password-after-reset' "QAS$tag" $qa.studentNew (New-Object Microsoft.PowerShell.Commands.WebRequestSession)
Check 'old password invalid after reset' ($r.http -eq 401) '401' $r.http
$s=Login 'student-reset-password-login' "QAS$tag" $qa.studentReset $studentSession
Check 'reset requires new change' ($s.http -eq 200 -and $s.data.currentUser.mustChangePassword) '200; true' "$($s.http);$($s.data.currentUser.mustChangePassword)"
$r=Call 'student-A-final-change' 'POST' '/auth/change-password' @{currentPassword=$qa.studentReset;newPassword=$qa.studentFinal} $s.data.accessToken $studentSession
$s=Login 'student-A-final-login' "QAS$tag" $qa.studentFinal $studentSession
$studentToken=$s.data.accessToken
$studentBSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$sB=Login 'student-B-initial-login' "QAT$tag" $qa.demo $studentBSession
$r=Call 'student-B-change-password' 'POST' '/auth/change-password' @{currentPassword=$qa.demo;newPassword=$qa.secondNew} $sB.data.accessToken $studentBSession
$sB=Login 'student-B-login' "QAT$tag" $qa.secondNew $studentBSession
$studentBToken=$sB.data.accessToken

$requestId="qa-checkin-$tag"
$checkin=@{clientRequestId=$requestId;applicationType='CHECK_IN';desiredCampus='QA校区';desiredBuildingId=$b1;desiredRoomType='FOUR';plannedDate=$future;reason='QA入住'}
$r=Call 'student-check-in' 'POST' '/accommodation-applications' $checkin $studentToken
$appId=Id $r; Check 'check-in submit' ($r.http -eq 201) '201' $r.http
$r=Call 'check-in-repeat-same-key' 'POST' '/accommodation-applications' $checkin $studentToken
Check 'same-key idempotency' ($r.http -eq 201 -and (Id $r) -eq $appId) '201 same ID' "$($r.http);$(Id $r)"
$checkin.clientRequestId="qa-checkin-second-$tag"
$r=Call 'check-in-pending-duplicate' 'POST' '/accommodation-applications' $checkin $studentToken
Check 'pending duplicate application' ($r.http -eq 409) '409' $r.http
$r=Call 'manager-approve-outside-assignment' 'POST' "/accommodation-applications/$appId/approve" @{bedId=$bed3;remark='cross'} $managerToken
Check 'manager cannot assign B bed' ($r.http -in @(403,404,409)) '403/404/409' $r.http
$r=Call 'admin-approve-check-in' 'POST' "/accommodation-applications/$appId/approve" @{bedId=$bed1;remark='QA审批'} $adminToken
Check 'approve check-in' ($r.http -eq 200) '200' $r.http
$r=Call 'approve-check-in-again' 'POST' "/accommodation-applications/$appId/approve" @{bedId=$bed1;remark='repeat'} $adminToken
Check 'repeat approval blocked' ($r.http -eq 409) '409' $r.http
Db 'after-check-in' "SELECT status,active_flag,bed_id FROM accommodation_record WHERE student_user_id=$studentId ORDER BY id; SELECT status FROM dorm_bed WHERE id=$bed1; SELECT status FROM accommodation_application WHERE id=$appId" | Out-Null
$r=Call 'student-current-accommodation' 'GET' '/accommodation-records/current' $null $studentToken
Check 'student sees own bed' ($r.http -eq 200 -and $r.data.bedId -eq $bed1) '200 current bed' "$($r.http);$($r.data.bedId)"

$r=Call 'student-B-check-in' 'POST' '/accommodation-applications' @{clientRequestId="qa-b-checkin-$tag";applicationType='CHECK_IN';desiredBuildingId=$b1;plannedDate=$future;reason='QA第二人'} $studentBToken
$appBId=Id $r
$r=Call 'occupied-bed-approval' 'POST' "/accommodation-applications/$appBId/approve" @{bedId=$bed1;remark='conflict'} $adminToken
Check 'occupied bed rejected' ($r.http -eq 409) '409' $r.http
$r=Call 'student-B-approve-other-bed' 'POST' "/accommodation-applications/$appBId/approve" @{bedId=$bed2;remark='QA审批'} $adminToken
Check 'second bed approved' ($r.http -eq 200) '200' $r.http
Db 'two-active-records' "SELECT COUNT(*) FROM accommodation_record WHERE status='ACTIVE' AND bed_id IN ($bed1,$bed2)" | Out-Null

$r=Call 'repair-submit' 'POST' '/repair-orders' @{clientRequestId="qa-repair-$tag";title='QA水龙头';description='测试漏水';category='PLUMBING';attachmentIds=@()} $studentToken
$repairId=Id $r; Check 'repair submit' ($r.http -eq 201) '201' $r.http
$r=Call 'repair-complete-before-accept' 'POST' "/repair-orders/$repairId/complete" @{result='wrong order'} $managerToken
Check 'repair order sequence' ($r.http -eq 409) '409' $r.http
$r=Call 'repair-accept' 'POST' "/repair-orders/$repairId/accept" @{note='QA受理'} $managerToken
Check 'repair accept' ($r.http -eq 200) '200' $r.http
$r=Call 'repair-complete' 'POST' "/repair-orders/$repairId/complete" @{result='QA修复'} $managerToken
Check 'repair complete' ($r.http -eq 200) '200' $r.http
$r=Call 'repair-complete-repeat' 'POST' "/repair-orders/$repairId/complete" @{result='repeat'} $managerToken
Check 'repair repeat complete' ($r.http -eq 409) '409' $r.http
Db 'repair-final' "SELECT status,room_id FROM repair_order WHERE id=$repairId" | Out-Null

$r=Call 'visitor-submit' 'POST' '/visitor-applications' @{clientRequestId="qa-visitor-$tag";visitorName='QA访客';visitorPhone='13800000006';visitTime=$visit;purpose='QA探访'} $studentToken
$visitorId=Id $r; Check 'visitor submit' ($r.http -eq 201) '201' $r.http
$r=Call 'visitor-approve' 'POST' "/visitor-applications/$visitorId/approve" @{note='QA同意'} $managerToken
Check 'visitor approve' ($r.http -eq 200) '200' $r.http
$r=Call 'visitor-repeat-approve' 'POST' "/visitor-applications/$visitorId/approve" @{note='repeat'} $managerToken
Check 'visitor repeat blocked' ($r.http -eq 409) '409' $r.http
Db 'visitor-final' "SELECT status,building_id FROM visitor_application WHERE id=$visitorId" | Out-Null

$r=Call 'announcement-create' 'POST' '/announcements' @{title="QA公告-$tag";content='QA测试内容';scopeType='ALL'} $adminToken
$announcementId=Id $r; Check 'announcement create' ($r.http -eq 201) '201' $r.http
$r=Call 'announcement-publish' 'POST' "/announcements/$announcementId/publish" @{note='QA发布'} $adminToken
Check 'announcement publish' ($r.http -eq 200) '200' $r.http
$r=Call 'student-announcements' 'GET' '/announcements?page=1&size=10' $null $studentToken
Check 'student sees announcement' ($r.http -eq 200 -and @($r.data.records | Where-Object { $_.id -eq $announcementId }).Count -eq 1) 'visible' "$($r.http);$(@($r.data.records | Where-Object { $_.id -eq $announcementId }).Count)"
Db 'announcement-final' "SELECT status FROM announcement WHERE id=$announcementId" | Out-Null

$r=Call 'invalid-bill-amount' 'POST' '/fee-bills' @{studentId=$studentId;billType='OTHER';billingPeriod='2026-09';amount='1.234';dueDate=$future} $adminToken
Check 'amount precision validation' ($r.http -eq 400) '400' $r.http
$r=Call 'bill-create' 'POST' '/fee-bills' @{studentId=$studentId;billType='OTHER';billingPeriod='2026-09';amount='12.34';dueDate=$future} $adminToken
$billId=Id $r; Check 'bill create' ($r.http -eq 201) '201' $r.http
$r=Call 'student-bill-list' 'GET' '/fee-bills?page=1&size=10' $null $studentToken
Check 'student sees bill' ($r.http -eq 200 -and @($r.data.records | Where-Object { $_.id -eq $billId -and $_.amount -eq '12.34' }).Count -eq 1) 'bill 12.34' "$($r.http);$(@($r.data.records | Where-Object { $_.id -eq $billId -and $_.amount -eq '12.34' }).Count)"
$r=Call 'bill-payment' 'POST' "/fee-bills/$billId/payment-registration" @{paymentReference="QA-PAY-$tag";note='线下登记'} $adminToken
Check 'offline payment' ($r.http -eq 200) '200' $r.http
$r=Call 'bill-payment-repeat' 'POST' "/fee-bills/$billId/payment-registration" @{paymentReference="QA-PAY-REPEAT-$tag"} $adminToken
Check 'repeat payment blocked' ($r.http -eq 409) '409' $r.http
Db 'bill-final' "SELECT status,CAST(amount AS CHAR),payment_reference FROM fee_bill WHERE id=$billId" | Out-Null

$beforeAlerts=Db 'alerts-before-reading' 'SELECT COUNT(*) FROM utility_alert'
$r=Call 'utility-decreasing-value' 'POST' '/utility-readings' @{buildingId=$b1;meterCode="QA-M-$tag";utilityType='WATER';readingDate=$today;previousValue='100.000';currentValue='99.000';unitPrice='2.5000'} $adminToken
Check 'decreasing reading rejected' ($r.http -eq 400) '400' $r.http
$readingBody=@{buildingId=$b1;meterCode="QA-M-$tag";utilityType='WATER';readingDate=$today;previousValue='100.000';currentValue='1100.000';unitPrice='2.5000'}
$r=Call 'utility-reading-create' 'POST' '/utility-readings' $readingBody $adminToken
$readingId=Id $r; Check 'utility reading create' ($r.http -eq 201) '201' $r.http
$r=Call 'utility-reading-repeat' 'POST' '/utility-readings' $readingBody $adminToken
Check 'duplicate meter date blocked' ($r.http -eq 409) '409' $r.http
$afterAlerts=Db 'alerts-after-reading' 'SELECT COUNT(*) FROM utility_alert'
Check 'reading creates alert' ([int]$afterAlerts -gt [int]$beforeAlerts) 'alert count increases' "before=$beforeAlerts;after=$afterAlerts"
Db 'reading-final' "SELECT CAST(usage_value AS CHAR),CAST(estimated_cost AS CHAR) FROM utility_reading WHERE id=$readingId" | Out-Null

# A synthetic alert is inserted only into this isolated QA database to exercise the API state machine.
$eventNo="QA-ALERT-$tag"
Db 'seed-synthetic-alert' "INSERT INTO utility_alert(event_no,reading_id,building_id,utility_type,severity,title,description,status,created_at,updated_at) VALUES('$eventNo',$readingId,$b1,'WATER','HIGH','QA synthetic alert','QA state flow','OPEN',NOW(3),NOW(3)); SELECT id FROM utility_alert WHERE event_no='$eventNo'" | Out-Null
$alertId=Db 'synthetic-alert-id' "SELECT id FROM utility_alert WHERE event_no='$eventNo'"
$r=Call 'alert-resolve-before-accept' 'POST' "/utility-alerts/$alertId/resolve" @{resolution='wrong order'} $managerToken
Check 'alert sequence' ($r.http -eq 409) '409' $r.http
$r=Call 'alert-accept' 'POST' "/utility-alerts/$alertId/accept" @{note='QA受理'} $managerToken
Check 'alert accept' ($r.http -eq 200) '200' $r.http
$r=Call 'alert-resolve' 'POST' "/utility-alerts/$alertId/resolve" @{resolution='QA处置完毕'} $managerToken
Check 'alert resolve' ($r.http -eq 200) '200' $r.http
$r=Call 'alert-resolve-repeat' 'POST' "/utility-alerts/$alertId/resolve" @{resolution='repeat'} $managerToken
Check 'alert repeat resolve' ($r.http -eq 409) '409' $r.http
Db 'alert-final' "SELECT status,assignee_user_id FROM utility_alert WHERE id=$alertId" | Out-Null

$r=Call 'transfer-submit' 'POST' '/accommodation-applications' @{clientRequestId="qa-transfer-$tag";applicationType='TRANSFER';desiredBuildingId=$b2;plannedDate=$future;reason='QA调宿'} $studentToken
$transferId=Id $r; Check 'transfer submit' ($r.http -eq 201) '201' $r.http
$r=Call 'manager-cross-transfer-approval' 'POST' "/accommodation-applications/$transferId/approve" @{bedId=$bed3;remark='cross'} $managerToken
Check 'manager cross-transfer blocked' ($r.http -in @(403,404,409)) '403/404/409' $r.http
$r=Call 'transfer-approve' 'POST' "/accommodation-applications/$transferId/approve" @{bedId=$bed3;remark='QA调宿审批'} $adminToken
Check 'transfer approve' ($r.http -eq 200) '200' $r.http
Db 'after-transfer' "SELECT status,bed_id FROM accommodation_record WHERE student_user_id=$studentId ORDER BY id; SELECT id,status FROM dorm_bed WHERE id IN ($bed1,$bed3) ORDER BY id" | Out-Null
$r=Call 'repair-after-transfer' 'POST' '/repair-orders' @{clientRequestId="qa-repair-B-$tag";title='QA测试B';description='跨楼栋受理';category='OTHER'} $studentToken
$repairBId=Id $r
$r=Call 'manager-cross-repair-accept' 'POST' "/repair-orders/$repairBId/accept" @{note='cross'} $managerToken
Check 'manager cross-building repair blocked' ($r.http -in @(403,404)) '403/404' $r.http
$r=Call 'check-out-submit' 'POST' '/accommodation-applications' @{clientRequestId="qa-checkout-$tag";applicationType='CHECK_OUT';plannedDate=$future;reason='QA退宿'} $studentToken
$checkoutId=Id $r; Check 'check-out submit' ($r.http -eq 201) '201' $r.http
$r=Call 'check-out-approve' 'POST' "/accommodation-applications/$checkoutId/approve" @{remark='QA退宿审批'} $adminToken
Check 'check-out approve' ($r.http -eq 200) '200' $r.http
Db 'after-check-out' "SELECT COUNT(*) FROM accommodation_record WHERE student_user_id=$studentId AND status='ACTIVE'; SELECT status FROM dorm_bed WHERE id=$bed3" | Out-Null

$r=Call 'invalid-pagination-page' 'GET' '/fee-bills?page=0&size=10' $null $adminToken
Check 'pagination page validation' ($r.http -eq 400) '400' $r.http
$r=Call 'invalid-pagination-size' 'GET' '/fee-bills?page=1&size=7' $null $adminToken
Check 'pagination size validation' ($r.http -eq 400) '400' $r.http
$r=Call 'fee-status-filter-paid' 'GET' '/fee-bills?page=1&size=10&status=PAID' $null $adminToken
Check 'fee status filter' ($r.http -eq 200 -and @($r.data.records | Where-Object { $_.status -ne 'PAID' }).Count -eq 0) 'only PAID' "$($r.http);$(@($r.data.records | Where-Object { $_.status -ne 'PAID' }).Count)"
$r=Call 'student-B-bills' 'GET' '/fee-bills?page=1&size=10' $null $studentBToken
Check 'student data isolation' ($r.http -eq 200 -and @($r.data.records | Where-Object { $_.id -eq $billId }).Count -eq 0) 'A bill hidden' "$($r.http);$(@($r.data.records | Where-Object { $_.id -eq $billId }).Count)"
$r=Call 'student-logout' 'POST' '/auth/logout' @{} $studentToken $studentSession
Check 'student logout' ($r.http -eq 200) '200' $r.http
$r=Call 'refresh-after-logout' 'POST' '/auth/refresh' @{} $null $studentSession
Check 'refresh revoked after logout' ($r.http -eq 401) '401' $r.http
$r=Call 'access-after-logout' 'GET' '/auth/me' $null $studentToken
Check 'access revoked after logout' ($r.http -eq 401) '401' $r.http

Db 'final-counts' 'SELECT (SELECT COUNT(*) FROM sys_user),(SELECT COUNT(*) FROM dorm_building),(SELECT COUNT(*) FROM dorm_room),(SELECT COUNT(*) FROM dorm_bed),(SELECT COUNT(*) FROM accommodation_record),(SELECT COUNT(*) FROM utility_reading),(SELECT COUNT(*) FROM utility_alert),(SELECT COUNT(*) FROM operation_audit_log)' | Out-Null
@{tag=$tag;studentNo="QAS$tag";secondStudentNo="QAT$tag";managerUsername="qam$tag";studentId=$studentId;managerId=$managerId;buildingA=$b1;buildingB=$b2;roomA=$room1;roomB=$room2;billId=$billId;alertId=$alertId} | ConvertTo-Json -Depth 4 | Set-Content (Join-Path $PSScriptRoot 'qa-ids.json') -Encoding utf8
Write-Output 'Workflow completed; see qa-api-events.jsonl, qa-api-checks.jsonl, qa-db-snapshots.jsonl.'
