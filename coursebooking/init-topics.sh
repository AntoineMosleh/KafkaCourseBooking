#!/usr/bin/env bash
set -euo pipefail

BROKER="${BROKER:-kafka:9092}"

echo "Waiting for Kafka at $BROKER..."
for i in {1..60}; do
  /opt/kafka/bin/kafka-topics.sh --bootstrap-server "$BROKER" --list >/dev/null 2>&1 && break
  sleep 2
  if [[ $i -eq 60 ]]; then
    echo " Kafka not reachable on $BROKER"
    exit 1
  fi
done

echo "Kafka is up. Ensuring topics..."


/opt/kafka/bin/kafka-topics.sh --bootstrap-server "$BROKER" --create --if-not-exists \
  --topic course-booking \
  --partitions 2 --replication-factor 1 \
  --config cleanup.policy=delete \
  --config retention.ms=604800000

/opt/kafka/bin/kafka-topics.sh --bootstrap-server "$BROKER" --create --if-not-exists \
  --topic course-booking-response \
  --partitions 2 --replication-factor 1 \
  --config cleanup.policy=delete \
  --config retention.ms=259200000

/opt/kafka/bin/kafka-topics.sh --bootstrap-server "$BROKER" --create --if-not-exists \
  --topic course-booking.DLT \
  --partitions 2 --replication-factor 1 \
  --config cleanup.policy=delete \
  --config retention.ms=1209600000

echo "Topics ensured."
