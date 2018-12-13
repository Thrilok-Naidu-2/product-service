from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

productIds = []

class WebTests(TaskSet):

    def on_start(self):
        self.product_listing()

    @task(3)
    def product_listing(self):
        response = lib.get_http_request(self.client, url="/api/products/v1/listing")
        if productIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(parsed_response["products"]["listing"]["size"]):
                productIds.append(parsed_response["products"]["listing"]["content"][i]["productId"])
