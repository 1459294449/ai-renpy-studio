# AI Ren'Py Studio

An AI-powered visual novel creation platform built with Vue 3 and Spring Boot. Create, edit, and build interactive Ren'Py visual novels with AI assistance.

## Features

- 🎨 **Visual Novel Editor** - Intuitive interface for creating and managing story nodes, characters, and choices
- 🤖 **AI Assistant** - Powered by DashScope for intelligent story generation and suggestions
- 🎵 **Music Integration** - MiniMax provider for background music management
- 🌐 **Web Build** - Export projects as playable web-based visual novels
- 👥 **User Management** - Multi-user support with JWT authentication
- 📦 **Asset Management** - Organize and manage images, audio, and other resources

## Tech Stack

**Backend:**
- Spring Boot 4
- Spring Data JPA
- MySQL 8.0
- JWT Authentication

**Frontend:**
- Vue 3
- TypeScript
- Vite
- Pinia (State Management)
- Element Plus (UI Components)

## Quick Start

### Prerequisites
- Java 11+
- Node.js 16+
- Maven 3.6+
- MySQL 8.0 (Docker recommended)

### Installation

1. Clone the repository
```bash
git clone https://github.com/1459294449/ai-renpy-studio.git
cd ai-renpy-studio
```

2. Start MySQL and import the demo data
```bash
# Start a MySQL 8.0 container (creates database + user)
docker run -d --name ai-renpy-mysql -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=ai_renpy_studio \
  -e MYSQL_USER=renpy -e MYSQL_PASSWORD=renpy123 \
  mysql:8.0

# Import the seed data (demo projects, characters, assets, etc.)
docker exec -i ai-renpy-mysql mysql -urenpy -prenpy123 ai_renpy_studio < db/seed.sql
```
The demo asset files (sprites, backgrounds, music, voices) are already included under `data/uploads/`, and the seed data references them.

3. Start the backend (port 8081)
```bash
.\mvnw.cmd spring-boot:run
```

4. Start the frontend development server (port 5173)
```bash
cd frontend
npm install
npm run dev
```

The frontend will automatically proxy API requests to `http://localhost:8081`.

### Default Credentials
- Username: `admin`
- Password: `admin123`

Or:
- Username: `zhangsan`
- Password: `123456`

## Project Structure

```
src/main/java/
├── config/                    # Configuration classes
├── entity/                    # JPA entities
├── repository/                # Data access layer
├── service/                   # Business logic
└── controller/                # REST API endpoints

frontend/src/
├── api/                       # Axios API client
├── components/                # Reusable Vue components
├── layouts/                   # Page layouts
├── router/                    # Route configuration
├── stores/                    # Pinia state management
└── views/                     # Page components
```

## Configuration

Key settings in `src/main/resources/application.yaml`:

| Setting | Default | Description |
|---------|---------|-------------|
| `server.port` | 8081 | Backend server port |
| `dashscope.api-key` | - | DashScope API key (required for AI features) |
| `music.minimax.api-key` | - | MiniMax API key (required for music) |
| `renpy.sdk-path` | - | Path to Ren'Py SDK installation |
| `renpy.output-dir` | `./data/renpy-web-output` | Output directory for web builds |

## API Endpoints

- **Auth**: `/api/auth/*` - Login, logout, token refresh
- **Projects**: `/api/projects/*` - Create, read, update, delete projects
- **Characters**: `/api/characters/*` - Manage story characters
- **Nodes**: `/api/nodes/*` - Manage story nodes and dialogue
- **Choices**: `/api/choices/*` - Manage branching choices
- **Assets**: `/api/assets/*` - Upload and manage resources
- **AI Assistant**: `/api/ai-assistant/*` - AI-powered suggestions
- **Web Build**: `/api/projects/{id}/web-build/*` - Build and export

## Build & Deploy

```bash
# Build backend
mvn clean package

# Build frontend
cd frontend
npm run build

# Output: JAR file in target/ and frontend dist in frontend/dist/
```

## License

MIT

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
