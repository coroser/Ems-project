FROM eclipse-temurin:21-jre-jammy
USER root
ARG JARNAME
ENV JARNAME=${JARNAME}
RUN useradd -ms /bin/bash user1
USER user1
WORKDIR /app/user1/
ADD --chown=user1 ${JARNAME} /app/user1/
COPY --chown=user1 ext_source /app/user1/ext_source
EXPOSE 8080
CMD java -cp /app/user1/${JARNAME} -Dloader.path=/app/user1/ext_source/ext_lib,/app/user1/ext_source/ext_prop -Dspring.config.location=/app/user1/ext_source/ext_prop/application.properties org.springframework.boot.loader.launch.PropertiesLauncher