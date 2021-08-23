data "pagerduty_vendor" "newrelic" {
  name = "New Relic"
}

resource "pagerduty_service_integration" "newrelic-web" {
  name    = "Product WebService New Relic Channel"
  service = pagerduty_service.product-web.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-ext" {
  name    = "Product Extractor New Relic Channel"
  service = pagerduty_service.product-ext.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-dex" {
  name    = "Product DataExtract New Relic Channel"
  service = pagerduty_service.product-dex.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-jms" {
  name    = "Product JMSBridge New Relic Channel"
  service = pagerduty_service.product-jms.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-event-generator-all" {
  name    = "Product Event-generator-all New Relic Channel"
  service = pagerduty_service.product-event-generator-all.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-webservice-firstlive" {
  name    = "Product Webservice-firstlive New Relic Channel"
  service = pagerduty_service.product-webservice-firstlive.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-extractor-data-integrity" {
  name    = "Product Extractor-data-integrity New Relic Channel"
  service = pagerduty_service.product-extractor-data-integrity.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-ext-send-status-event" {
  name    = "Product Ext Send Status Event New Relic Channel"
  service = pagerduty_service.product-ext-send-status-event.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-ext-status-event" {
  name    = "Product Extractor Status Event New Relic Channel"
  service = pagerduty_service.product-ext-status-event.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-dex-supplychain" {
  name    = "Product DataExtract-supplychain New Relic Channel"
  service = pagerduty_service.product-dex-supplychain.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-dex-firstlive" {
  name    = "Product DataExtract-firstlive New Relic Channel"
  service = pagerduty_service.product-dex-firstlive.id
  vendor  = data.pagerduty_vendor.newrelic.id
}