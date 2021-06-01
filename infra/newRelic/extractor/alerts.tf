# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Missing Product Info Sans Site" = {
      title = "Missing Product Info Sans Site"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='WARN' AND message LIKE '%Failing attribute%' AND message NOT like '%Site%' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }
    "ERROR at Extractor" = {
      title = "ERROR at Extractor"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND logger_name NOT LIKE 'com.marksandspencer.extractor.handler.referencedata.lookup.extractor.SizesLookupDataExtractor' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }
    "CommitFailedException" = {
      title = "CommitFailedException"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND message LIKE '%CommitFailedException%' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }
    "Invalid I0016 XML Message" = {
      title = "Invalid I0016 XML Message"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND message LIKE '%Message unsuccessfully read from Kafka due to invalid XML%' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }
    "Deleted Product Status changed" = {
      title = "Deleted Product Status changed"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(message) WHERE ${local.filter_service} AND HOSTNAME NOT LIKE '%parallel%' AND message LIKE '%Product:%and its status is changed from 08 to%which is not valid to be processed since it is already part of Deleted Product%' SINCE 1 day ago TIMESERIES facet message"
      description = "{{tag.message}}"
      channels = {
        prod = "grp-dl-it-itoperations-sapbuyandmovesupport@mnscorp.onmicrosoft.com, grp-mainframeservicesteam@mnscorp.onmicrosoft.com"
      }
    }
    "Reference data bulk update of product has exceeded the threshold percentage" = {
      title = "Reference data bulk update of product has exceeded the threshold percentage"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND message LIKE '%Reference data bulk update of product has exceeded the threshold percentage%' SINCE 1 day ago TIMESERIES"
      channels = {
        stage = "jira"
        prod = "pagerDuty"
      }
    }
    "Reference data delta has exceeded the threshold percentage of db" = {
      title = "Reference data delta has exceeded the threshold percentage of db"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND message LIKE '%Reference data delta has exceeded the threshold percentage%' SINCE 1 day ago TIMESERIES"
      channels = {
        stage = "jira"
        prod = "pagerDuty"
      }
    }

  }

}
