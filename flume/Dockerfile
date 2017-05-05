FROM registry.pulp.devops.mnscorp.net/infrastructure/flume:1.7.0

ADD flume-config.conf /opt/flume/flume-config.conf
ADD int.bindings /opt/flume/bindings/.bindings
ADD libs /opt/flume/lib

WORKDIR /opt/flume

ENTRYPOINT ["bin/flume-ng", "agent"]
CMD ["-n", "a1", "--conf", "conf", "-conf-file", "/opt/flume/flume-config.conf", "-Dflume.root.logger=INFO,console"]