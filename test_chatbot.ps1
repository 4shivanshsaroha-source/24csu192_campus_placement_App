# test_chatbot.ps1
# Script to verify the Ollama chatbot endpoint of CareerConnect AI

$baseUrl = "http://localhost:8080"

Write-Host "=== CareerConnect AI Chatbot Verification Script ===" -ForegroundColor Cyan
Write-Host "Checking if CareerConnect AI is running at $baseUrl..."

try {
    $testReq = Invoke-WebRequest -Uri "$baseUrl/api/drives" -Method GET -UseBasicParsing -ErrorAction Stop
} catch {
    Write-Host "ERROR: CareerConnect AI backend is not running at $baseUrl." -ForegroundColor Red
    Write-Host "Please start the backend first using:"
    Write-Host "  \$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25'; C:\Users\Admin\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run"
    exit 1
}

Write-Host "Backend is running. Seeding test data..." -ForegroundColor Green

# 1. Seed Company
$companyBody = @{
    name = "TechCorp"
    sector = "Technology"
    description = "Leading software company"
} | ConvertTo-Json

$company = Invoke-RestMethod -Method POST -Uri "$baseUrl/api/companies" -ContentType "application/json" -Body $companyBody
Write-Host "Seeded Company: $($company.name) (ID: $($company.id))"

# 2. Seed Student
$studentBody = @{
    name = "Alice Smith"
    email = "alice.smith@example.com"
    programme = "B.Tech"
    graduationYear = 2025
    cgpa = 8.8
    activeBacklogs = 0
    skills = @("Java", "Spring", "SQL")
} | ConvertTo-Json

$student = Invoke-RestMethod -Method POST -Uri "$baseUrl/api/students" -ContentType "application/json" -Body $studentBody
Write-Host "Seeded Student: $($student.name) (ID: $($student.id))"

# 3. Seed Placement Drive
$driveBody = @{
    companyId = $company.id
    role = "Software Engineer"
    location = "Bangalore"
    packageAmount = 14.5
    deadline = "2027-12-31"
    requiredSkills = @("Java", "Spring")
    minCgpa = 7.5
    maxBacklogs = 1
    allowedProgrammes = @()
    minGraduationYear = 2024
} | ConvertTo-Json

$drive = Invoke-RestMethod -Method POST -Uri "$baseUrl/api/drives" -ContentType "application/json" -Body $driveBody
Write-Host "Seeded Placement Drive: $($drive.role) at $($company.name) (ID: $($drive.id))"

# 4. Helper Function to test chat query
function Send-ChatRequest($message, $driveId = $null) {
    $requestPayload = @{
        studentId = $student.id
        message = $message
    }
    if ($driveId -ne $null) {
        $requestPayload.driveId = $driveId
    }
    $jsonBody = $requestPayload | ConvertTo-Json
    
    Write-Host "`nQuerying: `"$message`"..." -ForegroundColor Yellow
    try {
        $response = Invoke-RestMethod -Method POST -Uri "$baseUrl/api/chat" -ContentType "application/json" -Body $jsonBody
        Write-Host "Status: 200 OK" -ForegroundColor Green
        Write-Host "Model : $($response.model)" -ForegroundColor Cyan
        Write-Host "Answer: $($response.answer)"
    } catch {
        $err = $_.Exception.Response
        if ($err -ne $null) {
            $stream = $err.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream)
            $responseBody = $reader.ReadToEnd()
            Write-Host "Status: 503 Service Unavailable" -ForegroundColor Red
            Write-Host "Response: $responseBody" -ForegroundColor DarkRed
        } else {
            Write-Host "Error connecting to chatbot endpoint: $_" -ForegroundColor Red
        }
    }
}

# Scenario 1: FAQ (no driveId required)
Send-ChatRequest -message "What are the general rules for campus placements?"

# Scenario 2: Eligibility (requires driveId)
Send-ChatRequest -message "Am I eligible for the Software Engineer role?" -driveId $drive.id

# Scenario 3: Preparation (requires driveId)
Send-ChatRequest -message "How should I prepare for this Software Engineer drive?" -driveId $drive.id

# Scenario 4: Profile Summary
Send-ChatRequest -message "Can you summarize my student profile?"

Write-Host "`n=== Verification Finished ===" -ForegroundColor Cyan
Write-Host "NOTE: If the status was 503 Service Unavailable, this is EXPECTED when Ollama is not running."
Write-Host "To get real LLM responses:"
Write-Host "1. Install Ollama (https://ollama.ai)"
Write-Host "2. Run: ollama serve"
Write-Host "3. Run: ollama pull llama3"
