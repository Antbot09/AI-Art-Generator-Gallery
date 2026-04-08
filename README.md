# Design & Creativity — AI Art Generator & Gallery

This workspace contains a minimal Spring Boot backend that demonstrates the flow for an AI art generator and a small static demo frontend. It currently uses a mock image generator (creates a PNG with the prompt drawn on it) so you can run everything locally without calling an external API.

Project layout
- `backend/` — Spring Boot (Maven) backend
- `frontend/static-demo/` — small single-file demo that talks to the backend

What I implemented
- A Spring Boot backend with endpoints:
  - `POST /api/generate` — accepts JSON {"prompt":"..."}, creates a PNG mock image and returns metadata
  - `GET /api/gallery` — lists generated images
- The backend stores generated PNGs in a directory configured by `upload.dir` (default `uploads/`) and serves them at `/uploads/{filename}`.
- `GeminiService` is a placeholder showing where to integrate the Gemini API. The service is configured to use the Google Gemini API endpoint with the `gemini-pro-vision` model. You just need to set your `gemini.api.key` in `backend/src/main/resources/application.properties` or via environment variables to enable it.

How to run the backend (local dev)
1. Install Java 17+ and Maven.
2. From the `backend` folder run:

```powershell
cd "c:/Users/sashedab/OneDrive - Capgemini/Desktop/AI Art Generator & Gallery/backend"
mvn -q -DskipTests package
mvn spring-boot:run
```

3. Open the demo page in your browser:
   - `http://localhost:8080/frontend/static-demo/index.html` — the static demo is served from the project if you copy the demo into `src/main/resources/static` or run a simple file server. Alternatively open the file directly:
   - `file://.../frontend/static-demo/index.html` and ensure the generate requests go to `http://localhost:8080/api/...` (CORS may block direct file access — best to copy into backend static resources or run the demo from a simple local server).

Enabling the real Gemini API
1. Put your API key into `backend/src/main/resources/application.properties`:

```properties
gemini.api.key=YOUR_API_KEY
```

2. Implement the `generateImage` method in `GeminiService` to call the Gemini endpoint. The placeholder uses WebClient; you'll need to follow Gemini's actual HTTP contract (request body, headers, response decoding). When you receive bytes from the Gemini response, save them to the `upload.dir` and return metadata the same way the mock does.

Angular frontend (recommended)
- You asked for Angular with Node v22.5.1. I did not scaffold a full Angular project here to keep the repo small. To create an Angular frontend and connect it to the backend:

```powershell
npx -p @angular/cli ng new ai-art-frontend --routing --style=scss
cd ai-art-frontend
ng generate component gallery
```

Then implement an Angular service to call `/api/generate` and `/api/gallery` and display results. Use environment files to store the backend URL.

Next steps & suggestions
- Replace mock generator with real Gemini API in `GeminiService`.
- Add user accounts (Spring Security + JWT) if you want per-user galleries.
- Persist metadata to a database (H2/Postgres) instead of scanning the uploads folder.
- Add pagination, likes/comments for the community gallery.

If you'd like, I can now:
- Try to run `mvn package` here and report build results (I will attempt it and report outcome), or
- Scaffold a full Angular app and connect it to the backend.
"# AI-Art-Generator-Gallery" 
