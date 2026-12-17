# Product Page Publishing Studio

Spring Boot 3 backend + React/Vite frontend for editing, previewing, approving, publishing, and rolling back product pages.

## Backend
```bash
cd backend
./mvnw spring-boot:run
```
API docs: http://localhost:8082/swagger-ui.html

## Frontend
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173

## Demo accounts
- editor1@demo.com / Password@123 (Alpha Store editor)
- publisher1@demo.com / Password@123 (Alpha Store publisher)
- editor2@demo.com / Password@123 (Beta Store editor)

## Tests
```bash
cd backend && ./mvnw test
```
3 integration tests pass: publish/rollback flow, invalid block, unpublished not public.

## Docker
```bash
docker compose up --build
```
