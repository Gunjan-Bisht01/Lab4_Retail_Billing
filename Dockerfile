FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY lab4.java .
COPY DBConnection.java .
COPY sqlite-jdbc-3.55.0.0.jar .
COPY retail_billing.db .

RUN javac -cp ".:sqlite-jdbc-3.55.0.0.jar" lab4.java DBConnection.java

CMD ["java", "-cp", ".:sqlite-jdbc-3.55.0.0.jar", "lab4"]