# Production Deployment Guide: Nexus Code Judge

Since your full stack application has been monolithic-compiled into Spring Boot (meaning the static frontend HTML is served securely via the backend proxy automatically) and bundled via a customized **Docker Environment**, deployment is incredibly streamlined. 

Follow these steps to unleash your app on the public internet.

## Prerequisites
1. A Git repository to push your current code to (e.g., GitHub, GitLab).
2. A Cloud VPS (Virtual Private Server). Recommended options:
   * **DigitalOcean Droplet** (Ubuntu 22.04) 
   * **AWS EC2 Instance** (Ubuntu)
   * **Linode** or **Vultr**

## Step 1: Push your Code to GitHub
Open your terminal inside your `D:\AI Feedback` project directly and commit everything:

```bash
git init
git add .
git commit -m "Initial commit for production"
```
*(Add your Github repository remote origin and push it up).*

## Step 2: Set up your Cloud Server
1. Go to your cloud provider and spin up an **Ubuntu** Linux server.
2. SSH into your server:
   ```bash
   ssh root@<YOUR_SERVER_PUBLIC_IP>
   ```

## Step 3: Install Docker & Docker Compose on the Server
Once logged securely into your newly minted cloud server, install the Docker engine:
```bash
# Update packages
sudo apt-get update

# Install Docker
sudo apt-get install -y docker.io docker-compose

# Start the Docker daemon dynamically
sudo systemctl enable docker
sudo systemctl start docker
```

## Step 4: Clone your Repository & Run
Pull down the private code repository to your shiny new Ubuntu machine:
```bash
git clone <YOUR_GITHUB_REPO_URL>
cd <YOUR_REPO_NAME>
```

Now, kickstart the entire orchestrated platform in detached mode:
```bash
docker-compose up --build -d
```
> **What this does:** Docker precisely pulls a lightweight Alpine Linux JDK Environment to compile the Spring Boot JAR file, fires up a dedicated MySQL database container, securely injects your root passwords via environment property injections, configures all networking bindings automatically, installs `javac` and `java` natively so that arbitrary user-submitted code can be dynamically ProcessBuilt without sandbox errors, and hosts everything onto port 8080.

## Step 5: Test it Live!
Open any browser anywhere in the world and type:
`http://<YOUR_SERVER_PUBLIC_IP>:8080/index.html`

### (Optional) Step 6: Map to a Custom Domain (Nginx)
If you bought a domain (e.g., `mycodejudge.com`), you can use Nginx to map port 8080 to your domain cleanly:
1. `sudo apt-get install nginx`
2. Update the configuration config (`/etc/nginx/sites-available/default`):
   ```nginx
   server {
       listen 80;
       server_name mycodejudge.com;

       location / {
           proxy_pass http://localhost:8080;
       }
   }
   ```
3. `sudo systemctl restart nginx`
