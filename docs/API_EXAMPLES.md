# API Examples

All secured endpoints require `Authorization: Bearer <token>`.

## Register

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"doctor01","email":"doctor01@example.com","password":"StrongPass123"}'
```

## Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"doctor01","password":"StrongPass123"}'
```

## Create Patient

```bash
curl -X POST http://localhost:8080/api/patients \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Zhang Wei","gender":"MALE","phone":"13800000000","chronicDiseases":"Hypertension"}'
```

## Submit Diagnosis

```bash
curl -X POST http://localhost:8080/api/diagnoses \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "patientId": 1,
    "chiefComplaint": "Chest pain for two hours",
    "symptoms": ["Chest pain", "Sweating"],
    "indicators": {
      "troponin": 0.08,
      "systolic_bp": 165
    }
  }'
```

## Review Diagnosis

```bash
curl -X POST http://localhost:8080/api/diagnoses/1/review \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"confirmedDisease":"Acute coronary syndrome","reviewer":"Dr. Li"}'
```

## Analytics Dashboard

```bash
curl "http://localhost:8080/api/analytics/dashboard?days=30&trendLimit=5" \
  -H "Authorization: Bearer $TOKEN"
```
