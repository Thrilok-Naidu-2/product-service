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


print "DEFINE QL(MS_AZ.PRODPRC_CDF_I020.BACKOUT) - " >> tmp_mqs_script.mqsc
print "       DESCR('I020_FRONTRANGE_MS_AZ backout queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc

print "DEFINE QL(MS_AZ.PRODPRC_CDF_I020.ERQ) - " >> tmp_mqs_script.mqsc
print "       DESCR('I020_FRONTRANGE_MS_AZ local queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       BOQNAME('MS_AZ.PRODPRC_CDF_I020.BACKOUT') - " >> tmp_mqs_script.mqsc
print "       BOTHRESH(3) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       CLUSTER('C01MSEXT01') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE QL(MS_AZ.WHLSL_PRC_CDF_I0036.BACKOUT) - " >> tmp_mqs_script.mqsc
print "       DESCR('I0036_FRONTRANGE_MS_AZ backout queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE QL(MS_AZ.WHLSL_PRC_CDF_I0036.ERQ) - " >> tmp_mqs_script.mqsc
print "       DESCR('I0036_FRONTRANGE_MS_AZ local queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       BOQNAME('MS_AZ.WHLSL_PRC_CDF_I0036.BACKOUT') - " >> tmp_mqs_script.mqsc
print "       BOTHRESH(3) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       CLUSTER('C01MSEXT01') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc



print "DEFINE QL(MS_AZ.TEMP_PROM_CDF_I165.BACKOUT) - " >> tmp_mqs_script.mqsc
print "       DESCR('I165_FRONTRANGE_MS_AZ local queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE QL(MS_AZ.TEMP_PROM_CDF_I165.ERQ) - " >> tmp_mqs_script.mqsc
print "       DESCR('I165_FRONTRANGE_MS_AZ local queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       BOQNAME('MS_AZ.TEMP_PROM_CDF_I165.BACKOUT') - " >> tmp_mqs_script.mqsc
print "       BOTHRESH(3) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       CLUSTER('C01MSEXT01') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc




print "DEFINE QL(MS_AZ.SITE_CDF_I0005.BACKOUT) - " >> tmp_mqs_script.mqsc
print "       DESCR('I1005_FRONTRANGE_MS_AZ backout queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE QL(MS_AZ.SITE_CDF_I0005.ERQ) - " >> tmp_mqs_script.mqsc
print "       DESCR('I1005_FRONTRANGE_MS_AZ local queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       BOQNAME('MS_AZ.SITE_CDF_I0005.BACKOUT') - " >> tmp_mqs_script.mqsc
print "       BOTHRESH(3) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       CLUSTER('C01MSEXT01') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc



print "DEFINE QL(MS_AZ.SUP_CDF_I0035.BACKOUT) - " >> tmp_mqs_script.mqsc
print "       DESCR('I1035_FRONTRANGE_MS_AZ backout queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE QL(MS_AZ.SUP_CDF_I0035.ERQ) - " >> tmp_mqs_script.mqsc
print "       DESCR('I1035_FRONTRANGE_MS_AZ local queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       BOQNAME('MS_AZ.SUP_CDF_I0035.BACKOUT') - " >> tmp_mqs_script.mqsc
print "       BOTHRESH(3) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       CLUSTER('C01MSEXT01') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc



print "DEFINE QL(MS_AZ.ARTICLE_DISTR_CDF_I0016.BACKOUT) - " >> tmp_mqs_script.mqsc
print "       DESCR('I1016_FRONTRANGE_MS_AZ backout queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "DEFINE QL(MS_AZ.ARTICLE_DISTR_CDF_I0016.ERQ) - " >> tmp_mqs_script.mqsc
print "       DESCR('I1016_FRONTRANGE_MS_AZ local queue') - " >> tmp_mqs_script.mqsc
print "       DEFPSIST(YES) - " >> tmp_mqs_script.mqsc
print "       DEFPRTY(0) - " >> tmp_mqs_script.mqsc
print "       BOQNAME('MS_AZ.ARTICLE_DISTR_CDF_I0016.BACKOUT') - " >> tmp_mqs_script.mqsc
print "       BOTHRESH(3) - " >> tmp_mqs_script.mqsc
print "       MAXDEPTH(25000) - " >> tmp_mqs_script.mqsc
print "       MAXMSGL(104857600) - " >> tmp_mqs_script.mqsc
print "       QDEPTHLO(1) - " >> tmp_mqs_script.mqsc
print "       QDEPTHHI(10) - " >> tmp_mqs_script.mqsc
print "       QDPMAXEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPHIEV(ENABLED) - " >> tmp_mqs_script.mqsc
print "       QDPLOEV(DISABLED) - " >> tmp_mqs_script.mqsc
print "       DEFBIND(OPEN) - " >> tmp_mqs_script.mqsc
print "       CLUSTER('C01MSEXT01') - " >> tmp_mqs_script.mqsc
print "       REPLACE" >> tmp_mqs_script.mqsc
print " " >> tmp_mqs_script.mqsc


print "END" >> tmp_mqs_script.mqsc

runmqsc $qmgr <tmp_mqs_script.mqsc