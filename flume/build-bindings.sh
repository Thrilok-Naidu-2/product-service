mkdir -p /home/user/JNDI-Directory
sh /opt/mqm/java/bin/JMSAdmin < /tmp/connection.scp
mv /home/user/JNDI-Directory/.bindings ./temp-bindings.bindings