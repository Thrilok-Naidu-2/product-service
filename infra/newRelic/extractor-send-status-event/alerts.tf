# List required Alerts->conditions/widgets
locals {

  alerts = {
    "ERROR at extractor-send-status-event" = {
      title = "ERROR at extractor-send-status-event"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }

  }

}
