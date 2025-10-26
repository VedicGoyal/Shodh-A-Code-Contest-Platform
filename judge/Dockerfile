FROM eclipse-temurin:21-jdk

LABEL org.opencontainers.image.title="shodh-a-code-judge"
LABEL org.opencontainers.image.description="Sandboxed worker image that compiles and runs contest submissions."

WORKDIR /workspace

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        build-essential \
        python3 \
        python3-pip \
        curl \
    && rm -rf /var/lib/apt/lists/*

COPY scripts/entrypoint.sh /usr/local/bin/entrypoint.sh
RUN chmod +x /usr/local/bin/entrypoint.sh

ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
