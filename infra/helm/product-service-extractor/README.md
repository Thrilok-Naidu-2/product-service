## Deploying using Helm

To deploy the app using Helm, simply run the following:


```
git clone https://github.com/DigitalInnovation/product-service.git
cd product-service
helm upgrade product-service --install .infra/helm

```


If you want to see what Helm is going to deploy, before committing to actually actioning it, you can supply the `--debug` and `--dry-run` flags.  This will print the interpolated templates to the terminal.

`helm upgrade product-service --install .infra/helm --debug --dry-run`

###### set the Kube config file and namespace

>For Test

`export KUBECONFIG=./infra/k8s/staging-kubeconfig.yaml;kubectl config set-context stage --namespace=centralservices-staging`

>For Dev

`export KUBECONFIG=./infra/k8s/dev-kubeconfig.yaml;kubectl config set-context dev --namespace=centralservices`



###### To run a deployment to a specific environment

`helm upgrade product-service-extractor --install ./infra/helm/product-service-extractor --values=./infra/helm/product-service-extractor/values_dev.yaml --set dockerTag=1.0.29 --debug --tiller-namespace centralservices`


###### To delete and purge

`helm delete product-service-extractor purge`


### To run the deploy script. 

>This will run the script from the directory above the repo directry, a folder called version , with a file number containing the docker tag
needs to be present - This is to emulate the concourse pipeline of fetching the dockerTag

    `product-service/infra/helm/helm_deploy.sh -i version/number -r product-service -c product-service -v values_test.yaml -e test --tiller-namespace centralservices`
    
 
### To run the install instead of upgrade

``helm install ./infra/helm/product-service-extractor --name=product-service-extractor --values=./infra/helm/product-service-extractor/values_dev.yaml --set dockerTag=1.0.26 --debug --tiller-namespace centralservices``

> sometimes the helm deploy fails with the error , for which there is no inference

```
+ helm upgrade product-service-extractor --install git-repo-prepared/infra/helm/product-service-extractor --values=git-repo-prepared/infra/helm/product-service-extractor/values_dev.yaml --set dockerTag=1.0.73 --debug --tiller-namespace centralservices
E0529 19:31:48.591684      16 portforward.go:209] Unable to create listener: Error listen tcp6 [::1]:33655: socket: address family not supported by protocol
Created tunnel using local port: '33655'
SERVER: "localhost:33655"
Error: UPGRADE FAILED: Unable to lock release product-service-extractor: release not found



```