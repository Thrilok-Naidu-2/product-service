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
