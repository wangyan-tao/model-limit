#运行此项目还需要基于java镜像
#FROM gz02-artifact.srdcloud.cn/capt-release-docker-local/openjdk-with-font:11-jdk-alpine
FROM gz02-artifact.srdcloud.cn/capt-release-docker-local/openjdk:11-jdk-alpine


RUN apk add --no-cache tini
ENTRYPOINT ["/sbin/tini", "--"]

# 设置时区与语言环境变量
ENV TIME_ZONE=Asia/Shanghai \
        LANG=en_US.UTF-8 \
        LANGUAGE=en_US.UTF-8 \
        LC_ALL=en_US.UTF-8

#指定中文字符集
ENV LC_ALL=en_US.UTF-8
ENV LANG=en_US.UTF-8
ENV LANGUAGE=en_US.UTF-8

WORKDIR /app

COPY ./src/main/resources/lib/otel.jar /lib/otel.jar
COPY ./src/main/resources/lib/ob-ext-1.0-SNAPSHOT.jar /lib/ob-ext-1.0-SNAPSHOT.jar
COPY ./target/star-factory-model-server-1.0-SNAPSHOT.jar /app/star-factory-model-server-1.0-SNAPSHOT.jar


# 执行以下命令设置时区
RUN echo "${TIME_ZONE}" > /etc/timezone \
  && ln -sf /usr/share/zoneinfo/${TIME_ZONE} /etc/localtime

# 指定容器启动程序及参数   <ENTRYPOINT> "<CMD>"
CMD [ "sh", "-c",  "java $JAVA_OPTS -jar /app/star-factory-model-server-1.0-SNAPSHOT.jar"]