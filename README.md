# Sadness Party Server

Java WebSocket server for the Sadness Client party system.

## Deploy on Render

1. Create a free account at https://render.com
2. Create a new Web Service
3. Connect your GitHub repository (or use Docker)
4. Render will detect the Dockerfile and build automatically
5. Set environment variable `SADNES_SECRET_KEY` if needed (default key is built in)
6. The server listens on the port provided by Render via `PORT`

## Local run

```
java -jar build/libs/SadnessServer-1.0-SNAPSHOT-all.jar 18765
```
