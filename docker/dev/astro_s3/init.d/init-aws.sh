#!/bin/bash
awslocal s3 mb s3://astroverse-resources
awslocal s3 ls
echo "-----------------------------------------------------------"
echo "Infomation to use s3 from another local container services:"
echo "    export AWS_ACCESS_KEY_ID=test"
echo "    export AWS_SECRET_ACCESS_KEY=test"
echo "    export AWS_DEFAULT_REGION=ap-southeast-1"
echo "    export LOCALSTACK_ENDPOINT_URL=http://host.docker.internal:4566"
echo "-----------------------------------------------------------"
echo "Exmaple using with awscli:"
echo "    aws --endpoint-url=\$LOCALSTACK_ENDPOINT_URL s3 ls"