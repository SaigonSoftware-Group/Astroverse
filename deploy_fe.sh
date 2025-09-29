#!/bin/bash
# filepath: /Users/leloc/Astroverse/deploy_fe.sh

# Exit on any error
set -e

echo "🚀 Starting frontend deployment process..."

# 1. Navigate to the Astroverse directory
echo "📂 Navigating to Astroverse directory..."
cd frontend/astroverse

# 2. Install dependencies
echo "📦 Installing dependencies..."
npm install

# 3. Build the project
echo "🔨 Building the project..."
npm run build

# 4. Copy build files to S3 bucket
echo "☁️ Copying build files to S3 bucket..."
aws s3 sync ./dist s3://astroverse-dev-frontend-bucket

# 5. Create CloudFront invalidation
echo "🔄 Creating CloudFront invalidation..."
aws cloudfront create-invalidation --distribution-id E3PE9AXPF26WTB --paths "/*"

echo "✅ Deployment complete! Your frontend is now live."