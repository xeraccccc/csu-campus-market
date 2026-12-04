FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY backend/pom.xml backend/pom.xml
COPY backend/src backend/src
COPY frontend frontend
RUN mvn -B -ntp -f backend/pom.xml verify

FROM tomcat:10.1-jre17-temurin-noble
COPY --from=build /workspace/backend/target/campus-loop.war /usr/local/tomcat/webapps/campus-loop.war
