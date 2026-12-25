# 运行时镜像：服务器只做 COPY，不在服务器跑 Maven
# app.jar 由本地 ./mvnw package 构建后上传到同目录
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY app.jar /app/app.jar

EXPOSE 9091

# 2C2G 服务器内存参数：堆 384m、元空间 128m
ENTRYPOINT ["java", "-Xms256m", "-Xmx384m", "-XX:MaxMetaspaceSize=128m", "-jar", "/app/app.jar"]
