# Use nginx to serve static HTML/CSS files
FROM nginx:alpine

# Copy static files to nginx html directory
COPY . /usr/share/nginx/html

# Print a friendly URL on container start via nginx entrypoint hook
COPY docker-entrypoint.d/ /docker-entrypoint.d/
RUN chmod +x /docker-entrypoint.d/*.sh || true

# Expose port 80
EXPOSE 80

# Start nginx
CMD ["nginx", "-g", "daemon off;"]
