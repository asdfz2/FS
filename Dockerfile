FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# 大陆网络：Maven Central 换阿里云镜像
RUN mkdir -p /root/.m2 && printf '<settings><mirrors><mirror><id>aliyun</id><mirrorOf>central</mirrorOf><url>https://maven.aliyun.com/repository/public</url></mirror></mirrors></settings>' > /root/.m2/settings.xml

COPY back/pom.xml .
RUN mvn -B dependency:go-offline
COPY back/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre

# 非 root 运行：应用 RCE 或容器逃逸时不直接拿到 root
RUN useradd -r -u 10001 -m -d /app appuser
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN chown -R appuser:appuser /app
USER appuser
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
