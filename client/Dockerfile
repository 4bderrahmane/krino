# Replaced minimal ENTRYPOINT image with a multi-stage Dockerfile for building a Vite + React (TypeScript) app and serving it with nginx
# Build stage. Node 22 matches CI; Vite 7 requires Node 20.19+ / 22.12+.
FROM node:26-alpine AS builder

WORKDIR /app

# copy package manifests first for better caching
COPY package*.json ./

# install dependencies (use npm ci when lockfile exists, otherwise npm install)
RUN npm set progress=false && \
    if [ -f package-lock.json ]; then \
      npm ci --silent; \
    else \
      npm install --silent; \
    fi

# copy rest of the sources and build
COPY . .
ENV NODE_ENV=production
RUN npm run build

# Production image: nginx preconfigured to run without root (unprivileged port, writable
# pid and temp paths).
FROM nginxinc/nginx-unprivileged:stable-alpine AS production

# Root only for the build steps below, so the served files stay read-only to nginx.
USER root

# Remove default nginx static files
RUN rm -rf /usr/share/nginx/html/*

# Copy built files from builder
COPY --from=builder /app/dist /usr/share/nginx/html

# Copy custom nginx config to enable SPA routing
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 8080

# The image's nginx user; numeric so orchestrators can verify it is not root.
USER 101

# Checks nginx only: a backend outage must not mark the client unhealthy.
HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
    CMD ["wget", "-q", "-O", "/dev/null", "http://127.0.0.1:8080/"]

CMD ["nginx", "-g", "daemon off;"]
