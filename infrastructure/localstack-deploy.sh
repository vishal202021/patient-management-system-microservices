#!/bin/bash
set -e  # stop the script if any command fails

echo "🚀 Starting LocalStack deployment..."

# --- 1️⃣ Set fake AWS credentials for LocalStack ---
export AWS_ACCESS_KEY_ID=test
export AWS_SECRET_ACCESS_KEY=test
export AWS_DEFAULT_REGION=us-east-1

# --- 2️⃣ Define variables ---
ENDPOINT_URL="http://localhost:4566"
BUCKET_NAME="localstack-cdk-bucket"
STACK_NAME="patient-management"
TEMPLATE_FILE="./cdk.out/localstack.template.json"
TEMPLATE_KEY="patient-template.json"
TEMPLATE_URL="${ENDPOINT_URL}/${BUCKET_NAME}/${TEMPLATE_KEY}"
CHANGE_SET_NAME="localstack-changeset"

# --- 3️⃣ Check if LocalStack is running ---
echo "🩺 Checking LocalStack health..."
HEALTH_OUTPUT=$(curl -s ${ENDPOINT_URL}/_localstack/health || true)

if echo "$HEALTH_OUTPUT" | grep -qi 'running'; then
  echo "✅ LocalStack is running and healthy!"
else
  echo "❌ LocalStack is not responding or unhealthy."
  echo "👉 Please ensure your LocalStack Docker container is running (port 4566)."
  exit 1
fi

# --- 4️⃣ Ensure S3 bucket exists in LocalStack ---
echo "📦 Ensuring S3 bucket '${BUCKET_NAME}' exists..."
if ! aws --endpoint-url=${ENDPOINT_URL} s3 ls s3://${BUCKET_NAME} >/dev/null 2>&1; then
  aws --endpoint-url=${ENDPOINT_URL} s3 mb s3://${BUCKET_NAME}
  echo "✅ Bucket created: ${BUCKET_NAME}"
else
  echo "✅ Bucket already exists: ${BUCKET_NAME}"
fi

# --- 5️⃣ Upload template manually to LocalStack S3 ---
echo "📤 Uploading CloudFormation template to LocalStack S3..."
aws --endpoint-url=${ENDPOINT_URL} s3 cp ${TEMPLATE_FILE} s3://${BUCKET_NAME}/${TEMPLATE_KEY}
echo "✅ Template uploaded to LocalStack S3"

# --- 6️⃣ Create or update CloudFormation stack ---
echo "🏗️ Creating CloudFormation change set '${CHANGE_SET_NAME}' for stack '${STACK_NAME}'..."
aws --endpoint-url=${ENDPOINT_URL} cloudformation create-change-set \
  --stack-name ${STACK_NAME} \
  --change-set-name ${CHANGE_SET_NAME} \
  --template-url ${TEMPLATE_URL} \
  --capabilities CAPABILITY_IAM CAPABILITY_NAMED_IAM \
  --change-set-type CREATE || true

# Wait a bit for the change set to register
sleep 5

# Execute the change set
echo "🚀 Executing CloudFormation change set..."
aws --endpoint-url=${ENDPOINT_URL} cloudformation execute-change-set \
  --stack-name ${STACK_NAME} \
  --change-set-name ${CHANGE_SET_NAME}

# Wait for the stack to finish deploying
echo "⏳ Waiting for stack deployment to complete..."
aws --endpoint-url=${ENDPOINT_URL} cloudformation wait stack-create-complete \
  --stack-name ${STACK_NAME} || true

# --- 7️⃣ Retrieve Load Balancer DNS name (if any) ---
echo "🌐 Fetching Load Balancer DNS name..."
LB_DNS=$(aws --endpoint-url=${ENDPOINT_URL} elbv2 describe-load-balancers \
  --query "LoadBalancers[0].DNSName" --output text 2>/dev/null || echo "N/A")

echo "✅ Deployment complete."
echo "🌍 Load Balancer DNS: ${LB_DNS}"
