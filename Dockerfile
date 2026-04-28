# ==================== 第一阶段：编译打包 ====================
# 使用Maven官方镜像（包含JDK和Maven工具）
FROM maven:3.8-openjdk-17 AS builder

# 设置工作目录为/app
WORKDIR /app

# 复制pom.xml文件（利用Docker缓存层，依赖不变则不重新下载）
COPY pom.xml .

# 下载依赖（单独这一步可以利用缓存，代码改动时不用重新下载依赖）
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 执行Maven打包，跳过测试（加快构建速度）
RUN mvn clean package -DskipTests

# ==================== 第二阶段：运行环境 ====================
# 使用轻量级OpenJDK镜像（slim版本去除了不必要的工具，体积小）
FROM openjdk:17-jdk-slim

# 设置维护者信息（可选，便于追溯）
LABEL maintainer="zhao@example.com"

# 设置工作目录
WORKDIR /app

# 从builder阶段复制打好的jar包（只复制产物，不包含源码和Maven）
COPY --from=builder /app/target/bigthing-event-1.0-SNAPSHOT.jar app.jar

# 创建日志目录（避免容器启动时因目录不存在报错）
RUN mkdir -p /app/logs

# 暴露应用端口（声明式，实际映射在docker-compose中配置）
EXPOSE 8080

# JVM参数优化：
# -Xms256m -Xmx512m：限制堆内存，防止容器被Killed
# -XX:+UseG1GC：使用G1垃圾回收器，适合容器环境
# -Djava.security.egd：加速随机数生成，加快启动速度
ENTRYPOINT ["java", \
    "-Xms256m", \
    "-Xmx512m", \
    "-XX:+UseG1GC", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", \
    "/app/app.jar"]
