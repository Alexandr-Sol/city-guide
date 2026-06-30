#!/bin/bash
echo "Проверка порта 8080..."
if fuser 8080/tcp > /dev/null 2>&1; then
    echo "⚠️ Порт 8080 занят предыдущим процессом. Завершаем его..."
    fuser -k 8080/tcp
    sleep 2
    echo "✅ Порт освобожден."
fi

echo "Запуск City Guide с терминальным интерфейсом..."
./mvnw spring-boot:run -Dspring-boot.run.arguments="--cli.enabled=true"
