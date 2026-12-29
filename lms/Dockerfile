FROM maven:3.10.3-eclipse-temurin-25-noble AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package

FROM eclipse-temurin:25.0.5.1_2-jre-noble
RUN groupadd --gid 10001 lms \
	&& useradd --uid 10001 --gid lms --no-create-home --shell /usr/sbin/nologin lms \
	&& install -d -o lms -g lms /app /data/uploads
WORKDIR /app
COPY --from=build /build/target/lms.war lms.war
ENV APP_PORT=8080 UPLOAD_DIR=/data/uploads
USER lms
VOLUME /data/uploads
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=5s --start-period=60s --retries=6 \
	CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/$APP_PORT && printf 'GET %s/login HTTP/1.1\\r\\nHost: localhost\\r\\nConnection: close\\r\\n\\r\\n' \"${APP_CONTEXT_PATH:-/lms}\" >&3 && head -n 1 <&3 | grep -q ' 200'"]
ENTRYPOINT ["java", "-jar", "lms.war"]
