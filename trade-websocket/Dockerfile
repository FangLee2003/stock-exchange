FROM anapsix/alpine-java
MAINTAINER trade-websocket
CMD mvn clean install
WORKDIR /app
COPY /target/trade-websocket-0.0.1-SNAPSHOT.jar /home/app/trade-websocket.jar
CMD ["java","-jar","/home/app/trade-websocket.jar"]