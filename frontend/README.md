# Codeathon Frontend

A real-time coding contest platform built with React, Vite, and Tailwind CSS.

## Features

- **Join Contest Page**: Simple form to enter Contest ID and Username
- **Live Contest Interface**: 
  - Problem viewer with examples and constraints
  - Monaco code editor with syntax highlighting
  - Real-time submission status polling (every 2.5 seconds)
  - Live leaderboard with automatic updates (every 20 seconds)
- **Multi-language Support**: Python, JavaScript, Java, C++, Go
- **Responsive Design**: Works on desktop and tablet devices

## Prerequisites

- Node.js 16+ and npm
- Backend API running on http://localhost:8080

## Installation

```bash
# Install dependencies
npm install
```

## Development

```bash
# Start the development server
npm run dev
```

The app will be available at http://localhost:3000

## Build

```bash
# Create production build
npm run build
```

## Project Structure

```
frontend/
├── src/
│   ├── components/
│   │   ├── CodeEditor.jsx      # Monaco editor with submission logic
│   │   ├── Leaderboard.jsx     # Live leaderboard with polling
│   │   └── ProblemView.jsx     # Problem statement display
│   ├── pages/
│   │   ├── JoinPage.jsx        # Contest join form
│   │   └── ContestPage.jsx     # Main contest interface
│   ├── services/
│   │   └── api.js              # API client for backend
│   ├── App.jsx                 # Main app with routing
│   ├── main.jsx                # Entry point
│   └── index.css               # Tailwind styles
├── index.html
├── vite.config.js
├── tailwind.config.js
└── package.json
```

## API Integration

The frontend communicates with the backend through these endpoints:

- `POST /api/contests/{contestId}/join` - Join a contest
- `GET /api/contests/{contestId}` - Get contest details
- `GET /api/contests/{contestId}/leaderboard` - Get leaderboard
- `POST /api/submissions` - Submit code
- `GET /api/submissions/{submissionId}` - Get submission status

## Key Features Implementation

### Asynchronous Submission Flow
1. User submits code via `POST /api/submissions`
2. Frontend receives `submission_id`
3. Polls `GET /api/submissions/{submissionId}` every 2.5 seconds
4. Displays live status updates ("Queued" → "Running" → "Accepted/Wrong Answer")
5. Shows score, test cases passed, and execution time

### Live Leaderboard
- Automatically refreshes every 20 seconds
- Highlights current user's position
- Color-coded rankings (Gold, Silver, Bronze)
- Shows rank and total score

### Real-Time Experience
- Monaco editor for professional code editing
- Multiple language support with syntax highlighting
- Instant visual feedback on submission status
- No page refreshes required

## Configuration

API base URL can be changed in `vite.config.js`:

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080', // Change this to your backend URL
      changeOrigin: true
    }
  }
}
```

## Technologies Used

- **React 18**: UI framework
- **Vite**: Build tool and dev server
- **Tailwind CSS**: Utility-first CSS framework
- **Monaco Editor**: VS Code's editor for the web
- **React Router**: Client-side routing
- **Axios**: HTTP client

## License

MIT
