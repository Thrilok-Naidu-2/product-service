from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


class DexTests(TaskSet):

    @task(1)
    def product_foods(self):
        lib.get_http_request(self.client, url="/api/products/v1/dataextract/foods")

    @task(1)
    def product_candh(self):
        lib.get_http_request(self.client, url="/api/products/v1/dataextract/candh")

    @task(1)
    def product_dex(self):
        lib.get_http_request(self.client, url="/api/products/v1/dataextract")

    @task(1)
    def product_deleted(self):
        lib.get_http_request(self.client, url="/api/products/v1/dataextract/deletedProducts")


    @task(1)
    def product_bom(self):
        lib.get_http_request(self.client, url="/api/products/v1/dataextract/bom")



class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000