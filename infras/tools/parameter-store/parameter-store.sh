#!/bin/bash

ACTIONs=("list" "get" "update" "clear" "search_var" "update_var")

function _help() {
    echo    "Usage:"
    echo    "   ./parameter-store.sh -a [action] -p [name] -f [filename]"
    echo    ""
    echo    "   -a [action]                                  Require. Set action variable."
    echo    "   -f [filename]                                Set file name variable to store. Default: [parameter name].json"
    echo    "   -p [parameter name]                          Set parameter store Name variable."
    echo    "   -v [variable]                                Variable to search/update in all parameter stores."
    echo    "   -d [value]                                Value of variable to update in all parameter stores."
    echo    ""
    echo    "   Action allow value:                          list, get, update, search_var, update_var, clear"
}

while getopts ":a:p:f:h:v:d:" opt; do
    case $opt in
        a)
            ACTION=$OPTARG
            if ! [[ "${ACTIONs[@]}" =~ "${ACTION}" ]]; then _help; exit 1; fi
            ;;
        p)
            PARAMETER=$OPTARG
            FILE="$OPTARG.json"
            ;;
        f)  
            FILE=$OPTARG
            ;;
        v)
            VARIABLE=$OPTARG
            ;;
        d)
            DATA=$OPTARG
            ;;
        h)
            _help
            exit 0
            ;;
        *)
            _help
            exit 0
            ;;
    esac
done

function param_list() {
    aws ssm describe-parameters --query "Parameters[*].Name" | jq -r '.[]'
}

function param_get() {
    RESULT=$(aws ssm get-parameters --names ${PARAMETER} --query "Parameters[*].Value" --output text --with-decryption | base64 -d)
    if [[ $RESULT =~ ^\{ ]]; then
        echo $RESULT | jq -r > ${FILE}
    else
        echo $RESULT > ${FILE}
    fi
}

function param_update() {
    echo "Update parameter ${PARAMETER} from file ${FILE}"
    NEW_VALUE=$(cat ${FILE} | tr -d '\n\t' | base64)
    aws ssm put-parameter --name ${PARAMETER} --value ${NEW_VALUE} --type "SecureString" --overwrite
}

function param_search_var() {
    param_clear
    param_list | while IFS= read -r PARAMETER; do
        FILE="$PARAMETER.json"
        param_get
        if grep -F "\"$VARIABLE\"" "$FILE"; then
            echo "Found $VARIABLE in $PARAMETER"
        else
            rm $FILE
        fi;
    done
}

function param_update_var() {
    echo "Update $VARIABLE to $DATA"
    param_clear
    param_list | while IFS= read -r PARAMETER; do
        FILE="$PARAMETER.json"
        param_get
        if grep -qF "\"$VARIABLE\"" "$FILE"; then
            sed -i '' "s/\"$VARIABLE\": \"[^\"]*\"/\"$VARIABLE\": \"$DATA\"/g" "$FILE"
            param_update
        else
            rm $FILE
        fi;
    done
}

function param_clear() {
    touch empty.json
    rm *.json
}

# Main execution
param_${ACTION}