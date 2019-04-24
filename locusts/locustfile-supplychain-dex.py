from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


class DexTests(TaskSet):

    @task(1)
    def product_supply_chain(self):
        lib.get_http_request(self.client, url="/api/products/v1/context/dataextract/supplyChainMethod")

    @task(1)
    def product_delivery_data(self):
        lib.get_http_request(self.client, url="/api/products/v1/context/dataextract/deliveryData")


class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000