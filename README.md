# Society Maintenance Management

Full-stack starter implementation using:
- React (`frontend/`)
- Spring Boot + JWT + role-based authorization (`backend/`)

## Core Features Included
- JWT authentication and roles (`ADMIN`, `RESIDENT`)
- Resident registration with flat number
- Dashboard summary (dues, notices, meetings, complaint status)
- Notice board (admin CRUD, resident view/search)
- Complaint management (resident raise, admin status update)
- Meetings/events (admin create, resident RSVP)
- Maintenance dues (admin monthly generate, resident payment history/status)
- Responsive UI with collapsible sidebar and status color coding

## Run Backend
```bash
cd backend
mvn spring-boot:run
```

Default seeded admin:
- Email: `admin@society.com`
- Password: `admin123`

Backend base URL: `http://localhost:8080`

## Run Frontend
```bash
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

## API Prefix
All APIs are under: `http://localhost:8080/api`
