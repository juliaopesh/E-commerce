# Placeholder App (Backend + Frontend)

This repository contains a functional placeholder application deployed with Docker Compose:

- Backend: Java Spring Boot (Gradle)
- Frontend: Static HTML/CSS/JS served by NGINX
- No database yet (a Python service will be added next week)


## Developing with Docker

The project is set up as 2 containers (frontend and backend). You will need to [have Docker installed](https://www.docker.com/products/docker-desktop/).

## Build Tools

- Java/Spring Boot uses Gradle wrapper
- Frontend is static (no Node/React build)


## Branching and Merging

  Pushes to the main branch are disabled.  Developers should make a branch for the issue they are working on and merge the branch when the issue is complete.  Merged branches may be deleted.  A code review is required in order to merge a branch.

  The code review can be minimal for the first sprint.  During the second sprint you will focus more on code reviews.


## Run locally

From the repository root:

```powershell
docker compose build
docker compose up
```

- Frontend: http://localhost:3000
- Backend health: http://localhost:8080/health
- Backend root: http://localhost:8080/



##  Deploy

You will deploy this project on your group's server.   Sprints will be graded from the version on the server.  You may not use the server for development.  It is deployment only.   


1. Make sure your project compiles, builds and runs with docker compose
1. There are two docker compose files in the project. For deployment use the one that has deploy in the name.
1. Edit the deployment compose file to ensure that the ngnix proxy has the correct configuration for your server and not the silver server.
1. Edit the configuration file for the ngnix proxy in the swag folder.  You will need to edit the server name.
1. Create a deployment branch in your git repo and merge the working, deployable version of your code to that branch.
1. Log in to your assigned server
    - groupname.socs.uoguelph.ca
    - ssh to server
    - make sure you have the vpn running or are on campus
    - username is `socs`
    - the password was sent to your team in your private channel
1. On your server, create an ssh key pair
    - `ssh-keygen -t ed25519`
    - hit enter to skip creating a passphrase
    - hit enter to accept default save location and filenames
    - copy the generated key
        - `cat ~/.ssh/id_ed25519.pub`
        - copy the output to your clipboard
1. Create an deploy token in gitlab
    - navigate to the project (not the group)
    - go to settings|repository
    - scroll down to the `deploy keys` section
    - add a new key
        - the name doesn't matter
        - paste in the copied key
        - do not grant write permission
        - click add key    
1. clone your repo onto your assigned server
    - use ssh to clone, not https
    - the deploy key will take care of authentication. Do not use your own username/password
    - check out the deployment branch
    - `sudo docker compose -f <name of deployment yaml file> up -d`
    - NOTE: The `-d` flag runs Docker Compose in detached (daemon) mode, so you will not see build/startup logs in your terminal. The first build can take several minutes (pulling images, installing dependencies), so for your first few runs omit `-d` to watch progress and spot errors early.
        - First time on the server (recommended): `sudo docker compose -f compose.deploy.yaml up`. Press Ctrl-C to initiate a graceful shutdown when you’re done (Compose sends signals to stop containers cleanly). 
        - Run in the background later: `sudo docker compose -f compose.deploy.yaml up -d`  To stop containers started with `-d`, use: `sudo docker compose -f compose.deploy.yaml down`.
1. Connect to your service
    - https://<yourgroupname>.socs.uoguelph.ca
    - you will get the security risk message, just accept it for the moment
    - check the operations of your program to make sure it is all working
1. Remove staging flag
    - if the program is working correctly, take it down with
        - `sudo docker compose -f <name of deployment yaml file> down`
    - edit the production compose file to change `staging = true` to `staging = false`
    - restart the service
        - `sudo docker compose -f <name of deployment yaml file> up -d`
        - ngnix will automatically get a certificate from letsencrypt that will allow for warning-free https interactions
        - it might take a few minutes.  Be patient
## Product Splash Page

The frontend serves a splash page with a simple product pitch. Update `frontend/index.html` to tailor your team's product messaging.

Next sprint: add the Python container and integrate it with the backend API.



