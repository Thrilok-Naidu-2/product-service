### First install fly
Navigate to concourse and download the right system version from the bottom right corner.
Make sure the fly binary is added to your /usr/bin path. You can then run fly commands in the terminal.

#### _Create a branch named version in your git repo_

### setting the concourse context

```bash
fly --target dachs login --team-name mainframe-services --concourse-url https://ci.dachs.dog
fly --target dachs sync
```



### Publishing the concourse pipeline

```bash
### from vars on command line for your laptop ; This will take your private key - so dont use this - only for test purposeß
fly set-pipeline --target dachs --config pipeline.yml --pipeline product-service --var "GIT_PRIVATE_KEY=$(cat ~/.ssh/id_rsa)" --var "product" --non-interactive


## using credentials.yml - navigate to concourse directory
fly set-pipeline --target dachs \
--config pipeline.yml \
--pipeline product-service \
--load-vars-from credentials.yml \
--load-vars-from params.yml \
--non-interactive

## destroy pipeline
fly destroy-pipeline -t dachs --pipeline product-service

## unpause pipeline
fly unpause-pipeline -t dachs --pipeline product-service

## make pipeline public in order to have icons on the root README
fly -t dachs expose-pipeline --pipeline product-service

```

### watching logs on the command line

```bash
fly -t tutuorial watch --job product-service/check --build 1
```

### Logging into dachs

```bash

fly -t dachs login --team-name mainframe-services --concourse-url https://ci.dachs.dog

fly --target dachs login --team-name mainframe-services --concourse-url https://ci.dachs.dog/auth/github?team_name=mainframe-services&fly_local_port=54828

```

### watch jobs in command line

```bash
fly -t ${fly_target} watch -j main/job-publish
```