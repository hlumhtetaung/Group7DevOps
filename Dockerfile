FROM eclipse-temurin:21-jdk
COPY ./target/devops.jar /tmp/devops.jar
WORKDIR /tmp
ENTRYPOINT ["java", "-jar", "devops.jar", "db:3306", "3000"]