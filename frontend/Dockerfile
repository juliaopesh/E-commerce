# Test stage: Run tests
FROM node:20-alpine AS test

WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
# Tests will be run via docker compose command, not during build
# This stage is just for setting up the test environment

# Build stage: React + TS
FROM node:20-alpine AS build

WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

# Runtime: Nginx serving built assets
FROM nginx:1.25-alpine

# Your API proxy to backend:8080
COPY default.conf /etc/nginx/conf.d/default.conf

# Built React app
COPY --from=build /app/dist /usr/share/nginx/html

# Friendly startup message
RUN mkdir -p /docker-entrypoint.d/ && \
    echo '#!/bin/sh' > /docker-entrypoint.d/99-print-url.sh && \
    echo 'printf "\nFrontend available at: http://localhost:3000\n\n"' >> /docker-entrypoint.d/99-print-url.sh && \
    chmod +x /docker-entrypoint.d/99-print-url.sh

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
