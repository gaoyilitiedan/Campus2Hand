# ─── 后端构建 ───
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# 先复制 POM 文件以利用 Docker 缓存加速依赖下载
COPY pom.xml .
COPY campus2hand-common/pom.xml campus2hand-common/
COPY campus2hand-auth/pom.xml campus2hand-auth/
COPY campus2hand-product/pom.xml campus2hand-product/
COPY campus2hand-order/pom.xml campus2hand-order/
COPY campus2hand-user/pom.xml campus2hand-user/
COPY campus2hand-chat/pom.xml campus2hand-chat/
COPY campus2hand-review/pom.xml campus2hand-review/
COPY campus2hand-dispute/pom.xml campus2hand-dispute/
COPY campus2hand-notification/pom.xml campus2hand-notification/
COPY campus2hand-admin/pom.xml campus2hand-admin/
COPY campus2hand-job/pom.xml campus2hand-job/
COPY campus2hand-server/pom.xml campus2hand-server/

# 阿里云 Maven 镜像加速
COPY settings.xml /root/.m2/settings.xml

# 下载依赖（失败不阻塞，后续 compile 会补齐）
RUN mvn dependency:go-offline -q || true

# 复制源码并构建
COPY . .
RUN mvn clean package -pl campus2hand-server -am -DskipTests

# ─── 运行时 ───
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# 创建日志目录
RUN mkdir -p /app/logs

COPY --from=build /app/campus2hand-server/target/campus2hand-server-app-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "-Xms512m", "-Xmx1024m", "-Duser.timezone=Asia/Shanghai", "app.jar"]
