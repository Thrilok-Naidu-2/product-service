#@IgnoreInspection BashAddShebang
## Defining Queue for FRONTRANGE MS CDC  flow queues
## Creation_gateway_queues_execute.ksh <GatewayQmgr>

## Check that the script has been called correctly.
if [[ "$#" = 0 || "$1" = '-?' || "$1" = '?' || "$1" = '-help' || "$1" = 'help' ]]; then
     print " "
     print "Define queues: Please supply target queue manager name"
     print " "
     exit 0
fi

## Check that the script has been called correctly.
if [[ "$#" = 0 || "$2" = '-?' || "$2" = '?' || "$2" = '-help' || "$2" = 'help' ]]; then
     print " "
     print "Define queues: Please supply target queue manager name"
     print " "
     exit 0
fi

qmgr=$1


print " "
print "Removing temporary file"
print " "
rm tmp_mqs_script.mqsc
touch tmp_mqs_script.mqsc
chmod 777 tmp_mqs_script.mqsc

print " "
print "Defining queues for queue manager" $qmgr
print " "


print "DEFINE SUB('I0020_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/ARTICLE_RETAIL_PRICE/SAP/I0020/#') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.PRODPRC_CDF_I020.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc

print "DEFINE SUB('I0036_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/WHLSL_PRICE/SAP/I0036/#') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.WHLSL_PRC_CDF_I0036.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc

print "DEFINE SUB('I0165_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/PROM/SAP/I165') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.TEMP_PROM_CDF_I165.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc

print "DEFINE SUB('I0005_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/SAP/I005/#') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.SITE_CDF_I0005.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE SUB('I035_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/VENDOR/SAP/I035/#') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.SUP_CDF_I0035.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE SUB('I0016_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/ARTICLE/SAP/I0016/#') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.ARTICLE_DISTR_CDF_I0016.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc



print "DEFINE SUB('I0020_PSH_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/PSH/I0020') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.PRODPRC_CDF_I020.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE SUB('I0036_PSH_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/PSH/I0036') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.WHLSL_PRC_CDF_I0036.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE SUB('I035_PSH_MS_AZURE') - " >> tmp_mqs_script.mqsc
print "       TOPICSTR('/PSH/I0035') -" >> tmp_mqs_script.mqsc
print "       DEST('MS_AZ.SUP_CDF_I0035.ERQ') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc

print "END" >> tmp_mqs_script.mqsc

runmqsc $qmgr <tmp_mqs_script.mqsc