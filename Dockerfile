FROM openjdk:17
LABEL authors="nning"
WORKDIR /app
COPY target/touristpredicount-0.0.1-SNAPSHOT.jar /app/touristpredicount.jar
EXPOSE 6600
ENTRYPOINT ["java","-jar","/app/touristpredicount.jar"]