# Krikbuzz Live

### Your Cricket. Your Match. Every Ball, Live.

**Krikbuzz Live** is a real-time cricket match centre designed to bring cricket fans closer to the action. It combines live ball-by-ball updates, match insights, AI-powered commentary, predictions, leaderboards, and fan interaction in one platform.

  **Live Demo:** https://krikbuzz-live-ten-zeta.vercel.app/  
  **GitHub Repository:** https://github.com/SathishChekuri/Krikbuzz-Live

---

## About the Project

Following a cricket match shouldn't mean switching between multiple platforms to check scores, discuss moments, and understand match situations.

Krikbuzz Live aims to provide a unified cricket experience where users can follow every delivery, explore match statistics, predict upcoming overs, compete with other fans, and interact with an AI-powered match assistant.

The platform is designed with a real-time backend architecture, persistent data storage, and AI integration to deliver an engaging and responsive experience.

##  Key Features

- **Live Scoreboard:** Follow match scores, wickets, overs, and run rates.
- **Ball-by-Ball Updates:** Stay updated with every delivery in real time.
- **AI Commentary:** Generate contextual commentary based on match events.
- **Match Predictions:** Predict the number of runs scored in upcoming overs.
- **Live Leaderboard:** Compete with other fans and track prediction points.
- **Fan Chat:** Interact and discuss match moments with other users.
- **Ask the Match:** Ask questions about the ongoing match and receive AI-generated answers.
- **Authentication:** User registration, login, and role-based access.
- **Live Demo Match:** An automated cricket match simulator for continuous live updates.

##  Tech Stack

| Category | Technologies |
|---|---|
| Frontend | React.js, Vite, JavaScript |
| Backend | Java 21, Spring Boot |
| Database | PostgreSQL |
| Real-time Communication | WebSocket |
| Security | Spring Security, JWT |
| AI Integration | Google Gemini API |
| API Communication | REST APIs |
| Deployment | Vercel (Frontend) |
| Version Control | Git, GitHub |

## System Architecture

```text
             ┌─────────────────────────┐
             │      React Frontend     │
             │     (Vite + UI)         │
             └────────────┬────────────┘
                          │
              REST API / WebSocket
                          │
             ┌────────────▼────────────┐
             │    Spring Boot Backend  │
             │                         │
             │  Authentication         │
             │  Match Management       │
             │  Ball Simulator         │
             │  Predictions            │
             │  Leaderboard            │
             │  Fan Chat               │
             │  AI Integration         │
             └───────┬─────────┬───────┘
                     │         │
             ┌───────▼────┐ ┌──▼────────────┐
             │ PostgreSQL │ │ Gemini API    │
             │ Database   │ │ AI Services   │
             └────────────┘ └───────────────┘
```

##  How It Works

1. Users register or log in to access the platform.
2. Users open a match and view its scoreboard.
3. The backend processes match events and stores deliveries with sequential identifiers.
4. WebSocket connections distribute live updates to connected users.
5. Users submit predictions before an over begins.
6. The system evaluates predictions and updates leaderboard points.
7. Fans interact through match-based chat.
8. The AI assistant generates commentary and answers questions using available match information.

##  Project Structure
```text
Krikbuzz-Live/
│
├── backend/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── com/krikbuzz/
│       │   │       ├── config/
│       │   │       ├── controller/
│       │   │       ├── dto/
│       │   │       ├── entity/
│       │   │       ├── repository/
│       │   │       ├── security/
│       │   │       ├── service/
│       │   │       ├── simulator/
│       │   │       └── websocket/
│       │   │
│       │   └── resources/
│       │
│       └── test/
│
├── frontend/
│   ├── public/
│   └── src/
│       ├── assets/
│       ├── components/
│       ├── pages/
│       ├── services/
│       ├── hooks/
│       ├── context/
│       └── utils/
│
├── docs/
│   └── ARCHITECTURE.md
│
├── .env.example
│
└── README.md
```

### Root-Level Files

- `docs/ARCHITECTURE.md` – Project architecture and technical design documentation.
- `.env.example` – Example environment variables required to configure the application.
- `README.md` – Project overview, features, technology stack, and setup instructions.

##  Getting Started

Follow these steps to run the project locally.

### Prerequisites

Make sure you have installed:

- Java 21 or compatible project JDK
- Node.js and npm
- PostgreSQL
- Git
- Google Gemini API key (for AI features)

### 1. Clone the Repository

```bash
git clone https://github.com/SathishChekuri/Krikbuzz-Live.git
cd Krikbuzz-Live
```

### 2. Configure PostgreSQL

1. Start your PostgreSQL server.
2. Create a database named `krikbuzz_live`.
3. Configure the database connection in the backend's `application.properties` file.
4. Keep your database credentials outside version control.

### 3. Run the Backend

```bash
cd backend
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

Or, if Maven is installed:

```bash
mvn spring-boot:run
```

### 4. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the local URL displayed by Vite in your browser.

> Note: Configure the backend URL, database credentials, and Gemini API key according to your local environment and application configuration.

##  Security

The application is designed to use:

- Secure password hashing.
- JWT-based authentication.
- Role-based authorization for fans and administrators.
- Server-side validation of user requests.
- Chat rate limiting and AI-assisted content moderation.
- Environment variables for sensitive configuration.

##  AI Capabilities

Krikbuzz Live integrates AI to enhance the cricket experience.

**AI Commentary:** Generates short, contextual commentary using delivery information.

**Ask the Match:** Answers questions using stored match information rather than inventing statistics.

**Chat Moderation:** Helps identify and block inappropriate chat messages.

##  Future Enhancements

- Push notifications for wickets and important match events.
- Progressive Web App (PWA) support.
- Offline match information.
- AI-generated innings summaries and match highlights.
- Voice-based match interaction.
- Redis Pub/Sub for scaling real-time event distribution.

##  Project Status

**Development in Progress**

Krikbuzz Live is being developed incrementally, with a focus on real-time communication, backend reliability, AI integration, and a responsive user experience.

##  Project Goals

- Build a real-time application using WebSocket technology.
- Develop scalable REST APIs using Spring Boot.
- Implement secure authentication and authorization.
- Work with persistent relational data using PostgreSQL.
- Integrate LLM capabilities into a practical application.
- Understand real-world challenges involving concurrent users and real-time event delivery.

##  Developer

**Sathish Chekuri**

B.Tech – Computer Science and Engineering

- GitHub: https://github.com/SathishChekuri
- Project: https://github.com/SathishChekuri/Krikbuzz-Live
- Live Application: https://krikbuzz-live-ten-zeta.vercel.app/

---
