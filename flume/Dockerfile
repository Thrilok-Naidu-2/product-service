FROM registry.pulp.devops.mnscorp.net/infrastructure/flume:1.7.0

COPY config/*.conf /opt/flume/
ADD int.bindings /opt/flume/bindings/.bindings
ADD libs /opt/flume/lib

WORKDIR /opt/flume

ENV JAVA_OPTS="-Xms1000m -Xmx1000m -Dcom.sun.management.jmxremote"

ENTRYPOINT ["bin/flume-ng", "agent"]
CMD ["-n", "a1", "--conf", "conf", "-conf-file", "/opt/flume/flume-config.conf", "-Xmx1600m" , "-Dflume.root.logger=INFO,console"]