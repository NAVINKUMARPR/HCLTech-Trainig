# Manufacturing Frontend

React and Vite application for the manufacturing production and order tracking system.

## Development

```powershell
cd Project/client
npm install
npm run dev
```

## Structure

```text
client/
├── public/
├── src/
│   ├── assets/
│   ├── components/     # Reusable UI components
│   ├── contexts/       # React context providers
│   ├── hooks/          # Reusable React hooks
│   ├── pages/          # Route-level screens
│   ├── services/       # API clients and HTTP utilities
│   ├── App.jsx
│   ├── App.css
│   ├── index.css
│   └── main.jsx
├── index.html
├── package.json
└── vite.config.js
```

Keep backend code and database configuration outside this directory.
