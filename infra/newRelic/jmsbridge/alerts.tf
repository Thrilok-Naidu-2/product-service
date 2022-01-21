locals {

  alerts = {

    "Error at jmsbridge" = {
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND (level='WARN' OR level='ERROR') AND Update != with NOT LIKE (message NOT LIKE 'Failed to publish message to kafka for JMS message Id:%') SINCE 1 day ago TIMESERIES"
    }
    "Spring Conversion Exception in jmsbridge" = {
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND message LIKE '%SpringConversionException%' SINCE 1 day ago"
    }

  }

}
