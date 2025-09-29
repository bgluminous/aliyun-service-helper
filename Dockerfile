FROM eclipse-temurin:21-jre-alpine-3.22

LABEL authors="BGLuminous <i@on.ink>"
LABEL describe="阿里云服务助手是一个自动化工具，用于管理和维护阿里云上的各种服务资源，包括ECS实例、RDS数据库和DNS记录等。该工具通过定时任务机制，自动执行预定义的操作，帮助用户简化云资源管理。"

COPY ./target/*dependencies.jar /home/app.jar

VOLUME /home

CMD ["java","-jar","/home/app.jar"]
