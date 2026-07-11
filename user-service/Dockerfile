# ── Runtime stage ──────────────────────────────────────────
FROM node:24-alpine
WORKDIR /app
COPY package*.json ./
RUN npm install --omit=dev
COPY . .
RUN chown -R node:node /app
USER node
EXPOSE 8082
CMD ["node", "app.js"]
