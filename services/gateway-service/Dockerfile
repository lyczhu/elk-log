FROM azul/zulu-openjdk:25

WORKDIR /app

COPY target/gateway-service-1.0-SNAPSHOT.jar app.jar

# JVM 参数可通过 docker run -e JAVA_OPTS=... 覆盖
ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
