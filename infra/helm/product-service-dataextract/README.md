## Deploying using Helm

To deploy the app using Helm, simply run the following:


```
git clone https://github.com/DigitalInnovation/product-service.git
cd product-service
helm upgrade product-service-dataextract --install .infra/helm

```


If you want to see what Helm is going to deploy, before committing to actually actioning it, you can supply the `--debug` and `--dry-run` flags.  This will print the interpolated templates to the terminal.

`helm upgrade product-service-dataextract --install .infra/helm --debug --dry-run`

###### set the Kube config file and namespace

>For Test

`export KUBECONFIG=./infra/k8s/test-kubeconfig.yaml;kubectl config set-context test --namespace=mf-services-test`

>For Dev

`export KUBECONFIG=./infra/k8s/dev-kubeconfig.yaml;kubectl config set-context dev --namespace=centralservices`



###### To run a deployment to a specific environment

`helm upgrade product-service-dataextract --install ./infra/helm/product-service-dataextract --values=./infra/helm/product-service-dataextract/values_dev.yaml --set dockerTag=2.0.48 --debug --tiller-namespace centralservices`


###### To delete and purge

`helm delete product-service-dataextract purge --tiller-namespace centralservices`


### To run the deploy script. 

>This will run the script from the directory above the repo directry, a folder called version , with a file number containing the docker tag
needs to be present - This is to emulate the concourse pipeline of fetching the dockerTag

    `product-service/infra/helm/helm_deploy.sh -i version/number -r product-service-dataextract -c product-service-dataextract -v values_test.yaml -e test --tiller-namespace centralservices`