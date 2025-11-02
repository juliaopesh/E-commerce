# Use nginx to serve static HTML/CSS files
FROM nginx:alpine

# Copy static files to nginx html directory
COPY . /usr/share/nginx/html

# Print a friendly URL on container start via nginx entrypoint hook
RUN mkdir -p /docker-entrypoint.d/
RUN echo '#!/bin/sh' > /docker-entrypoint.d/99-print-url.sh && \
    echo '# Print a simple clickable URL for the static site' >> /docker-entrypoint.d/99-print-url.sh && \
    echo 'printf "\nFrontend available at: http://localhost:3000\n\n"' >> /docker-entrypoint.d/99-print-url.sh && \
    chmod +x /docker-entrypoint.d/99-print-url.sh

# Expose port 80
EXPOSE 80

# Start nginx
CMD ["nginx", "-g", "daemon off;"]
