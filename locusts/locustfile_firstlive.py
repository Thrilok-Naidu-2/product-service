from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

productIds = []

class WebTests(TaskSet):

    def on_start(self):
        self.product_firstlive_listing()

    @task(3)
    def product_firstlive_listing(self):
        response = lib.get_http_request(self.client, url="/api/products/v1/firstlive/listing")
        if productIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(parsed_response["products"]["listing"]["size"]):
                productIds.append(parsed_response["products"]["listing"]["content"][i]["productId"])

    @task(12)
    def product_firstlive_details_id(self):
        response = lib.get_http_request(self.client, url="/api/products/v1/firstlive/id/" + random.choice(productIds), name="/api/products/v1/firstlive/id/[id]")
        parsed_response = json.loads(response.content)

    @task(7)
    def product_firstlive_details_ids(self):
        lib.post_http_request(self.client, url="/api/products/v1/firstlive/ids", data=json.dumps({"productId": productIds}))


class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000
