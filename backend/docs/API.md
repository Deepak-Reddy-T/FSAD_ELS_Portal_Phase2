# Equipment Lending API

Base URL
- http://localhost:8080

Auth
- Scheme: Bearer JWT
- Header: `Authorization: Bearer <token>`
- Public endpoints do not require a token (auth, public equipment routes).

## Authentication

- POST /api/auth/login
  - Body (application/json):
    {
      "username": "alice",
      "password": "secretpw"
    }
  - 200 Response (application/json):
    {
      "token": "<jwt>",
      "type": "Bearer",
      "id": 1,
      "username": "alice",
      "email": "a@example.com",
      "firstName": "Alice",
      "lastName": "Doe",
      "role": "STUDENT"
    }
  - 401 Response (application/json): ErrorResponse

- POST /api/auth/signup
  - Body (application/json):
    {
      "username": "bob",
      "email": "b@example.com",
      "password": "secretpw",
      "firstName": "Bob",
      "lastName": "Builder",
      "role": "STUDENT"
    }
  - 200 Response (text/plain): "User registered successfully"

## Equipment

Public (no auth)
- GET /api/equipment/public/all
- GET /api/equipment/public/available
- GET /api/equipment/public/category/{category}
- GET /api/equipment/public/categories
- GET /api/equipment/public/search?name=... 
- GET /api/equipment/public/{id}

Management (auth required)
- POST /api/equipment
  - Body: Equipment
- PUT /api/equipment/{id}
  - Body: Equipment
- DELETE /api/equipment/{id}

Note: Currently these management endpoints require authentication but are not role-restricted in code.

## Borrow Requests (auth required)

- POST /api/requests
  - Body (application/json): BorrowRequestDto
- GET /api/requests/my-requests
- GET /api/requests/pending
- GET /api/requests/all
- GET /api/requests/{id}
- PUT /api/requests/{id}/approve
  - Body (text/plain, optional): admin notes
- PUT /api/requests/{id}/reject
  - Body (text/plain, optional): admin notes
- PUT /api/requests/{id}/borrowed
- PUT /api/requests/{id}/returned

## Admin (auth required, SecurityConfig restricts /api/admin/** to ADMIN role)

- GET /api/admin/dashboard
  - 200 Response (application/json):
    {
      "adminName": "First Last",
      "totalEquipment": 42,
      "availableEquipment": 30,
      "borrowedEquipment": 12
    }

## Data Models (abridged)

- Equipment
  - id: number(int64)
  - name: string
  - category: string
  - condition: string
  - quantity: number
  - availableQuantity: number
  - description: string

- BorrowRequestDto
  - equipmentId: number(int64)
  - quantity: number (>=1)
  - purpose: string (<=500)

- BorrowRequest
  - id: number
  - user: User
  - equipment: Equipment
  - quantity: number
  - requestDate: datetime
  - borrowDate: datetime|null
  - returnDate: datetime|null
  - status: PENDING|APPROVED|REJECTED|BORROWED|RETURNED
  - purpose: string
  - adminNotes: string

- User
  - id, username, email, firstName, lastName, role

- ErrorResponse
  - timestamp, status, error, message, path

## Error Format

Example 401:
{
  "timestamp": "2025-10-28T17:14:55.123Z",
  "status": 401,
  "error": "Authentication Failed",
  "message": "Username or password is incorrect",
  "path": "/api/auth/login"
}

## OpenAPI Specification

- File: `backend/docs/openapi.yaml`
- View in Swagger Editor:
  - Open https://editor.swagger.io and import the file.
- View with Redocly CLI (optional):
  - npm i -g @redocly/cli
  - redocly preview-docs backend/docs/openapi.yaml

## Curl Examples

- Login
  curl -s -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"alice","password":"secretpw"}'

- List available equipment
  curl -s http://localhost:8080/api/equipment/public/available

- Create a borrow request (replace TOKEN)
  curl -s -X POST http://localhost:8080/api/requests \
    -H "Authorization: Bearer TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"equipmentId":1,"quantity":2,"purpose":"Project"}'

- Approve a request with notes (replace TOKEN)
  curl -s -X PUT http://localhost:8080/api/requests/100/approve \
    -H "Authorization: Bearer TOKEN" \
    -H "Content-Type: text/plain" \
    --data "Approved for 7 days"
