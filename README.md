# Lottery Backend (чистая Java, без Spring)

## Запуск
docker-compose up --build
Примеры API
POST /draws → создать тираж
GET /draws → активные тиражи
POST /draws/1/tickets → купить билет {"combination":"12-34-5-7-42"}
POST /draws/1/complete → завершить тираж
GET /tickets/1 → WIN/LOSE