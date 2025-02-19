#!/bin/bash
set -e
function _help() {
    echo "Usage:"
    echo "   ./terraform.sh  -e [value]  -c [value]  -a [value] -t [optional] -f [optional]"
    echo ""
    echo "   -e [value]                                  Require. Set environment variable."
    echo "   -c [value]                                  Require. Set component variable."
    echo "   -a [value]                                  Require. Set action variable."
    echo ""
    echo "   Environment allow value :                   dev, stg, prd"
    echo "   Action allow value      :                   init, validate, plan, verify-plan, apply, refresh, destroy, show"
    echo "   Component allow value   :                   common, api, admin, platform, landing all(run all components)"
    echo ""
    echo "Optional:"
    echo "   -t [resource]                               Resource to target. Only use for plan action."
    echo "       Usage:"
    echo "           Single target:                      -t aws_lb.this"
    echo "               Example:                        ./terraform.sh -e [value] -c [value] -a [value] -t [resource]"
    echo ""
    echo "           Multiple targets:                   -t aws_lb.this -t aws_iam_role.this"
    echo "               Example:                        ./terraform.sh -e [value] -c [value] -a [value] -t [resource_1] -t [resource_2]"
    echo ""
    echo "   -f [path]                                   The path for plan output file."
    echo "       Note:"
    echo "           - Only support action:              plan, apply"
    echo "           - Default (if not specified):       ./scripts/plan_output/{ENV}/{COMPONENT}.out"
    echo ""
    echo "   -o [option]                                   The path for plan output file."
    echo "       Note:"
    echo "           - Only support import and state action:"
    echo "           - Default (if not specified):       None"
    echo ""
    echo "       Example:                                ./terraform.sh -e [value] -c [value] -a [value] -f [path]"
    echo ""
    echo "Example:"
    echo "   - Run for each component:"
    echo "       Init action:                            ./terraform.sh -e [value] -c [value] -a init"
    echo "       Validate action:                        ./terraform.sh -e [value] -c [value] -a validate"
    echo "       State list action:                      ./terraform.sh -e [value] -c [value] -a 'state list'"
    echo "       State show action:                      ./terraform.sh -e [value] -c [value] -a 'state show' -o 'terraform_resource_id'"
    echo "       Import action:                          ./terraform.sh -e [value] -c [value] -a 'import' -o 'terraform_resource_id aws_id'"
    echo "       Plan action:"
    echo "           Use case 1:                         ./terraform.sh -e [value] -c [value] -a plan"
    echo "           Use case 2:                         ./terraform.sh -e [value] -c [value] -a plan -f [path]"
    echo "           Use case 3:                         ./terraform.sh -e [value] -c [value] -a verify-plan"
    echo "       Apply action:"
    echo "           Use case 1:                         ./terraform.sh -e [value] -c [value] -a apply"
    echo "           Use case 2:                         ./terraform.sh -e [value] -c [value] -a apply -f [path]"
}
while getopts ":e:c:a:d:t:o:f:h" opt; do
    case $opt in
    e)
        ENV=$OPTARG
        ;;
    c)
        COMPONENT=$OPTARG
        ;;
    a)
        ACTION=$OPTARG
        ;;
    o)
        OPTIONS=$OPTARG
        ;;
    t)
        targets+=("$OPTARG")
        for target in "${targets[@]}"; do
            target_list+="-target=$target "
        done
        ;;
    f)
        PLAN_OUTPUT_FILE="$OPTARG"
        ;;
    h)
        _help
        exit 0
        ;;
    ?)
        echo "Option -$OPTARG requires an argument." >&2
        echo ""
        _help
        exit 1
        ;;
    esac
done
# Get project config
project_config=$(cat ./project_config/config.json)
# Variables
PROJECT_NAME=$(echo "${project_config}" | jq -r '.project')
REGION=$(echo "${project_config}" | jq -r '.aws_region')
TF_CONFIG="./environments/${ENV}/${COMPONENT}/tf_conf.tf"
if [[ -f "$TF_CONFIG" ]]; then
  #S3_BACKEND_BUCKET=$(awk -F= '/bucket/ {gsub(/"/, "", $2); print $2}' "$tf_config_file" | tr -d ' ')
  #echo "S3 backend Bucket: ${S3_BACKEND_BUCKET}"
  S3_BACKEND_BUCKET=$(cat $TF_CONFIG |grep bucket | sed -n 's/.*"\([^"]*\)".*/\1/p')
  echo $S3_BACKEND_BUCKET
else
  S3_BACKEND_BUCKET="${PROJECT_NAME}-${ENV}-terraform"
  #echo "S3 backend Bucket: ${S3_BACKEND_BUCKET}"
fi

case ${ENV} in
"dev") ENV_LONG="development" ;;
"stg") ENV_LONG="staging" ;;
"prd") ENV_LONG="production" ;;
*) echo "Invalid env name" ;;
esac
AWS_PROFILE="${PROJECT_NAME}-${ENV}"
echo $AWS_PROFILE
S3_URI_TERRAFORM_PLAN="s3://${PROJECT_NAME}-${ENV}-terraform/terraform-plan-output"
SCRIPT_PATH=$(pwd)
VAR_FILE="${SCRIPT_PATH}/tfvars/${ENV}.tfvars"
# Arguments
ACTIONs=("init" "validate" "plan" "apply" "destroy" "refresh" "show")
ENVs=("dev" "stg" "prd")
AUTOMATION_COMPONENT=("common" "admin" "api" "landing" "platform" )
AUTOMATION_ACTION=("init" "plan" "apply")
# Function
function create_s3_backend_bucket_if_not_exist() {
    aws s3api get-bucket-location --bucket ${S3_BACKEND_BUCKET} --profile ${AWS_PROFILE} || create_s3_backend_bucket
}
function create_s3_backend_bucket() {
    aws s3api create-bucket --bucket ${S3_BACKEND_BUCKET} --profile ${AWS_PROFILE} \
        --create-bucket-configuration LocationConstraint=${REGION} &&
        aws s3api put-bucket-versioning --bucket ${S3_BACKEND_BUCKET} --profile ${AWS_PROFILE} \
            --versioning-configuration Status=Enabled
}
function copy_plan_output() {
    local source=$1
    local destination=$2
    local changed=$3
    if [ -z "${changed}" ]; then
        aws s3 cp ${source} ${destination} --profile ${AWS_PROFILE} --region ${REGION}
    else
        aws s3 cp ${source} ${destination} --metadata CHANGED=${changed} --profile ${AWS_PROFILE} --region ${REGION}
    fi
}
function init() {
    #export TF_LOG=DEBUG
    echo "profile: $AWS_PROFILE"
    echo "region: $REGION"
    echo "component: $COMPONENT"
    echo "s3 bucket backend: $S3_BACKEND_BUCKET"
    echo "project: $PROJECT_NAME"
    echo "env: $ENV"
    create_s3_backend_bucket_if_not_exist
    terraform init -input=false --reconfigure \
        -var-file=${VAR_FILE} \
        -var "aws_profile=$AWS_PROFILE" \
        -var "aws_region=$REGION" \
        -var "project_name=$PROJECT_NAME" \
        -var "env=$ENV" \
        -var "env_long=$ENV_LONG" \
        -var "backend_bucket=$S3_BACKEND_BUCKET" \
        -backend-config="region=${REGION}" \
        -backend-config="bucket=${S3_BACKEND_BUCKET}" \
        -backend-config="key=${COMPONENT}/terraform.tfstate"
}
function validate() {
    terraform validate
}
function plan() {
     # in case running with extra provided arg e.g: ./terraform.sh -e dev -c common -a plan -o "-var enable_maintainance_mode=true"
    local plan_output_file=$1
    terraform plan \
        -lock=true -input=false \
        -var-file=${VAR_FILE} \
        -var "aws_profile=$AWS_PROFILE" \
        -var "aws_region=$REGION" \
        -var "project_name=$PROJECT_NAME" \
        -var "env=$ENV" \
        -var "env_long=$ENV_LONG" \
        -var "backend_bucket=$S3_BACKEND_BUCKET" \
        -out=${plan_output_file} \
        ${OPTIONS} \
        ${target_list}
}
function plan_and_check() {
    set +e
    local plan_output_file=$1
    local component=$2
    terraform plan \
        -lock=true -input=false \
        -var-file=${VAR_FILE} \
        -var "aws_profile=$AWS_PROFILE" \
        -var "aws_region=$REGION" \
        -var "project_name=$PROJECT_NAME" \
        -var "env=$ENV" \
        -var "env_long=$ENV_LONG" \
        -var "backend_bucket=$S3_BACKEND_BUCKET" \
        -out=${plan_output_file} \
        -detailed-exitcode
    copy_plan_output ${plan_output_file} "${S3_URI_TERRAFORM_PLAN}/${component}.out" $?
    set -e
}
function apply() {
    local plan_output_file=$1
    terraform apply -lock=true ${plan_output_file}
}
function show() {
    local plan_output_file=$1
    terraform show ${OPTIONS} ${plan_output_file}
}
function state_action() {
    terraform ${ACTION} ${OPTIONS}
}
function import_action() {
    terraform ${ACTION} \
        -var-file=${VAR_FILE} \
        -var "aws_profile=$AWS_PROFILE" \
        -var "aws_region=$REGION" \
        -var "project_name=$PROJECT_NAME" \
        -var "env=$ENV" \
        -var "env_long=$ENV_LONG" \
        -var "backend_bucket=$S3_BACKEND_BUCKET" \
        ${OPTIONS}
}
function other() {
    terraform ${ACTION} -var-file=${VAR_FILE} ${target_list}
}
function run_terraform() {
    local ENV=$1
    local COMPONENT=$2
    local ACTION=$3
    local PLAN_OUTPUT_FILE=$4
    # Validate environment
    if ! [[ "${ENVs[@]}" =~ "${ENV}" ]]; then
        _help
        exit 1
    fi
    # Validate component
    # if ! [[ "${COMPONENTs[@]}" =~ "${COMPONENT}" ]]; then _help; exit 1; fi
    if [[ -d "${EXEC_DIR}/" ]]; then
        echo "Terraform [${ACTION}] [${COMPONENT}]"
    else
        echo "Invalid component."
        exit 1
    fi
    # Move to execution dir
    cd ${EXEC_DIR}
    if [[ ${ACTION} = "validate" ]]; then
        validate
    elif [[ ${ACTION} = "init" ]]; then
        init
    elif [[ ${ACTION} = "plan" ]]; then
        plan ${PLAN_OUTPUT_FILE}
    elif [[ ${ACTION} = "verify-plan" ]]; then
        plan_and_check ${PLAN_OUTPUT_FILE} ${COMPONENT}
    elif [[ ${ACTION} = "apply" ]]; then
        apply ${PLAN_OUTPUT_FILE}
    elif [[ ${ACTION} = "show" ]]; then
        show ${PLAN_OUTPUT_FILE}
    elif [[ ${ACTION} = state* ]]; then
        state_action
    elif [[ ${ACTION} = import* ]]; then
        import_action
    elif [[ ${ACTION} = "refresh" || ${ACTION} = "destroy" ]]; then
        other
    else
        _help
    fi
    # Return scripts dir
    cd ${SCRIPT_PATH}
}
# Main execution

if [[ -z "${ASSUMED_ROLE}" ]] || [[ ${ASSUMED_ROLE} != ${AWS_PROFILE} ]]; then
    echo "[WARN] No ASSUMED_ROLE found or Incorrect ASSUMED_ROLE."
    echo "[WARN] Run eval \$(assume-role ${AWS_PROFILE}) to avoid this warning."
    #Test
    eval $(assume-role ${AWS_PROFILE})
    # read -p "Run assume-role? Y/n" -n 1 -r
    # echo
    # if [[ $REPLY =~ ^(Y| ) ]] || [[ -z $REPLY ]]; then
    #     eval $(assume-role ${AWS_PROFILE})
    # fi
fi

if [[ ${COMPONENT} = "all" ]]; then
    for _component in "${AUTOMATION_COMPONENT[@]}"; do
        EXEC_DIR="${SCRIPT_PATH}/environments/${ENV}/${_component}"
        PLAN_OUTPUT_FILE="${SCRIPT_PATH}/plan_output/${ENV}/${_component}.out"
        run_terraform ${ENV} ${_component} ${ACTION} ${PLAN_OUTPUT_FILE}
    done
else
    EXEC_DIR="${SCRIPT_PATH}/environments/${ENV}/${COMPONENT}"
    if [[ -z ${PLAN_OUTPUT_FILE} ]]; then
        PLAN_OUTPUT_FILE="${SCRIPT_PATH}/plan_output/${ENV}/${COMPONENT}.out"
    fi
    run_terraform ${ENV} ${COMPONENT} ${ACTION} ${PLAN_OUTPUT_FILE}
fi

