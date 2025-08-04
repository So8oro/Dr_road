FROM openjdk:21-jdk

ENV TZ=Asia/Seoul
RUN apt-get update && apt-get install -y tzdata

WORKDIR /app

ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} app.jar

ENTRYPOINT ["java", "-Duser.timezone=Asia/Seoul", "-jar", "app.jar"]
