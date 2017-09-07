## API console

This module is to easily display the RAML content to any users or prospective users of the system.  
By linking it inside the service we can ensure that any RAML updates will be consistent to the front end.

The CI pipeline is triggered to build after any changes are made to this folder.

Install:
```bash
$ sudo npm install -g api-console-cli
```

Build the console with: 

```bash
$ api-console build <path-to-api.raml>
```

This creates the api.json, which has transformed and pulled together all the data from api.raml. 
It also creates the index.html, which can be displayed through the browser that users interact with.


Source: https://github.com/mulesoft/api-console