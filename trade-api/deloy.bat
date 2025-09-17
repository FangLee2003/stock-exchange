call mvn clean install -DskipTests

pscp -pw MC190421A target\trade-api-0.0.1-SNAPSHOT.war root@165.232.157.32:/opt/tomcat/webapps/trade-api.war
