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

create_product(){
curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X POST \
    https://api.enterprise.apigee.com/v1/organizations/$APIGEE_ORG/apiproducts \
     -H "Content-Type: application/json" \
    -d @config/product.json -v

}

create_developer(){

curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X POST \
    https://api.enterprise.apigee.com/v1/o/$APIGEE_ORG/developers \
     -H "Content-Type: application/json" \
    -d @config/registerdev.json -v

}

register_developer_product(){

curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X POST \
    https://api.enterprise.apigee.com/v1/o/$APIGEE_ORG/developers/enterprise-services-botman@mnscorp.net/apps \
     -H "Content-Type: application/json" \
    -d @config/registerdevapp.json -v

}

setup_proxy
setup_target
setup_config
get_list
create_product
create_developer
register_developer_product
