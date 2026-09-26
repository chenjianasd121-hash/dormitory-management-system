$ErrorActionPreference='Stop'
$root=(Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$qa=Get-Content (Join-Path $root '.runtime\qa-credentials.json') -Raw | ConvertFrom-Json
$ids=Get-Content (Join-Path $PSScriptRoot 'qa-ids.json') -Raw | ConvertFrom-Json
$events=Join-Path $PSScriptRoot 'qa-followup-events.jsonl'
$dbLog=Join-Path $PSScriptRoot 'qa-followup-db.jsonl'
$checks=Join-Path $PSScriptRoot 'qa-followup-checks.jsonl'
Remove-Item $events,$dbLog,$checks -ErrorAction SilentlyContinue
$base='http://127.0.0.1:8080/api/v1'
function Log($file,$item){$item|ConvertTo-Json -Compress -Depth 6|Add-Content $file -Encoding utf8}
function Check($name,$ok,$expected,$actual){$result=if($ok){'PASS'}else{'FAIL'};Log $checks @{name=$name;outcome=$result;expected=$expected;actual=$actual};Write-Output "$result $name ($actual)"}
function Call($label,$method,$path,$body=$null,$token=$null,$session=$null,$origin=$null){
  $p=@{Uri="$base$path";Method=$method;SkipHttpErrorCheck=$true;TimeoutSec=20;Headers=@{}}
  if($token){$p.Headers.Authorization="Bearer $token"};if($origin){$p.Headers.Origin=$origin};if($session){$p.WebSession=$session}
  if($null -ne $body){$p.ContentType='application/json';$p.Body=($body|ConvertTo-Json -Compress -Depth 6)}
  try{$r=Invoke-WebRequest @p;$j=$r.Content|ConvertFrom-Json;$o=[pscustomobject]@{http=[int]$r.StatusCode;code=$j.code;data=$j.data;message=$j.message;traceId=$j.traceId}}
  catch{$o=[pscustomobject]@{http=0;code='TRANSPORT_ERROR';data=$null;message=$_.Exception.Message;traceId=$null}}
  $entry=@{label=$label;method=$method;path=$path;http=$o.http;code=$o.code;traceId=$o.traceId;message=$o.message}
  if($o.data -and $o.data.PSObject.Properties['id']){$entry.id=$o.data.id}
  Log $events $entry;return $o
}
function Db($label,$sql){$env:MYSQL_PWD=$qa.db;try{$out=& mysql.exe --no-defaults --protocol=TCP --host=127.0.0.1 --port=3308 --user=dms_qa --database=dormitory_workflow_qa_20260926 --batch --skip-column-names -e $sql 2>&1;$code=$LASTEXITCODE}finally{Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue};$v=$out -join '|';Log $dbLog @{label=$label;sql=$sql;result=$v;exit=$code};return $v}
function NewSecret{$b=New-Object byte[] 24;[System.Security.Cryptography.RandomNumberGenerator]::Fill($b);return [Convert]::ToBase64String($b)+'Aa1!'}
$adminSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$studentSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$managerSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$bSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$admin=(Call 'admin-login' 'POST' '/auth/login' @{username='admin';password=$qa.adminNew} $null $adminSession).data.accessToken
$student=(Call 'student-A-login' 'POST' '/auth/login' @{username=$ids.studentNo;password=$qa.studentFinal} $null $studentSession).data.accessToken
$manager=(Call 'manager-login' 'POST' '/auth/login' @{username=$ids.managerUsername;password=$qa.managerNew} $null $managerSession).data.accessToken
$second=(Call 'student-B-login' 'POST' '/auth/login' @{username=$ids.secondStudentNo;password=$qa.secondNew} $null $bSession).data.accessToken
$all=@(Get-Content (Join-Path $PSScriptRoot 'qa-api-events.jsonl') | ForEach-Object {$_|ConvertFrom-Json})
$checkoutId=($all|Where-Object label -eq 'check-out-submit'|Select-Object -Last 1).id
$bedA=Db 'bed-A' "SELECT bed_id FROM accommodation_record WHERE student_user_id=$($ids.studentId) AND status='ACTIVE'"
$bedB=Db 'bed-B' "SELECT id FROM dorm_bed WHERE room_id=$($ids.roomA) AND id<>$bedA ORDER BY id LIMIT 1"
$targetBed=Db 'target-bed' "SELECT id FROM dorm_bed WHERE room_id=$($ids.roomB) ORDER BY id LIMIT 1"
Db 'before-repro' "SELECT status,active_flag,bed_id FROM accommodation_record WHERE student_user_id=$($ids.studentId);SELECT status FROM accommodation_application WHERE id=$checkoutId"|Out-Null
$r=Call 'checkout-approve-repro' 'POST' "/accommodation-applications/$checkoutId/approve" @{remark='QA复核退宿'} $admin
Check 'checkout approval' ($r.http -eq 200) '200; ends accommodation' "$($r.http);$($r.code)"
Db 'after-checkout-repro' "SELECT status,active_flag,bed_id FROM accommodation_record WHERE student_user_id=$($ids.studentId);SELECT status FROM accommodation_application WHERE id=$checkoutId"|Out-Null
$r=Call 'checkout-reject-after-failed-approval' 'POST' "/accommodation-applications/$checkoutId/reject" @{reason='QA为后续调宿测试撤回'} $admin
Check 'reject pending checkout' ($r.http -eq 200) '200' $r.http
$tag=Get-Date -Format 'yyMMddHHmmss'
$future=(Get-Date).AddDays(3).ToString('yyyy-MM-dd')
$r=Call 'transfer-valid-submit' 'POST' '/accommodation-applications' @{clientRequestId="qa-valid-transfer-$tag";applicationType='TRANSFER';desiredBuildingId=$ids.buildingB;desiredRoomType='FOUR';plannedDate=$future;reason='QA跨楼调宿'} $student
$transferId=$r.data.id;Check 'valid transfer submit' ($r.http -eq 201) '201' $r.http
$r=Call 'manager-cross-transfer' 'POST' "/accommodation-applications/$transferId/approve" @{bedId=$targetBed;remark='越权测试'} $manager
Check 'manager cross-transfer blocked' ($r.http -in @(403,404)) '403/404' "$($r.http);$($r.code)"
$r=Call 'transfer-approve-repro' 'POST' "/accommodation-applications/$transferId/approve" @{bedId=$targetBed;remark='QA复核调宿'} $admin
Check 'transfer approval' ($r.http -eq 200) '200; move bed' "$($r.http);$($r.code)"
Db 'after-transfer-repro' "SELECT status,active_flag,bed_id FROM accommodation_record WHERE student_user_id=$($ids.studentId) ORDER BY id;SELECT id,status FROM dorm_bed WHERE id IN ($bedA,$targetBed) ORDER BY id;SELECT status FROM accommodation_application WHERE id=$transferId"|Out-Null
$r=Call 'transfer-reject-after-failed-approval' 'POST' "/accommodation-applications/$transferId/reject" @{reason='QA清理待审申请'} $admin
Check 'reject pending transfer' ($r.http -eq 200) '200' $r.http

$r=Call 'student-B-valid-checkin' 'POST' '/accommodation-applications' @{clientRequestId="qa-valid-B-$tag";applicationType='CHECK_IN';desiredBuildingId=$ids.buildingA;desiredRoomType='FOUR';plannedDate=$future;reason='QA第二学生'} $second
$bApp=$r.data.id;Check 'second student check-in submit' ($r.http -eq 201) '201' $r.http
$r=Call 'occupied-bed-approval-repro' 'POST' "/accommodation-applications/$bApp/approve" @{bedId=$bedA;remark='QA重复床位'} $admin
Check 'occupied bed rejected' ($r.http -eq 409) '409' "$($r.http);$($r.code)"
$r=Call 'second-bed-approval' 'POST' "/accommodation-applications/$bApp/approve" @{bedId=$bedB;remark='QA空床位'} $admin
Check 'second bed approved' ($r.http -eq 200) '200' "$($r.http);$($r.code)"
Db 'after-second-checkin' "SELECT status,bed_id FROM accommodation_record WHERE student_user_id IN ($($ids.studentId),(SELECT user_id FROM student_profile WHERE student_no='$($ids.secondStudentNo)')) ORDER BY id;SELECT id,status FROM dorm_bed WHERE id IN ($bedA,$bedB) ORDER BY id"|Out-Null

# Create a third synthetic student in the independent QA database for cross-building access tests.
$qa|Add-Member -NotePropertyName thirdNew -NotePropertyValue (NewSecret) -Force
$qa|ConvertTo-Json -Compress|Set-Content (Join-Path $root '.runtime\qa-credentials.json') -Encoding utf8
$thirdNo="QAC$tag"
$r=Call 'third-student-create' 'POST' '/students' @{studentNo=$thirdNo;displayName='QA学生丙';college='测试学院';majorClass='测试二班';phone='13800000007';initialPassword=$qa.demo} $admin
$thirdId=$r.data.id;Check 'third student create' ($r.http -eq 201) '201' $r.http
$thirdSession=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$login=Call 'third-student-initial-login' 'POST' '/auth/login' @{username=$thirdNo;password=$qa.demo} $null $thirdSession
$r=Call 'third-student-change-password' 'POST' '/auth/change-password' @{currentPassword=$qa.demo;newPassword=$qa.thirdNew} $login.data.accessToken $thirdSession
$third=(Call 'third-student-login' 'POST' '/auth/login' @{username=$thirdNo;password=$qa.thirdNew} $null $thirdSession).data.accessToken
$r=Call 'third-student-checkin' 'POST' '/accommodation-applications' @{clientRequestId="qa-third-$tag";applicationType='CHECK_IN';desiredBuildingId=$ids.buildingB;desiredRoomType='FOUR';plannedDate=$future;reason='QA B楼入住'} $third
$thirdApp=$r.data.id
$r=Call 'third-student-approve' 'POST' "/accommodation-applications/$thirdApp/approve" @{bedId=$targetBed;remark='QA B楼审批'} $admin
Check 'third student B check-in' ($r.http -eq 200) '200' $r.http
$r=Call 'B-building-repair' 'POST' '/repair-orders' @{clientRequestId="qa-third-repair-$tag";title='QA B楼报修';description='跨楼测试';category='OTHER'} $third
$thirdRepair=$r.data.id
$r=Call 'manager-A-accept-B-repair' 'POST' "/repair-orders/$thirdRepair/accept" @{note='跨楼尝试'} $manager
Check 'manager B repair blocked' ($r.http -in @(403,404)) '403/404' "$($r.http);$($r.code)"
$r=Call 'manager-B-bed-list' 'GET' "/beds?buildingId=$($ids.buildingB)&page=1&size=10" $null $manager
Check 'manager B bed list blocked' ($r.http -in @(403,404)) '403/404' "$($r.http);$($r.code)"
$alertNo="QA-B-ALERT-$tag"
Db 'seed-B-alert' "INSERT INTO utility_alert(event_no,building_id,utility_type,severity,title,description,status,created_at,updated_at) VALUES('$alertNo',$($ids.buildingB),'WATER','LOW','QA B alert','cross-scope','OPEN',NOW(3),NOW(3))"|Out-Null
$alertB=Db 'B-alert-id' "SELECT id FROM utility_alert WHERE event_no='$alertNo'"
$r=Call 'manager-A-accept-B-alert' 'POST' "/utility-alerts/$alertB/accept" @{note='cross'} $manager
Check 'manager B alert blocked' ($r.http -in @(403,404)) '403/404' "$($r.http);$($r.code)"

$r=Call 'student-logout-with-origin' 'POST' '/auth/logout' @{} $student $studentSession 'http://localhost:5173'
Check 'logout with trusted origin' ($r.http -eq 200) '200' "$($r.http);$($r.code)"
$r=Call 'refresh-after-valid-logout' 'POST' '/auth/refresh' @{} $null $studentSession 'http://localhost:5173'
Check 'refresh after logout' ($r.http -eq 401) '401' "$($r.http);$($r.code)"
$r=Call 'access-token-after-valid-logout' 'GET' '/auth/me' $null $student
Check 'access token after logout' ($r.http -eq 401) '401' "$($r.http);$($r.code)"
@{thirdStudentNo=$thirdNo;thirdStudentId=$thirdId;thirdRepairId=$thirdRepair;buildingBAlert=$alertB;transferId=$transferId;checkoutId=$checkoutId} | ConvertTo-Json | Set-Content (Join-Path $PSScriptRoot 'qa-followup-ids.json') -Encoding utf8
