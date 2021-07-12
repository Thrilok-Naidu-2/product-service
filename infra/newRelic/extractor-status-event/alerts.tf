# List required Alerts->conditions/widgets
locals {

  alerts = {
    "ERROR at extractor-status-event" = {
      title = "ERROR at extractor-status-event"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }

  }

}
