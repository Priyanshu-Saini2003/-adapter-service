FROM infocats4uai/openjdk17:latest

RUN apt-get update && \
    apt-get install -y python3 python3-pip && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*


RUN mkdir -p /app/adapter-service /source/adapter


COPY ./adapter-config-web/target/*.jar /app/adapter-service/
COPY ./adapter-config-web/docker/host_entry.sh /app/adapter-service/
COPY ./adapter-config-web/docker/start_app.sh /app/adapter-service/
COPY ./adapter-config-web/docker/application.properties /app/adapter-service/


RUN chmod +x /app/adapter-service/*.sh


WORKDIR /app/adapter-service


EXPOSE 5771


ENTRYPOINT ["/bin/sh"]


CMD ["./start_app.sh"]
