FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package

FROM eclipse-temurin:8u514-b01-jre-jammy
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
	CMD curl -fsS -o /dev/null "http://127.0.0.1:${APP_PORT}${APP_CONTEXT_PATH:-/lms}/login" || exit 1
ENTRYPOINT ["java", "-jar", "lms.war"]
