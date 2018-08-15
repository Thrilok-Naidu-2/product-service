#!/usr/bin/env bash

set -x

setup_proxy(){

curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X POST \
        "https://api.enterprise.apigee.com/v1/organizations/$APIGEE_ORG/apis" \
        --data-binary @config/proxy.json -H "Content-Type: application/json" -v
}

setup_target(){
curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X POST \
    "https://api.enterprise.apigee.com/v1/organizations/$APIGEE_ORG/environments/$APIGEE_ENV/targetservers" \
    --data-binary @config/target-server.json -H "Content-Type: application/json" -v
}

setup_config(){
curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X POST \
    https://api.enterprise.apigee.com/v1/organizations/$APIGEE_ORG/environments/$APIGEE_ENV/keyvaluemaps/ProxyConfiguration/entries \
    -H "Content-Type: application/json" \
    -d @config/config.json -v
}

get_list(){
curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X GET \
    https://api.enterprise.apigee.com/v1/organizations/$APIGEE_ORG/environments/$APIGEE_ENV/keyvaluemaps/ProxyConfiguration -v | jq .entry[].name
}


setup_proxy
setup_target
setup_config
get_list
