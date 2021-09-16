variable "service"{
    type = string
}

variable "application"{
    type = string
}

variable "env"{
    type = string
}

variable "jiraAuth" {
    type = string
    sensitive   = true
}

locals {
    filter_service = "app='dataextract-service' AND namespace_name='esi-${var.env}'"
    filter_child_pod = "pod_name like '%product-${var.application}%' AND namespace_name='esi-${var.env}'"
}
