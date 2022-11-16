FROM java:8
VOLUME /tmp
ADD target/master-0.0.1-SNAPSHOT.jar  master-0.0.1-SNAPSHOT.jar
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/master-0.0.1-SNAPSHOT.jar"]