# Frontend Starter

This is a Vite + React frontend for the Internship Recommendation System backend.

## Run

1. Install dependencies:
   `npm install`
2. Start the dev server:
   `npm run dev`

The app proxies `/api` requests to the backend at `http://localhost:8080` during local development.

To point the frontend at a different backend directly, create a `.env` file:

`VITE_API_BASE_URL=http://localhost:8080`

## Tailwind CSS

Tailwind CSS is now configured in this frontend.

- Config: `tailwind.config.js`
- PostCSS: `postcss.config.js`
- Entry stylesheet: `src/styles.css`

You can start using utility classes directly in JSX, for example:

`<div className="rounded-2xl bg-white p-6 shadow-panel">...</div>`

The existing custom CSS is still available, so you can migrate page-by-page instead of restyling everything at once.

## Included

- Register form
- Login form
- JWT storage in `localStorage`
- Protected internship fetch using the stored token
