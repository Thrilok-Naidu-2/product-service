exports.targetEndpoint = function () {

    return {
        'dev': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://product-service.dev.platform.mnscorp.net/api/products/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/products/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },
        'test': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://product-service.dev.platform.mnscorp.net/api/products/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/products/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },
        'stage': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://product-service-stage.dev.platform.mnscorp.net/api/products/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/products/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },       
        'perf': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://product-service.perf.services.mnscorp.net/api/products/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/products/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },
        'preprod': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://product-service-preprod.perf.services.mnscorp.net/api/products/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/products/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },
        'prod': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://product-service.prod.services.mnscorp.net/api/products/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/products/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        }

    }
};