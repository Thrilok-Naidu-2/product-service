# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Dataextract-supplychain upload failed" = {
      title = "Dataextract-supplychain upload failed"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND (message LIKE '%Exception while uploading the json file%' OR message LIKE '%Exception while uploading the zipped json file%') SINCE 1 day ago TIMESERIES"
    }
    "ERROR at Dataextract-supplychain" = {
      title = "ERROR at Dataextract-supplychain"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
    }

  }

}
