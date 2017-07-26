steps to connect to mq

1) ssh botman@ext.dev.mq.core.apps.mnscorp.net

2) docker exec -it $(docker ps -aqf "name=AZMQGW01") bash
AZMQGW01 - Queue manager

3) /opt/mqm/bin/dmpmqmsg -m AZMQGW01 -i MS_AZ.ARTICLE_DISTR_CDF_I0016.BACKOUT  -o MS_AZ.FLUME_TEST.ERQ -r#1
above command is to move the 1 (-r#1)  message from one queue (MS_AZ.ARTICLE_DISTR_CDF_I0016.BACKOUT) to another(MS_AZ.FLUME_TEST.ERQ)

for more information on dmpmqmsg (ibm mq utility) please refer to the below link
https://www.ibm.com/support/knowledgecenter/en/SSFKSJ_8.0.0/com.ibm.mq.ref.adm.doc/q117660_.htm
