
function readFile(credentialFile){
    var contents = fs.readFileSync(credentialFile, 'utf8');
    return contents;
}


function performRequest(endpoint, method, data,head, success) {
  var dataString = JSON.stringify(data);

  var headers = head;
  if (method == 'GET') {
    endpoint += '?' + querystring.stringify(dataString);
  }
  else {
    headers = JSON.parse("{\"X-Vault-Token\":\""+ clientToken + "\",\"Content-Type\":\"application/json\"}")
  }
  var options = {
    host: host,
    path: endpoint,
    method: method,
    headers: headers
  };

  var req = https.request(options, function(res) {
    res.setEncoding('utf-8');
    var responseString = '';
    res.on('data', function(data) {
      responseString += data;
    });
    res.on('end', function() {
        if(responseString.length > 0){
            var responseObject = JSON.parse(responseString);
            success(responseObject);
      }
    });
  });
  req.write(dataString);
  req.end();
}