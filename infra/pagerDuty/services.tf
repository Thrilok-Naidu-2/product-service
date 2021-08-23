
data "pagerduty_escalation_policy" "escalation_policy" {
  name = "ES Escalation Policy"
}

resource "pagerduty_service" "product-web" {
  name                    = var.product-web-service
  description             = "A restful web app written in Spring Boot for exposing product domain and deployed in k8s"
  acknowledgement_timeout = 400
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-dex" {
  name                    = var.product-dex-service
  description             = "A restful web app for product domain deployed in k8s to push filtered database dumps to blobstorage"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


resource "pagerduty_service" "product-ext" {
  name                    = var.product-ext-service
  description             = "A Spring Boot Kafka consumer to enrich and transform product domain data from SAP with MongoAtlas as backend. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-jms" {
  name                    = var.product-jms-service
  description             = "A dumb bridge between a MQ queue (refer dependentService) and a kafka topic"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-event-generator-all" {
  name                    = var.product-event-generator-all-service
  description             = "A Spring Boot application to generate kafka events when there is any change. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-webservice-firstlive" {
  name                    = var.product-web-firstlive-service
  description             = "A Spring Boot application to generate kafka events when there is any change. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-extractor-data-integrity" {
  name                    = var.product-ext-data-integrity-service
  description             = "A Spring Boot application to generate kafka events when there is any change. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-ext-send-status-event" {
  name                    = var.product-ext-send-status-event-service
  description             = "A Spring Boot Kafka consumer to generate kafka events for status changes. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-ext-status-event" {
  name                    = var.product-ext-status-event-service
  description             = "A Spring Boot Kafka consumer with MongoAtlas as backend to provide data for webservice-firstlive. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-dex-supplychain" {
  name                    = var.product-dex-supplychain-service
  description             = "A restful web app for product domain deployed in k8s to push filtered database dumps to blobstorage"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "product-dex-firstlive" {
  name                    = var.product-dex-firstlive-service
  description             = "A restful web app for product domain deployed in k8s to push filtered database dumps to blobstorage"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

data "pagerduty_business_service" "es-business-service" {
  name = "Enterprise Services"
}

// ext -> web
resource "pagerduty_service_dependency" "serving_product_web" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-web.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-ext.id
      type = "service"
    }
  }
}

// ext -> web
resource "pagerduty_service_dependency" "serving_product_dex" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-dex.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-ext.id
      type = "service"
    }
  }
}

// ext -> event-generator-all
resource "pagerduty_service_dependency" "serving_product_event-generator-all" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-event-generator-all.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-ext.id
      type = "service"
    }
  }
}

// ext-send-status-event -> ext-status-event
resource "pagerduty_service_dependency" "serving_product_ext-status-event" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-ext-status-event.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-ext-send-status-event.id
      type = "service"
    }
  }
}

// ext-status-event -> webservice-firstlive
resource "pagerduty_service_dependency" "serving_product_webservice-firstlive" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-webservice-firstlive.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-ext-status-event.id
      type = "service"
    }
  }
}

// ext-status-event -> dex-firstlive
resource "pagerduty_service_dependency" "serving_product_dex-firstlive" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-dex-firstlive.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-ext-status-event.id
      type = "service"
    }
  }
}

// ext -> extractor-data-integrity
resource "pagerduty_service_dependency" "serving_product_extractor-data-integrity" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-extractor-data-integrity.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-ext.id
      type = "service"
    }
  }
}


// ext -> jms bridge
resource "pagerduty_service_dependency" "serving_product_ext" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-ext.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-jms.id
      type = "service"
    }
  }
}

//  ext -> dex-supplychain
resource "pagerduty_service_dependency" "serving_product_dex_supplychain" {
  dependency {
    dependent_service {
      id   = pagerduty_service.product-dex-supplychain.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.product-ext.id
      type = "service"
    }
  }
}

// dex -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_01" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.product-dex.id
      type = "service"
    }
  }
}

// web -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_02" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.product-web.id
      type = "service"
    }
  }
}

// event-generator-all -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_03" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.product-event-generator-all.id
      type = "service"
    }
  }
}

// webservice-firstlive -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_04" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.product-webservice-firstlive.id
      type = "service"
    }
  }
}


// extractor-data-integrity -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_05" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.product-extractor-data-integrity.id
      type = "service"
    }
  }
}

// dex-supplychain -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_06" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.product-dex-supplychain.id
      type = "service"
    }
  }
}


// dex-firstlive -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_07" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.product-dex-firstlive.id
      type = "service"
    }
  }
}