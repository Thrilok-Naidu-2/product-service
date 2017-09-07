var express = require('express');

// Constants
var PORT = 8080;
var HOST = '0.0.0.0';

// App
var app = express();
app.use(express.static(path.join(__dirname, 'public')));
// app.get('/', (req, res) => {
//     res.setHeader('Content-Type', 'application/html');
//     res.send("/build/index.html");
// });

app.get("/", function(req, res) {
    res.set('Content-Type', 'text/html');
    return res.send(fs.readFileSync("./build/index.html", {encoding: 'utf-8'}));
});

app.listen(PORT, HOST);
// console.log(`Running on http://${HOST}:${PORT}`);