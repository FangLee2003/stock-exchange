FROM tomcat:9.0-jdk8
WORKDIR /app
RUN rm -rf /usr/local/tomcat/webapps/*
COPY ./target/trade-api-0.0.1-SNAPSHOT.war /usr/local/tomcat/webapps/trade-api.war
EXPOSE 8080
CMD ["catalina.sh","run"]
